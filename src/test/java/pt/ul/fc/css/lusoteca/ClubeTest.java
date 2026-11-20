package pt.ul.fc.css.lusoteca;

import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.hamcrest.Matchers.hasItem;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import pt.ul.fc.css.lusoteca.business.entity.Clube;
import pt.ul.fc.css.lusoteca.business.entity.Exemplar;
import pt.ul.fc.css.lusoteca.business.entity.Livro;
import pt.ul.fc.css.lusoteca.business.entity.Titulo;
import pt.ul.fc.css.lusoteca.dataaccess.ClubeRepository;
import pt.ul.fc.css.lusoteca.dataaccess.ExemplarRepository;
import pt.ul.fc.css.lusoteca.dataaccess.TituloRepository;

/**
 * Testes dos clubes (casos de uso A, B, C e E). Os dados de cada teste têm nomes e códigos únicos,
 * porque a base de dados não é limpa entre testes.
 */
@SpringBootTest
@AutoConfigureMockMvc
class ClubeTest {

  @Autowired private MockMvc mvc;
  @Autowired private ClubeRepository clubeRepository;
  @Autowired private TituloRepository tituloRepository;
  @Autowired private ExemplarRepository exemplarRepository;

  @Test
  void t1_clubeRegistadoApareceNaListagemDeClubes() throws Exception {
    String nome = "Clube " + unico();

    mvc.perform(
            post("/api/clubes")
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    "{\"nome\": \""
                        + nome
                        + "\", \"morada\": \"Rua A\", \"latitude\": 38.7, \"longitude\": -9.1,"
                        + " \"horario\": \"10h-20h\"}"))
        .andExpect(status().isCreated())
        .andExpect(jsonPath("$.nome").value(nome));

    mvc.perform(get("/api/clubes"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$[*].nome", hasItem(nome)));
  }

  @Test
  void t2_detalhesDeUmClubeMostramOsExemplaresQueLhePertencem() throws Exception {
    Clube clube = novoClube();
    Clube outroClube = novoClube();
    Titulo titulo = novoTitulo();
    String primeiro = unico();
    String segundo = unico();
    adicionarExemplar(clube, titulo, primeiro);
    adicionarExemplar(clube, titulo, segundo);
    // um exemplar do mesmo título noutro clube não pode aparecer nos detalhes deste clube
    exemplarRepository.save(new Exemplar(unico(), titulo, outroClube));

    mvc.perform(get("/api/clubes/" + clube.getId()))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.nome").value(clube.getNome()))
        .andExpect(jsonPath("$.exemplares.length()").value(2))
        .andExpect(jsonPath("$.exemplares[*].codigoBarras", containsInAnyOrder(primeiro, segundo)))
        .andExpect(jsonPath("$.exemplares[0].clubeId").value(clube.getId()))
        .andExpect(jsonPath("$.exemplares[0].estado").value("DISPONIVEL"));
  }

  private void adicionarExemplar(Clube clube, Titulo titulo, String codigoBarras) throws Exception {
    mvc.perform(
            post("/api/clubes/" + clube.getId() + "/exemplares")
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    "{\"tituloId\": "
                        + titulo.getId()
                        + ", \"codigoBarras\": \""
                        + codigoBarras
                        + "\"}"))
        .andExpect(status().isCreated());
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
