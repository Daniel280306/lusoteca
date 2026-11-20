package pt.ul.fc.css.lusoteca;

import static org.hamcrest.Matchers.nullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import java.time.LocalDate;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import pt.ul.fc.css.lusoteca.business.entity.Clube;
import pt.ul.fc.css.lusoteca.business.entity.Exemplar;
import pt.ul.fc.css.lusoteca.business.entity.Livro;
import pt.ul.fc.css.lusoteca.business.entity.Socio;
import pt.ul.fc.css.lusoteca.business.entity.Subscricao;
import pt.ul.fc.css.lusoteca.business.entity.Titulo;
import pt.ul.fc.css.lusoteca.dataaccess.ClubeRepository;
import pt.ul.fc.css.lusoteca.dataaccess.ExemplarRepository;
import pt.ul.fc.css.lusoteca.dataaccess.SubscricaoRepository;
import pt.ul.fc.css.lusoteca.dataaccess.TituloRepository;
import pt.ul.fc.css.lusoteca.dataaccess.UtilizadorRepository;

/**
 * Testes do histórico de um sócio. Os dados de cada teste são criados pelos repositórios, com
 * códigos e emails únicos, porque a base de dados não é limpa entre testes.
 */
@SpringBootTest
@AutoConfigureMockMvc
class HistoricoSocioTest {

  @Autowired private MockMvc mvc;
  @Autowired private ClubeRepository clubeRepository;
  @Autowired private TituloRepository tituloRepository;
  @Autowired private ExemplarRepository exemplarRepository;
  @Autowired private SubscricaoRepository subscricaoRepository;
  @Autowired private UtilizadorRepository utilizadorRepository;

  @Test
  void t19_historicoDoSocioDevolveOsAlugueresQueFezIncluindoOsDevolvidos() throws Exception {
    Clube clube = novoClube();
    Exemplar devolvido = novoExemplar(clube);
    Exemplar emCurso = novoExemplar(clube);
    Exemplar doOutroSocio = novoExemplar(clube);
    Socio socio = novoSocio();
    Socio outroSocio = novoSocio();

    Number aluguerId = levantarERetornarId(socio, devolvido);
    levantar(socio, emCurso).andExpect(status().isCreated());
    levantar(outroSocio, doOutroSocio).andExpect(status().isCreated());
    mvc.perform(post("/api/alugueres/" + aluguerId + "/devolucao").header("X-User", socio.getId()))
        .andExpect(status().isOk());

    // só os dois alugueres do sócio, do mais recente para o mais antigo; o devolvido também conta
    mvc.perform(get("/api/utilizadores/" + socio.getId() + "/alugueres"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.length()").value(2))
        .andExpect(jsonPath("$[0].exemplarId").value(emCurso.getId()))
        .andExpect(jsonPath("$[0].socioId").value(socio.getId()))
        .andExpect(jsonPath("$[0].dataDevolucao").value(nullValue()))
        .andExpect(jsonPath("$[1].id").value(aluguerId))
        .andExpect(jsonPath("$[1].exemplarId").value(devolvido.getId()))
        .andExpect(jsonPath("$[1].socioId").value(socio.getId()))
        .andExpect(jsonPath("$[1].dataDevolucao").value(LocalDate.now().toString()));
  }

  private ResultActions levantar(Socio socio, Exemplar exemplar) throws Exception {
    return mvc.perform(
        post("/api/alugueres")
            .header("X-User", socio.getId())
            .contentType(MediaType.APPLICATION_JSON)
            .content("{\"codigoBarras\": \"" + exemplar.getCodigoBarras() + "\"}"));
  }

  private Number levantarERetornarId(Socio socio, Exemplar exemplar) throws Exception {
    String resposta =
        levantar(socio, exemplar)
            .andExpect(status().isCreated())
            .andReturn()
            .getResponse()
            .getContentAsString();
    return JsonPath.read(resposta, "$.id");
  }

  private Clube novoClube() {
    return clubeRepository.save(new Clube("Clube " + unico(), "Rua A", 38.7, -9.1, "10h-20h"));
  }

  private Exemplar novoExemplar(Clube clube) {
    Titulo titulo =
        tituloRepository.save(new Livro("Os Maias", "Porto Editora", 1888, unico(), "Eça"));
    return exemplarRepository.save(new Exemplar(unico(), titulo, clube));
  }

  private Socio novoSocio() {
    Subscricao base = subscricaoRepository.save(new Subscricao("BASE", 5, 14));
    return utilizadorRepository.save(new Socio("Sócio", unico() + "@exemplo.pt", base));
  }

  private static String unico() {
    return UUID.randomUUID().toString();
  }
}
