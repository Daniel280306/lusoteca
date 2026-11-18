package pt.ul.fc.css.lusoteca.presentation;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

/**
 * Autenticação mock: o cliente diz quem é no cabeçalho {@code X-User}, com o id do utilizador, e a
 * aplicação acredita. É o único sítio que lê esse cabeçalho, por isso a troca por um sistema de
 * autenticação real só muda esta classe, e não os controladores.
 */
@Component
public class Autenticacao {

  public static final String CABECALHO = "X-User";

  private final HttpServletRequest pedido;

  /** O Spring injeta aqui o pedido HTTP que está a ser tratado. */
  public Autenticacao(HttpServletRequest pedido) {
    this.pedido = pedido;
  }

  /**
   * Devolve o id do utilizador que faz o pedido. Se o cabeçalho faltar ou não for um número, o
   * pedido é recusado com {@code 400}.
   */
  public Long utilizadorId() {
    String valor = pedido.getHeader(CABECALHO);
    if (valor == null || valor.isBlank()) {
      throw new ResponseStatusException(
          HttpStatus.BAD_REQUEST, "Falta o cabeçalho " + CABECALHO + " com o id do utilizador");
    }
    try {
      return Long.valueOf(valor.trim());
    } catch (NumberFormatException e) {
      throw new ResponseStatusException(
          HttpStatus.BAD_REQUEST, "O cabeçalho " + CABECALHO + " tem de ser o id do utilizador");
    }
  }
}
