package pt.ul.fc.css.lusoteca;

import static org.junit.jupiter.api.Assertions.assertEquals;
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
import pt.ul.fc.css.lusoteca.business.entity.Socio;
import pt.ul.fc.css.lusoteca.business.entity.Subscricao;
import pt.ul.fc.css.lusoteca.business.entity.Titulo;
import pt.ul.fc.css.lusoteca.dataaccess.ClubeRepository;
import pt.ul.fc.css.lusoteca.dataaccess.ExemplarRepository;
import pt.ul.fc.css.lusoteca.dataaccess.SubscricaoRepository;
import pt.ul.fc.css.lusoteca.dataaccess.TituloRepository;
import pt.ul.fc.css.lusoteca.dataaccess.UtilizadorRepository;

/**
 * Testes das reservas (casos de uso L e M). Os dados de cada teste são criados pelos repositórios,
 * com códigos e emails únicos, porque a base de dados não é limpa entre testes.
 */
@SpringBootTest
@AutoConfigureMockMvc
class ReservaTest {

  @Autowired private MockMvc mvc;
  @Autowired private ClubeRepository clubeRepository;
  @Autowired private TituloRepository tituloRepository;
  @Autowired private ExemplarRepository exemplarRepository;
  @Autowired private SubscricaoRepository subscricaoRepository;
  @Autowired private UtilizadorRepository utilizadorRepository;

  @Test
  void t11_reservaRetemUmExemplarDisponivelDoTituloNoClube() throws Exception {
    Clube clube = novoClube();
    Titulo titulo = novoTitulo();
    Exemplar exemplar = novoExemplar(titulo, clube);
    Socio socio = novoSocio();

    reservar(socio, titulo, clube)
        .andExpect(status().isCreated())
        .andExpect(jsonPath("$.estado").value("ATIVA"))
        .andExpect(jsonPath("$.exemplarId").value(exemplar.getId()))
        .andExpect(jsonPath("$.tituloId").value(titulo.getId()))
        .andExpect(jsonPath("$.clubeId").value(clube.getId()));

    assertEquals(EstadoExemplar.RESERVADO, estadoDe(exemplar));
  }

  @Test
  void t13_reservarTituloSemExemplaresDisponiveisNoClubeERejeitado() throws Exception {
    Clube clube = novoClube();
    Clube outroClube = novoClube();
    Titulo titulo = novoTitulo();
    Exemplar noOutroClube = novoExemplar(titulo, outroClube);
    Exemplar jaReservado = novoExemplar(titulo, clube);
    reservar(novoSocio(), titulo, clube).andExpect(status().isCreated());

    // no clube escolhido o único exemplar já está reservado; o do outro clube não conta
    reservar(novoSocio(), titulo, clube).andExpect(status().isConflict());

    assertEquals(EstadoExemplar.RESERVADO, estadoDe(jaReservado));
    assertEquals(EstadoExemplar.DISPONIVEL, estadoDe(noOutroClube));
  }

  @Test
  void t14_cancelarReservaVoltaATornarOExemplarDisponivelParaOutroSocio() throws Exception {
    Clube clube = novoClube();
    Titulo titulo = novoTitulo();
    Exemplar exemplar = novoExemplar(titulo, clube);
    Socio ana = novoSocio();
    Socio bruno = novoSocio();
    String reserva =
        reservar(ana, titulo, clube)
            .andExpect(status().isCreated())
            .andReturn()
            .getResponse()
            .getContentAsString();
    Number reservaId = JsonPath.read(reserva, "$.id");

    mvc.perform(post("/api/reservas/" + reservaId + "/cancelamento").header("X-User", ana.getId()))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.estado").value("CANCELADA"));

    assertEquals(EstadoExemplar.DISPONIVEL, estadoDe(exemplar));
    reservar(bruno, titulo, clube)
        .andExpect(status().isCreated())
        .andExpect(jsonPath("$.exemplarId").value(exemplar.getId()));
  }

  private ResultActions reservar(Socio socio, Titulo titulo, Clube clube) throws Exception {
    return mvc.perform(
        post("/api/reservas")
            .header("X-User", socio.getId())
            .contentType(MediaType.APPLICATION_JSON)
            .content("{\"tituloId\": " + titulo.getId() + ", \"clubeId\": " + clube.getId() + "}"));
  }

  private EstadoExemplar estadoDe(Exemplar exemplar) {
    return exemplarRepository.findById(exemplar.getId()).orElseThrow().getEstado();
  }

  private Clube novoClube() {
    return clubeRepository.save(new Clube("Clube " + unico(), "Rua A", 38.7, -9.1, "10h-20h"));
  }

  private Titulo novoTitulo() {
    return tituloRepository.save(new Livro("Os Maias", "Porto Editora", 1888, unico(), "Eça"));
  }

  private Exemplar novoExemplar(Titulo titulo, Clube clube) {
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
