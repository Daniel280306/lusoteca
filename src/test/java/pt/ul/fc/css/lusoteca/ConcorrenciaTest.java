package pt.ul.fc.css.lusoteca;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import pt.ul.fc.css.lusoteca.business.entity.Clube;
import pt.ul.fc.css.lusoteca.business.entity.EstadoExemplar;
import pt.ul.fc.css.lusoteca.business.entity.EstadoReserva;
import pt.ul.fc.css.lusoteca.business.entity.Exemplar;
import pt.ul.fc.css.lusoteca.business.entity.Livro;
import pt.ul.fc.css.lusoteca.business.entity.Socio;
import pt.ul.fc.css.lusoteca.business.entity.Subscricao;
import pt.ul.fc.css.lusoteca.business.entity.Titulo;
import pt.ul.fc.css.lusoteca.dataaccess.AluguerRepository;
import pt.ul.fc.css.lusoteca.dataaccess.ClubeRepository;
import pt.ul.fc.css.lusoteca.dataaccess.ExemplarRepository;
import pt.ul.fc.css.lusoteca.dataaccess.ReservaRepository;
import pt.ul.fc.css.lusoteca.dataaccess.SubscricaoRepository;
import pt.ul.fc.css.lusoteca.dataaccess.TituloRepository;
import pt.ul.fc.css.lusoteca.dataaccess.UtilizadorRepository;

/**
 * Testes de concorrência (decisão 7). Dois sócios fazem o pedido ao mesmo tempo, em duas threads
 * que arrancam juntas. Seja qual for a ordem em que os pedidos chegam, um é aceite e o outro é
 * recusado com 409, quer por já não haver exemplar disponível, quer pelo bloqueio otimista.
 */
@SpringBootTest
@AutoConfigureMockMvc
class ConcorrenciaTest {

  @Autowired private MockMvc mvc;
  @Autowired private ClubeRepository clubeRepository;
  @Autowired private TituloRepository tituloRepository;
  @Autowired private ExemplarRepository exemplarRepository;
  @Autowired private SubscricaoRepository subscricaoRepository;
  @Autowired private UtilizadorRepository utilizadorRepository;
  @Autowired private ReservaRepository reservaRepository;
  @Autowired private AluguerRepository aluguerRepository;

  @Test
  void t20_doisSociosAReservarOUltimoExemplarSoUmConsegue() throws Exception {
    Exemplar ultimo = novoExemplar();
    String corpo =
        "{\"tituloId\": "
            + ultimo.getTitulo().getId()
            + ", \"clubeId\": "
            + ultimo.getClube().getId()
            + "}";

    List<Integer> estados =
        emSimultaneo(socio -> post("/api/reservas").header("X-User", socio.getId()).content(corpo));

    assertEquals(List.of(201, 409), estados);
    assertEquals(EstadoExemplar.RESERVADO, estadoDe(ultimo));
    long reservasAtivas =
        reservaRepository.findAll().stream()
            .filter(r -> r.getExemplar().getId().equals(ultimo.getId()))
            .filter(r -> r.getEstado() == EstadoReserva.ATIVA)
            .count();
    assertEquals(1, reservasAtivas);
  }

  @Test
  void t20_doisSociosALevantarOUltimoExemplarSoUmConsegue() throws Exception {
    Exemplar ultimo = novoExemplar();
    String corpo = "{\"codigoBarras\": \"" + ultimo.getCodigoBarras() + "\"}";

    List<Integer> estados =
        emSimultaneo(
            socio -> post("/api/alugueres").header("X-User", socio.getId()).content(corpo));

    assertEquals(List.of(201, 409), estados);
    assertEquals(EstadoExemplar.ALUGADO, estadoDe(ultimo));
    long alugueresAtivos =
        aluguerRepository.findAll().stream()
            .filter(a -> a.getExemplar().getId().equals(ultimo.getId()))
            .filter(a -> a.isAtivo())
            .count();
    assertEquals(1, alugueresAtivos);
  }

  /** Pedido de um sócio, a construir para cada um dos dois sócios. */
  private interface Pedido {
    MockHttpServletRequestBuilder para(Socio socio);
  }

  /**
   * Dois sócios diferentes fazem o pedido ao mesmo tempo. Devolve os dois códigos HTTP por ordem
   * crescente, porque não se sabe qual dos dois chega primeiro.
   */
  private List<Integer> emSimultaneo(Pedido pedido) throws Exception {
    List<Socio> socios = List.of(novoSocio(), novoSocio());
    CountDownLatch partida = new CountDownLatch(1);
    ExecutorService threads = Executors.newFixedThreadPool(2);
    try {
      List<Future<Integer>> respostas = new ArrayList<>();
      for (Socio socio : socios) {
        Callable<Integer> tarefa =
            () -> {
              partida.await();
              return mvc.perform(pedido.para(socio).contentType(MediaType.APPLICATION_JSON))
                  .andReturn()
                  .getResponse()
                  .getStatus();
            };
        respostas.add(threads.submit(tarefa));
      }
      partida.countDown();
      List<Integer> estados = new ArrayList<>();
      for (Future<Integer> resposta : respostas) {
        estados.add(resposta.get());
      }
      estados.sort(null);
      return estados;
    } finally {
      threads.shutdown();
    }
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

  private Socio novoSocio() {
    Subscricao base = subscricaoRepository.save(new Subscricao("BASE", 2, 14));
    return utilizadorRepository.save(new Socio("Sócio", unico() + "@exemplo.pt", base));
  }

  private static String unico() {
    return UUID.randomUUID().toString();
  }
}
