package pt.ul.fc.css.lusoteca;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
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
import pt.ul.fc.css.lusoteca.business.entity.PedidoPontoeiro;
import pt.ul.fc.css.lusoteca.business.entity.RegraPontos;
import pt.ul.fc.css.lusoteca.business.entity.Socio;
import pt.ul.fc.css.lusoteca.business.entity.Subscricao;
import pt.ul.fc.css.lusoteca.business.entity.TipoPedidoPontoeiro;
import pt.ul.fc.css.lusoteca.business.entity.Titulo;
import pt.ul.fc.css.lusoteca.dataaccess.AluguerRepository;
import pt.ul.fc.css.lusoteca.dataaccess.ClubeRepository;
import pt.ul.fc.css.lusoteca.dataaccess.ExemplarRepository;
import pt.ul.fc.css.lusoteca.dataaccess.PedidoPontoeiroRepository;
import pt.ul.fc.css.lusoteca.dataaccess.RegraPontosRepository;
import pt.ul.fc.css.lusoteca.dataaccess.SubscricaoRepository;
import pt.ul.fc.css.lusoteca.dataaccess.TituloRepository;
import pt.ul.fc.css.lusoteca.dataaccess.UtilizadorRepository;

/**
 * Testes do caso de uso V (fase 3): os pontos de uma devolução dentro do prazo, e o registo do
 * sócio no Pontoeiro (decisão 16). Nos testes o Pontoeiro não está a correr, por isso também se
 * verifica que os casos de uso funcionam sem ele e que os pedidos ficam pendentes (decisão 15).
 */
@SpringBootTest
@AutoConfigureMockMvc
class PontosTest {

  @Autowired private MockMvc mvc;
  @Autowired private ClubeRepository clubeRepository;
  @Autowired private TituloRepository tituloRepository;
  @Autowired private ExemplarRepository exemplarRepository;
  @Autowired private SubscricaoRepository subscricaoRepository;
  @Autowired private UtilizadorRepository utilizadorRepository;
  @Autowired private AluguerRepository aluguerRepository;
  @Autowired private RegraPontosRepository regraPontosRepository;
  @Autowired private PedidoPontoeiroRepository pedidoRepository;

  /** Os testes não carregam o data.sql: a regra da devolução no prazo é criada aqui, uma vez. */
  @BeforeEach
  void regraDaDevolucaoNoPrazo() {
    if (regraPontosRepository.findByEvento(RegraPontos.DEVOLUCAO_NO_PRAZO).isEmpty()) {
      regraPontosRepository.save(new RegraPontos(RegraPontos.DEVOLUCAO_NO_PRAZO, 10, 12));
    }
  }

  @Test
  void devolucaoDentroDoPrazoPedePontosMesmoComOPontoeiroDesligado() throws Exception {
    LocalDate hoje = LocalDate.now();
    Socio socio = novoSocio();
    Exemplar exemplar = novoExemplar();
    String levantado =
        mvc.perform(
                post("/api/alugueres")
                    .header("X-User", socio.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("{\"codigoBarras\": \"" + exemplar.getCodigoBarras() + "\"}"))
            .andExpect(status().isCreated())
            .andReturn()
            .getResponse()
            .getContentAsString();
    Number aluguerId = JsonPath.read(levantado, "$.id");

    // a devolução corre bem e o exemplar fica disponível, apesar de o Pontoeiro estar desligado
    devolver(socio, aluguerId.longValue())
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.foraDoPrazo").value(false));
    assertEquals(
        EstadoExemplar.DISPONIVEL,
        exemplarRepository.findById(exemplar.getId()).orElseThrow().getEstado());

    // fica um pedido pendente com os valores da regra e o aluguer como referência
    List<PedidoPontoeiro> pedidos = pedidosDoAluguer(aluguerId.longValue());
    assertEquals(1, pedidos.size());
    PedidoPontoeiro pedido = pedidos.get(0);
    assertEquals(TipoPedidoPontoeiro.ATRIBUIR_PONTOS, pedido.getTipo());
    assertEquals(socio.getEmail(), pedido.getEmail());
    assertEquals(10, pedido.getPontos());
    assertEquals(hoje.plusMonths(12), pedido.getDataValidade());
    assertFalse(pedido.isEnviado());
  }

  @Test
  void devolucaoForaDoPrazoNaoPedePontos() throws Exception {
    LocalDate hoje = LocalDate.now();
    Socio socio = novoSocio();
    Exemplar exemplar = novoExemplar();
    exemplar.alugar();
    exemplarRepository.save(exemplar);
    Aluguer atrasado =
        aluguerRepository.save(new Aluguer(socio, exemplar, hoje.minusDays(16), hoje.minusDays(2)));

    devolver(socio, atrasado.getId())
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.foraDoPrazo").value(true));

    assertTrue(pedidosDoAluguer(atrasado.getId()).isEmpty());
  }

  @Test
  void noProprioDiaPrevistoAindaHaPontos() throws Exception {
    LocalDate hoje = LocalDate.now();
    Socio socio = novoSocio();
    Exemplar exemplar = novoExemplar();
    exemplar.alugar();
    exemplarRepository.save(exemplar);
    Aluguer noLimite =
        aluguerRepository.save(new Aluguer(socio, exemplar, hoje.minusDays(14), hoje));

    devolver(socio, noLimite.getId()).andExpect(status().isOk());

    assertEquals(1, pedidosDoAluguer(noLimite.getId()).size());
  }

  @Test
  void registarSocioPedeORegistoNoPontoeiroMesmoComEleDesligado() throws Exception {
    Subscricao base = subscricaoRepository.save(new Subscricao("BASE", 2, 14));
    String email = unico() + "@exemplo.pt";

    mvc.perform(
            post("/api/utilizadores/socios")
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    "{\"nome\": \"Novo Sócio\", \"email\": \""
                        + email
                        + "\", \"subscricaoId\": "
                        + base.getId()
                        + "}"))
        .andExpect(status().isCreated());

    List<PedidoPontoeiro> pedidos =
        pedidoRepository.findAll().stream().filter(p -> email.equals(p.getEmail())).toList();
    assertEquals(1, pedidos.size());
    assertEquals(TipoPedidoPontoeiro.REGISTAR_MEMBRO, pedidos.get(0).getTipo());
    assertEquals("Novo Sócio", pedidos.get(0).getNome());
    assertFalse(pedidos.get(0).isEnviado());
  }

  private ResultActions devolver(Socio socio, Long aluguerId) throws Exception {
    return mvc.perform(
        post("/api/alugueres/" + aluguerId + "/devolucao").header("X-User", socio.getId()));
  }

  private List<PedidoPontoeiro> pedidosDoAluguer(Long aluguerId) {
    return pedidoRepository.findAll().stream()
        .filter(p -> ("aluguer-" + aluguerId).equals(p.getReferencia()))
        .toList();
  }

  private Exemplar novoExemplar() {
    Clube clube =
        clubeRepository.save(new Clube("Clube " + unico(), "Rua A", 38.7, -9.1, "10h-20h"));
    Titulo titulo =
        tituloRepository.save(new Livro("Os Maias", "Porto Editora", 1888, unico(), "Eça"));
    return exemplarRepository.save(new Exemplar(unico(), titulo, clube));
  }

  private Socio novoSocio() {
    Subscricao base = subscricaoRepository.save(new Subscricao("BASE", 2, 14));
    return utilizadorRepository.save(new Socio("Sócio", unico() + "@exemplo.pt", base));
  }

  private static String unico() {
    return UUID.randomUUID().toString();
  }
}
