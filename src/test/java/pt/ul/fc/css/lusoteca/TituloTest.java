package pt.ul.fc.css.lusoteca;

import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.not;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import pt.ul.fc.css.lusoteca.business.entity.Clube;
import pt.ul.fc.css.lusoteca.business.entity.EstadoExemplar;
import pt.ul.fc.css.lusoteca.business.entity.Exemplar;
import pt.ul.fc.css.lusoteca.business.entity.Livro;
import pt.ul.fc.css.lusoteca.business.entity.Titulo;
import pt.ul.fc.css.lusoteca.dataaccess.ClubeRepository;
import pt.ul.fc.css.lusoteca.dataaccess.ExemplarRepository;
import pt.ul.fc.css.lusoteca.dataaccess.TituloRepository;

/**
 * Testes do catálogo (casos de uso D, E e F). Os dados de cada teste têm nomes e códigos únicos,
 * porque a base de dados não é limpa entre testes.
 */
@SpringBootTest
@AutoConfigureMockMvc
class TituloTest {

  @Autowired private MockMvc mvc;
  @Autowired private ClubeRepository clubeRepository;
  @Autowired private TituloRepository tituloRepository;
  @Autowired private ExemplarRepository exemplarRepository;

  @Test
  void t3_tituloNovoNaoTemExemplaresENaoEstaDisponivelEmNenhumClube() throws Exception {
    Clube clube = novoClube();
    String livro =
        mvc.perform(
                post("/api/titulos/livros")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(
                        "{\"nome\": \"Os Maias\", \"editora\": \"Porto Editora\","
                            + " \"anoPublicacao\": 1888, \"isbn\": \""
                            + unico()
                            + "\", \"autor\": \"Eça\"}"))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.tipo").value("LIVRO"))
            .andReturn()
            .getResponse()
            .getContentAsString();
    Integer tituloId = JsonPath.read(livro, "$.id");

    // está no catálogo...
    listar("").andExpect(jsonPath("$[*].id", hasItem(tituloId)));
    // ...mas não tem exemplares
    assertTrue(
        exemplarRepository.findAll().stream()
            .noneMatch(exemplar -> exemplar.getTitulo().getId().equals(tituloId.longValue())));
    // e não está disponível em clube nenhum
    listar("?disponivel=true").andExpect(jsonPath("$[*].id", not(hasItem(tituloId))));
    listar("?clube=" + clube.getId()).andExpect(jsonPath("$[*].id", not(hasItem(tituloId))));
  }

  @Test
  void t4_adicionarUmExemplarTornaOTituloDisponivelNesseClube() throws Exception {
    Clube clube = novoClube();
    Titulo titulo = novoTitulo();
    String disponiveisNoClube = "?clube=" + clube.getId() + "&disponivel=true";
    listar(disponiveisNoClube).andExpect(jsonPath("$[*].id", not(hasItem(id(titulo)))));

    mvc.perform(
            post("/api/clubes/" + clube.getId() + "/exemplares")
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    "{\"tituloId\": "
                        + titulo.getId()
                        + ", \"codigoBarras\": \""
                        + unico()
                        + "\"}"))
        .andExpect(status().isCreated())
        .andExpect(jsonPath("$.estado").value("DISPONIVEL"));

    listar(disponiveisNoClube).andExpect(jsonPath("$[*].id", hasItem(id(titulo))));
  }

  @Test
  void t5_mesmoTituloEmClubesDiferentesComDisponibilidadeContadaPorClube() throws Exception {
    Titulo titulo = novoTitulo();
    Clube comDisponivel = novoClube();
    Clube semDisponivel = novoClube();
    Clube semExemplares = novoClube();
    exemplarRepository.save(new Exemplar(unico(), titulo, comDisponivel));
    Exemplar perdido = new Exemplar(unico(), titulo, semDisponivel);
    perdido.alterarEstado(EstadoExemplar.PERDIDO);
    exemplarRepository.save(perdido);

    // o título tem exemplares nos dois clubes...
    listar("?clube=" + comDisponivel.getId()).andExpect(jsonPath("$[*].id", hasItem(id(titulo))));
    listar("?clube=" + semDisponivel.getId()).andExpect(jsonPath("$[*].id", hasItem(id(titulo))));
    // ...mas só está disponível onde há um exemplar DISPONIVEL
    listar("?clube=" + comDisponivel.getId() + "&disponivel=true")
        .andExpect(jsonPath("$[*].id", hasItem(id(titulo))));
    listar("?clube=" + semDisponivel.getId() + "&disponivel=true")
        .andExpect(jsonPath("$[*].id", not(hasItem(id(titulo)))));
    listar("?clube=" + semExemplares.getId())
        .andExpect(jsonPath("$[*].id", not(hasItem(id(titulo)))));
  }

  private ResultActions listar(String filtros) throws Exception {
    return mvc.perform(get("/api/titulos" + filtros)).andExpect(status().isOk());
  }

  /** O id como aparece no JSON (um número pequeno é lido como Integer). */
  private static Integer id(Titulo titulo) {
    return titulo.getId().intValue();
  }

  private Clube novoClube() {
    return clubeRepository.save(new Clube("Clube " + unico(), "Rua A", 38.7, -9.1, "10h-20h"));
  }

  private Titulo novoTitulo() {
    return tituloRepository.save(new Livro("Os Maias", "Porto Editora", 1888, unico(), "Eça"));
  }

  private static String unico() {
    return UUID.randomUUID().toString();
  }
}
