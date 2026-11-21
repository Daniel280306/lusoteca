package pt.ul.fc.css.lusoteca;

import static org.junit.jupiter.api.Assertions.assertEquals;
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
import pt.ul.fc.css.lusoteca.business.entity.Aluguer;
import pt.ul.fc.css.lusoteca.business.entity.Clube;
import pt.ul.fc.css.lusoteca.business.entity.EstadoExemplar;
import pt.ul.fc.css.lusoteca.business.entity.Exemplar;
import pt.ul.fc.css.lusoteca.business.entity.Livro;
import pt.ul.fc.css.lusoteca.business.entity.Socio;
import pt.ul.fc.css.lusoteca.business.entity.Subscricao;
import pt.ul.fc.css.lusoteca.business.entity.Titulo;
import pt.ul.fc.css.lusoteca.dataaccess.AluguerRepository;
import pt.ul.fc.css.lusoteca.dataaccess.ClubeRepository;
import pt.ul.fc.css.lusoteca.dataaccess.ExemplarRepository;
import pt.ul.fc.css.lusoteca.dataaccess.SubscricaoRepository;
import pt.ul.fc.css.lusoteca.dataaccess.TituloRepository;
import pt.ul.fc.css.lusoteca.dataaccess.UtilizadorRepository;

/**
 * Testes dos alugueres (casos de uso N e O). Os valores das subscrições são os da tabela do
 * enunciado: BASE com 2 alugueres e 14 dias, PLUS com 5 alugueres e 21 dias. Os dados de cada teste
 * são criados pelos repositórios, com códigos e emails únicos, porque a base de dados não é limpa
 * entre testes.
 */
@SpringBootTest
@AutoConfigureMockMvc
class AluguerTest {

  @Autowired private MockMvc mvc;
  @Autowired private ClubeRepository clubeRepository;
  @Autowired private TituloRepository tituloRepository;
  @Autowired private ExemplarRepository exemplarRepository;
  @Autowired private SubscricaoRepository subscricaoRepository;
  @Autowired private UtilizadorRepository utilizadorRepository;
  @Autowired private AluguerRepository aluguerRepository;

  @Test
  void t15_aluguerTemDataDeLevantamentoEDataPrevistaPelaSubscricao() throws Exception {
    LocalDate hoje = LocalDate.now();
    Exemplar paraBase = novoExemplar();
    Exemplar paraPlus = novoExemplar();

    levantar(novoSocio("BASE", 2, 14), paraBase)
        .andExpect(status().isCreated())
        .andExpect(jsonPath("$.dataLevantamento").value(hoje.toString()))
        .andExpect(jsonPath("$.dataPrevistaDevolucao").value(hoje.plusDays(14).toString()))
        .andExpect(jsonPath("$.dataDevolucao").doesNotExist());

    // o prazo depende da subscrição do sócio
    levantar(novoSocio("PLUS", 5, 21), paraPlus)
        .andExpect(status().isCreated())
        .andExpect(jsonPath("$.dataPrevistaDevolucao").value(hoje.plusDays(21).toString()));
  }

  @Test
  void t16_devolucaoRegistaADataEfetivaEDistingueDentroEForaDoPrazo() throws Exception {
    LocalDate hoje = LocalDate.now();
    Socio socio = novoSocio("BASE", 2, 14);

    // dentro do prazo: levantado e devolvido hoje
    String levantado =
        levantar(socio, novoExemplar())
            .andExpect(status().isCreated())
            .andReturn()
            .getResponse()
            .getContentAsString();
    Number dentroId = JsonPath.read(levantado, "$.id");
    devolver(socio, dentroId)
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.dataDevolucao").value(hoje.toString()))
        .andExpect(jsonPath("$.foraDoPrazo").value(false));

    // fora do prazo: um aluguer antigo, que devia ter sido devolvido há 2 dias
    Exemplar exemplar = novoExemplar();
    exemplar.alugar();
    exemplarRepository.save(exemplar);
    Aluguer atrasado =
        aluguerRepository.save(new Aluguer(socio, exemplar, hoje.minusDays(16), hoje.minusDays(2)));
    devolver(socio, atrasado.getId())
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.dataDevolucao").value(hoje.toString()))
        .andExpect(jsonPath("$.foraDoPrazo").value(true));

    // a data efetiva fica guardada
    assertEquals(
        hoje, aluguerRepository.findById(atrasado.getId()).orElseThrow().getDataDevolucao());
  }

  @Test
  void t17_socioNaoExcedeOLimiteDaSubscricaoEAsReservasNaoContam() throws Exception {
    Socio socio = novoSocio("BASE", 2, 14);

    // uma reserva ativa não ocupa vaga
    Exemplar reservado = novoExemplar();
    mvc.perform(
            post("/api/reservas")
                .header("X-User", socio.getId())
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    "{\"tituloId\": "
                        + reservado.getTitulo().getId()
                        + ", \"clubeId\": "
                        + reservado.getClube().getId()
                        + "}"))
        .andExpect(status().isCreated());

    levantar(socio, novoExemplar()).andExpect(status().isCreated());
    levantar(socio, novoExemplar()).andExpect(status().isCreated());

    // o 3.º aluguer em simultâneo passa o limite da BASE (2)
    Exemplar terceiro = novoExemplar();
    levantar(socio, terceiro).andExpect(status().isConflict());

    assertEquals(EstadoExemplar.DISPONIVEL, estadoDe(terceiro));
    assertEquals(2, aluguerRepository.countBySocioAndDataDevolucaoIsNull(socio));
  }

  @Test
  void t18_devolverLibertaAVagaEOSocioPodeVoltarALevantar() throws Exception {
    Socio socio = novoSocio("BASE", 2, 14);
    String primeiro =
        levantar(socio, novoExemplar())
            .andExpect(status().isCreated())
            .andReturn()
            .getResponse()
            .getContentAsString();
    levantar(socio, novoExemplar()).andExpect(status().isCreated());
    Exemplar outro = novoExemplar();
    levantar(socio, outro).andExpect(status().isConflict());

    devolver(socio, JsonPath.read(primeiro, "$.id")).andExpect(status().isOk());

    // com uma vaga livre, o mesmo pedido que foi recusado passa a ser aceite
    levantar(socio, outro).andExpect(status().isCreated());
    assertEquals(EstadoExemplar.ALUGADO, estadoDe(outro));
  }

  private ResultActions levantar(Socio socio, Exemplar exemplar) throws Exception {
    return mvc.perform(
        post("/api/alugueres")
            .header("X-User", socio.getId())
            .contentType(MediaType.APPLICATION_JSON)
            .content("{\"codigoBarras\": \"" + exemplar.getCodigoBarras() + "\"}"));
  }

  private ResultActions devolver(Socio socio, Number aluguerId) throws Exception {
    return mvc.perform(
        post("/api/alugueres/" + aluguerId + "/devolucao").header("X-User", socio.getId()));
  }

  private EstadoExemplar estadoDe(Exemplar exemplar) {
    return exemplarRepository.findById(exemplar.getId()).orElseThrow().getEstado();
  }

  private Exemplar novoExemplar() {
    Clube clube =
        clubeRepository.save(new Clube("Clube " + unico(), "Rua A", 38.7, -9.1, "10h-20h"));
    Titulo titulo =
        tituloRepository.save(new Livro("Os Maias", "Porto Editora", 1888, unico(), "Eça"));
    return exemplarRepository.save(new Exemplar(unico(), titulo, clube));
  }

  private Socio novoSocio(String subscricao, int maxAlugueres, int prazoDias) {
    Subscricao s = subscricaoRepository.save(new Subscricao(subscricao, maxAlugueres, prazoDias));
    return utilizadorRepository.save(new Socio("Sócio", unico() + "@exemplo.pt", s));
  }

  private static String unico() {
    return UUID.randomUUID().toString();
  }
}
