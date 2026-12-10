package pt.ul.fc.css.lusoteca.javafx.api;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.List;

/**
 * A única classe da aplicação que fala com a LusoTeca. Envia os pedidos HTTP à API REST, junta o
 * cabeçalho {@code X-User} com o id do funcionário que entrou, e converte o JSON em objetos Java (e
 * vice-versa) com o Jackson. Assim, os ecrãs não sabem nada de HTTP nem de JSON.
 */
public class ApiClient {

  private final HttpClient http = HttpClient.newHttpClient();

  /** Converte JSON ↔ objetos. Ignora campos que a aplicação não usa e percebe datas. */
  private final ObjectMapper json =
      new ObjectMapper()
          .registerModule(new JavaTimeModule())
          .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);

  private final String urlBase;

  /** O id do funcionário com sessão iniciada; vai no cabeçalho X-User de cada pedido. */
  private Long utilizadorId;

  public ApiClient(String urlBase) {
    this.urlBase = urlBase;
  }

  public String getUrlBase() {
    return urlBase;
  }

  public void setUtilizadorId(Long utilizadorId) {
    this.utilizadorId = utilizadorId;
  }

  /** GET que devolve um objeto, por exemplo {@code get("/api/clubes/1", Clube.class)}. */
  public <T> T get(String caminho, Class<T> tipo) {
    return enviar(pedido(caminho).GET(), json.constructType(tipo));
  }

  /** GET que devolve uma lista, por exemplo {@code getLista("/api/clubes", Clube.class)}. */
  public <T> List<T> getLista(String caminho, Class<T> tipoElemento) {
    return enviar(
        pedido(caminho).GET(),
        json.getTypeFactory().constructCollectionType(List.class, tipoElemento));
  }

  /** POST com um corpo em JSON, que devolve um objeto (por exemplo, o clube criado). */
  public <T> T post(String caminho, Object corpo, Class<T> tipo) {
    try {
      HttpRequest.Builder pedido =
          pedido(caminho)
              .header("Content-Type", "application/json")
              .POST(HttpRequest.BodyPublishers.ofString(json.writeValueAsString(corpo)));
      return enviar(pedido, json.constructType(tipo));
    } catch (IOException e) {
      throw new ApiException(0, "Não foi possível converter o pedido em JSON: " + e.getMessage());
    }
  }

  /** Começa um pedido para o caminho dado, já com o X-User se houver sessão iniciada. */
  private HttpRequest.Builder pedido(String caminho) {
    HttpRequest.Builder pedido =
        HttpRequest.newBuilder(URI.create(urlBase + caminho)).header("Accept", "application/json");
    if (utilizadorId != null) {
      pedido.header("X-User", utilizadorId.toString());
    }
    return pedido;
  }

  /** Envia o pedido e converte a resposta; se for um erro, lança ApiException com a mensagem. */
  private <T> T enviar(HttpRequest.Builder pedido, JavaType tipo) {
    HttpResponse<String> resposta;
    try {
      resposta = http.send(pedido.build(), HttpResponse.BodyHandlers.ofString());
    } catch (IOException e) {
      throw new ApiException(0, "Não foi possível ligar à LusoTeca em " + urlBase + ".");
    } catch (InterruptedException e) {
      Thread.currentThread().interrupt();
      throw new ApiException(0, "O pedido foi interrompido.");
    }

    if (resposta.statusCode() >= 400) {
      throw new ApiException(resposta.statusCode(), mensagemDeErro(resposta));
    }
    try {
      return json.readValue(resposta.body(), tipo);
    } catch (IOException e) {
      throw new ApiException(resposta.statusCode(), "Resposta inesperada da LusoTeca.");
    }
  }

  /**
   * Os erros da LusoTeca vêm como ProblemDetail ({@code {"status":404,"detail":"..."}}): usa-se o
   * campo "detail", que tem a mensagem da regra de negócio.
   */
  private String mensagemDeErro(HttpResponse<String> resposta) {
    try {
      JsonNode corpo = json.readTree(resposta.body());
      if (corpo != null && corpo.hasNonNull("detail")) {
        return corpo.get("detail").asText();
      }
    } catch (IOException e) {
      // o corpo não é JSON: usa-se a mensagem genérica abaixo
    }
    return "A LusoTeca respondeu com o erro " + resposta.statusCode() + ".";
  }
}
