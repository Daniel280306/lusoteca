package pt.ul.fc.css.lusoteca.integration;

import java.time.LocalDate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

/**
 * Cliente da API REST do Pontoeiro (decisão 13). É o único sítio da LusoTeca que conhece os
 * endereços do Pontoeiro; a LusoTeca nunca acede à base de dados dele. Se o Pontoeiro não
 * responder, os métodos lançam {@link RestClientException}.
 */
@Component
public class PontoeiroClient {

  private final RestTemplate restTemplate;
  private final String url;

  /** O endereço vem do {@code application.properties}; no Docker, da variável PONTOEIRO_URL. */
  public PontoeiroClient(RestTemplate restTemplate, @Value("${pontoeiro.url}") String url) {
    this.restTemplate = restTemplate;
    this.url = url;
  }

  /**
   * Regista o membro. Se o email já existir, o Pontoeiro responde {@code 409}: conta como feito,
   * porque o membro já lá está (decisão 14).
   */
  public void registarMembro(String email, String nome) {
    try {
      restTemplate.postForEntity(
          url + "/api/membros", new RegistarMembroPedido(email, nome), Void.class);
    } catch (HttpClientErrorException e) {
      if (e.getStatusCode() != HttpStatus.CONFLICT) throw e;
    }
  }

  /**
   * Atribui pontos ao membro. O Pontoeiro responde {@code 201} se criou o lote ou {@code 200} se a
   * referência já tinha sido usada; nos dois casos os pontos estão lá uma única vez (decisão 14).
   */
  public void atribuirPontos(
      String email, int pontos, LocalDate dataValidade, String motivo, String referencia) {
    restTemplate.postForEntity(
        url + "/api/membros/{email}/atribuicoes",
        new AtribuirPontosPedido(pontos, dataValidade, motivo, referencia),
        Void.class,
        email);
  }

  /**
   * O saldo e o escalão do membro num dia. O {@code autor} é o email de quem consulta, que o
   * Pontoeiro regista. Se o membro não existir, o Pontoeiro responde {@code 404}.
   */
  public Saldo saldo(String email, LocalDate data, String autor) {
    return restTemplate.getForObject(
        url + "/api/membros/{email}/saldo?data={data}&autor={autor}",
        Saldo.class,
        email,
        data,
        autor);
  }

  /** A parte da resposta do saldo de que a LusoTeca precisa. */
  public record Saldo(int saldo, String escalao) {}

  /** O corpo do registo de um membro na API do Pontoeiro. */
  record RegistarMembroPedido(String email, String nome) {}

  /** O corpo de uma atribuição de pontos na API do Pontoeiro. */
  record AtribuirPontosPedido(
      int pontos, LocalDate dataValidade, String motivo, String referenciaExterna) {}
}
