package pt.ul.fc.css.lusoteca;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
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
import pt.ul.fc.css.lusoteca.business.entity.EstadoExemplar;
import pt.ul.fc.css.lusoteca.business.entity.Exemplar;
import pt.ul.fc.css.lusoteca.business.entity.Funcionario;
import pt.ul.fc.css.lusoteca.business.entity.Livro;
import pt.ul.fc.css.lusoteca.business.entity.Restauro;
import pt.ul.fc.css.lusoteca.business.entity.Titulo;
import pt.ul.fc.css.lusoteca.dataaccess.ClubeRepository;
import pt.ul.fc.css.lusoteca.dataaccess.ExemplarRepository;
import pt.ul.fc.css.lusoteca.dataaccess.RestauroRepository;
import pt.ul.fc.css.lusoteca.dataaccess.TituloRepository;
import pt.ul.fc.css.lusoteca.dataaccess.UtilizadorRepository;

/**
 * Testes dos restauros (casos de uso H e G). Os dados de cada teste são criados pelos repositórios,
 * com códigos e emails únicos, porque a base de dados não é limpa entre testes.
 */
@SpringBootTest
@AutoConfigureMockMvc
class RestauroTest {

  @Autowired private MockMvc mvc;
  @Autowired private ClubeRepository clubeRepository;
  @Autowired private TituloRepository tituloRepository;
  @Autowired private ExemplarRepository exemplarRepository;
  @Autowired private UtilizadorRepository utilizadorRepository;
  @Autowired private RestauroRepository restauroRepository;

  @Test
  void t10_restauroFicaAssociadoAoExemplarEAoFuncionarioComDataDeInicioESemDataDeFim()
      throws Exception {
    Clube clube = novoClube();
    Exemplar exemplar = novoExemplar(clube);
    Funcionario funcionario = novoFuncionario(clube);

    String resposta =
        registarRestauro(funcionario, exemplar)
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.exemplarId").value(exemplar.getId()))
            .andExpect(jsonPath("$.funcionarioId").value(funcionario.getId()))
            .andExpect(jsonPath("$.dataInicio").value(LocalDate.now().toString()))
            .andExpect(jsonPath("$.dataFim").isEmpty())
            .andExpect(jsonPath("$.estadoExemplar").value("EM_RESTAURO"))
            .andReturn()
            .getResponse()
            .getContentAsString();

    Restauro restauro = restauroDe(resposta);
    assertEquals(exemplar.getId(), restauro.getExemplar().getId());
    assertEquals(funcionario.getId(), restauro.getFuncionario().getId());
    assertEquals(LocalDate.now(), restauro.getDataInicio());
    assertNull(restauro.getDataFim());
    assertEquals(EstadoExemplar.EM_RESTAURO, estadoDe(exemplar));
  }

  @Test
  void t10_sairDoRestauroRegistaADataDeFim() throws Exception {
    Clube clube = novoClube();
    Exemplar exemplar = novoExemplar(clube);
    String resposta =
        registarRestauro(novoFuncionario(clube), exemplar)
            .andExpect(status().isCreated())
            .andReturn()
            .getResponse()
            .getContentAsString();

    mvc.perform(
            patch("/api/exemplares/" + exemplar.getId() + "/estado")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"estado\": \"DISPONIVEL\"}"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.estado").value("DISPONIVEL"));

    assertEquals(LocalDate.now(), restauroDe(resposta).getDataFim());
    assertEquals(EstadoExemplar.DISPONIVEL, estadoDe(exemplar));
  }

  private ResultActions registarRestauro(Funcionario funcionario, Exemplar exemplar)
      throws Exception {
    return mvc.perform(
        post("/api/exemplares/" + exemplar.getId() + "/restauros")
            .header("X-User", funcionario.getId())
            .contentType(MediaType.APPLICATION_JSON)
            .content("{\"descricao\": \"Capa rasgada\", \"custo\": 12.50}"));
  }

  private Restauro restauroDe(String resposta) {
    Number id = JsonPath.read(resposta, "$.id");
    return restauroRepository.findById(id.longValue()).orElseThrow();
  }

  private EstadoExemplar estadoDe(Exemplar exemplar) {
    return exemplarRepository.findById(exemplar.getId()).orElseThrow().getEstado();
  }

  private Clube novoClube() {
    return clubeRepository.save(new Clube("Clube " + unico(), "Rua A", 38.7, -9.1, "10h-20h"));
  }

  private Exemplar novoExemplar(Clube clube) {
    Titulo titulo =
        tituloRepository.save(new Livro("Os Maias", "Porto Editora", 1888, unico(), "Eça"));
    return exemplarRepository.save(new Exemplar(unico(), titulo, clube));
  }

  private Funcionario novoFuncionario(Clube clube) {
    return utilizadorRepository.save(
        new Funcionario("Funcionário", unico() + "@exemplo.pt", clube));
  }

  private static String unico() {
    return UUID.randomUUID().toString();
  }
}
