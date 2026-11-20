package pt.ul.fc.css.lusoteca;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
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
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import pt.ul.fc.css.lusoteca.business.entity.Clube;
import pt.ul.fc.css.lusoteca.business.entity.Exemplar;
import pt.ul.fc.css.lusoteca.business.entity.Funcionario;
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
 * Testes dos erros: uma regra de negócio violada responde {@code 409} (nunca {@code 500}) e um
 * recurso inexistente responde {@code 404}. Os dados de cada teste são criados pelos repositórios,
 * com códigos e emails únicos, porque a base de dados não é limpa entre testes.
 */
@SpringBootTest
@AutoConfigureMockMvc
class ErrosTest {

  /** Um id que nenhum teste chega a criar. */
  private static final long NAO_EXISTE = 999_999_999L;

  @Autowired private MockMvc mvc;
  @Autowired private ClubeRepository clubeRepository;
  @Autowired private TituloRepository tituloRepository;
  @Autowired private ExemplarRepository exemplarRepository;
  @Autowired private SubscricaoRepository subscricaoRepository;
  @Autowired private UtilizadorRepository utilizadorRepository;

  // ---------- T21: regra de negócio violada -> 409, nunca 500 ----------

  @Test
  void t21_regrasDoCatalogoEDosUtilizadoresSaoRejeitadasCom409() throws Exception {
    Clube clube = novoClube();
    Exemplar exemplar = novoExemplar(clube);
    Socio socio = novoSocio(2);

    // código de barras repetido
    rejeitada(
        mvc.perform(
            json(
                post("/api/clubes/" + clube.getId() + "/exemplares"),
                "{\"tituloId\": "
                    + exemplar.getTitulo().getId()
                    + ", \"codigoBarras\": \""
                    + exemplar.getCodigoBarras()
                    + "\"}")));
    // email repetido
    rejeitada(
        mvc.perform(
            json(
                post("/api/utilizadores/socios"),
                "{\"nome\": \"Outro\", \"email\": \""
                    + socio.getEmail()
                    + "\", \"subscricaoId\": "
                    + socio.getSubscricao().getId()
                    + "}")));
  }

  @Test
  void t21_regrasDasReservasSaoRejeitadasCom409() throws Exception {
    Clube clube = novoClube();
    Exemplar exemplar = novoExemplar(clube);
    Titulo titulo = exemplar.getTitulo();
    Socio ana = novoSocio(2);
    Socio bruno = novoSocio(2);
    Funcionario funcionario = novoFuncionario(clube);

    // só os sócios reservam
    rejeitada(reservar(funcionario.getId(), titulo, clube));

    Number reservaId = idDe(reservar(ana.getId(), titulo, clube).andExpect(status().isCreated()));
    // o único exemplar já está reservado
    rejeitada(reservar(bruno.getId(), titulo, clube));
    // só quem reservou pode cancelar ou levantar
    rejeitada(
        mvc.perform(
            post("/api/reservas/" + reservaId + "/cancelamento").header("X-User", bruno.getId())));
    rejeitada(levantarComReserva(bruno, reservaId));

    mvc.perform(post("/api/reservas/" + reservaId + "/cancelamento").header("X-User", ana.getId()))
        .andExpect(status().isOk());
    // uma reserva cancelada não se cancela nem se levanta
    rejeitada(
        mvc.perform(
            post("/api/reservas/" + reservaId + "/cancelamento").header("X-User", ana.getId())));
    rejeitada(levantarComReserva(ana, reservaId));
  }

  @Test
  void t21_regrasDosAlugueresSaoRejeitadasCom409() throws Exception {
    Clube clube = novoClube();
    Exemplar primeiro = novoExemplar(clube);
    Exemplar segundo = novoExemplar(clube);
    Socio socio = novoSocio(1);
    Socio outro = novoSocio(1);
    Funcionario funcionario = novoFuncionario(clube);

    // só os sócios levantam
    rejeitada(levantar(funcionario.getId(), primeiro));

    Number aluguerId = idDe(levantar(socio.getId(), primeiro).andExpect(status().isCreated()));
    // o exemplar já está alugado
    rejeitada(levantar(outro.getId(), primeiro));
    // o sócio já está no limite da subscrição (1 aluguer)
    rejeitada(levantar(socio.getId(), segundo));
    // só quem alugou pode devolver
    rejeitada(devolver(outro, aluguerId));

    devolver(socio, aluguerId).andExpect(status().isOk());
    // não se devolve duas vezes
    rejeitada(devolver(socio, aluguerId));
  }

  @Test
  void t21_regrasDoEstadoEDosRestaurosSaoRejeitadasCom409() throws Exception {
    Clube clube = novoClube();
    Exemplar exemplar = novoExemplar(clube);
    Socio socio = novoSocio(2);
    Funcionario funcionario = novoFuncionario(clube);

    // só os funcionários registam restauros
    rejeitada(registarRestauro(socio.getId(), exemplar));
    // os estados RESERVADO, ALUGADO e EM_RESTAURO não se põem à mão
    rejeitada(alterarEstado(exemplar, "ALUGADO"));

    registarRestauro(funcionario.getId(), exemplar).andExpect(status().isCreated());
    // um exemplar em restauro não volta a entrar em restauro, não se aluga nem se dá como perdido
    rejeitada(registarRestauro(funcionario.getId(), exemplar));
    rejeitada(levantar(socio.getId(), exemplar));
    rejeitada(alterarEstado(exemplar, "PERDIDO"));
    // só os sócios têm histórico de alugueres
    rejeitada(mvc.perform(get("/api/utilizadores/" + funcionario.getId() + "/alugueres")));
  }

  // ---------- T22: recurso inexistente -> 404 ----------

  @Test
  void t22_clubesETitulosInexistentesRespondem404() throws Exception {
    Clube clube = novoClube();
    Titulo titulo = novoExemplar(clube).getTitulo();
    Socio socio = novoSocio(2);

    // clube inexistente
    naoEncontrado(mvc.perform(get("/api/clubes/" + NAO_EXISTE)));
    naoEncontrado(mvc.perform(get("/api/titulos?clube=" + NAO_EXISTE)));
    naoEncontrado(
        mvc.perform(
            json(
                post("/api/clubes/" + NAO_EXISTE + "/exemplares"),
                "{\"tituloId\": " + titulo.getId() + ", \"codigoBarras\": \"" + unico() + "\"}")));
    naoEncontrado(
        mvc.perform(
            json(
                post("/api/utilizadores/funcionarios"),
                "{\"nome\": \"F\", \"email\": \""
                    + unico()
                    + "@exemplo.pt\", \"clubeId\": "
                    + NAO_EXISTE
                    + "}")));
    naoEncontrado(
        mvc.perform(
            json(
                post("/api/reservas").header("X-User", socio.getId()),
                "{\"tituloId\": " + titulo.getId() + ", \"clubeId\": " + NAO_EXISTE + "}")));
    // título inexistente
    naoEncontrado(
        mvc.perform(
            json(
                post("/api/clubes/" + clube.getId() + "/exemplares"),
                "{\"tituloId\": " + NAO_EXISTE + ", \"codigoBarras\": \"" + unico() + "\"}")));
    naoEncontrado(
        mvc.perform(
            json(
                post("/api/reservas").header("X-User", socio.getId()),
                "{\"tituloId\": " + NAO_EXISTE + ", \"clubeId\": " + clube.getId() + "}")));
  }

  @Test
  void t22_exemplaresInexistentesRespondem404() throws Exception {
    Clube clube = novoClube();
    Socio socio = novoSocio(2);
    Funcionario funcionario = novoFuncionario(clube);

    naoEncontrado(
        mvc.perform(
            json(patch("/api/exemplares/" + NAO_EXISTE + "/estado"), "{\"estado\": \"PERDIDO\"}")));
    naoEncontrado(
        mvc.perform(
            json(
                post("/api/exemplares/" + NAO_EXISTE + "/restauros")
                    .header("X-User", funcionario.getId()),
                "{\"descricao\": \"Capa rasgada\", \"custo\": 10}")));
    naoEncontrado(
        mvc.perform(
            json(
                post("/api/alugueres").header("X-User", socio.getId()),
                "{\"codigoBarras\": \"" + unico() + "\"}")));
  }

  @Test
  void t22_sociosEUtilizadoresInexistentesRespondem404() throws Exception {
    Clube clube = novoClube();
    Exemplar exemplar = novoExemplar(clube);

    naoEncontrado(mvc.perform(get("/api/utilizadores/" + NAO_EXISTE)));
    naoEncontrado(mvc.perform(get("/api/utilizadores/" + NAO_EXISTE + "/alugueres")));
    // o utilizador do X-User não existe
    naoEncontrado(reservar(NAO_EXISTE, exemplar.getTitulo(), clube));
    naoEncontrado(levantar(NAO_EXISTE, exemplar));
    naoEncontrado(registarRestauro(NAO_EXISTE, exemplar));
    // a subscrição de um sócio novo não existe
    naoEncontrado(
        mvc.perform(
            json(
                post("/api/utilizadores/socios"),
                "{\"nome\": \"S\", \"email\": \""
                    + unico()
                    + "@exemplo.pt\", \"subscricaoId\": "
                    + NAO_EXISTE
                    + "}")));
  }

  @Test
  void t22_reservasEAlugueresInexistentesRespondem404() throws Exception {
    Socio socio = novoSocio(2);

    naoEncontrado(
        mvc.perform(
            post("/api/reservas/" + NAO_EXISTE + "/cancelamento").header("X-User", socio.getId())));
    naoEncontrado(levantarComReserva(socio, NAO_EXISTE));
    naoEncontrado(devolver(socio, NAO_EXISTE));
  }

  // ---------- auxiliares ----------

  /** Rejeitada por uma regra de negócio: 409 com a explicação no corpo, e não um erro interno. */
  private void rejeitada(ResultActions resposta) throws Exception {
    resposta
        .andExpect(status().isConflict())
        .andExpect(jsonPath("$.status").value(409))
        .andExpect(jsonPath("$.detail").isNotEmpty());
  }

  private void naoEncontrado(ResultActions resposta) throws Exception {
    resposta
        .andExpect(status().isNotFound())
        .andExpect(jsonPath("$.status").value(404))
        .andExpect(jsonPath("$.detail").isNotEmpty());
  }

  private MockHttpServletRequestBuilder json(MockHttpServletRequestBuilder pedido, String corpo) {
    return pedido.contentType(MediaType.APPLICATION_JSON).content(corpo);
  }

  private ResultActions reservar(Long utilizadorId, Titulo titulo, Clube clube) throws Exception {
    return mvc.perform(
        json(
            post("/api/reservas").header("X-User", utilizadorId),
            "{\"tituloId\": " + titulo.getId() + ", \"clubeId\": " + clube.getId() + "}"));
  }

  private ResultActions levantar(Long utilizadorId, Exemplar exemplar) throws Exception {
    return mvc.perform(
        json(
            post("/api/alugueres").header("X-User", utilizadorId),
            "{\"codigoBarras\": \"" + exemplar.getCodigoBarras() + "\"}"));
  }

  private ResultActions levantarComReserva(Socio socio, Number reservaId) throws Exception {
    return mvc.perform(
        json(
            post("/api/alugueres").header("X-User", socio.getId()),
            "{\"reservaId\": " + reservaId + "}"));
  }

  private ResultActions devolver(Socio socio, Number aluguerId) throws Exception {
    return mvc.perform(
        post("/api/alugueres/" + aluguerId + "/devolucao").header("X-User", socio.getId()));
  }

  private ResultActions registarRestauro(Long utilizadorId, Exemplar exemplar) throws Exception {
    return mvc.perform(
        json(
            post("/api/exemplares/" + exemplar.getId() + "/restauros")
                .header("X-User", utilizadorId),
            "{\"descricao\": \"Capa rasgada\", \"custo\": 10}"));
  }

  private ResultActions alterarEstado(Exemplar exemplar, String estado) throws Exception {
    return mvc.perform(
        json(
            patch("/api/exemplares/" + exemplar.getId() + "/estado"),
            "{\"estado\": \"" + estado + "\"}"));
  }

  private Number idDe(ResultActions resposta) throws Exception {
    return JsonPath.read(resposta.andReturn().getResponse().getContentAsString(), "$.id");
  }

  private Clube novoClube() {
    return clubeRepository.save(new Clube("Clube " + unico(), "Rua A", 38.7, -9.1, "10h-20h"));
  }

  private Exemplar novoExemplar(Clube clube) {
    Titulo titulo =
        tituloRepository.save(new Livro("Os Maias", "Porto Editora", 1888, unico(), "Eça"));
    return exemplarRepository.save(new Exemplar(unico(), titulo, clube));
  }

  private Socio novoSocio(int maxAlugueres) {
    Subscricao subscricao = subscricaoRepository.save(new Subscricao("BASE", maxAlugueres, 14));
    return utilizadorRepository.save(new Socio("Sócio", unico() + "@exemplo.pt", subscricao));
  }

  private Funcionario novoFuncionario(Clube clube) {
    return utilizadorRepository.save(
        new Funcionario("Funcionário", unico() + "@exemplo.pt", clube));
  }

  private static String unico() {
    return UUID.randomUUID().toString();
  }
}
