package pt.ul.fc.css.lusoteca.javafx.api;

/**
 * Um pedido à API que não correu bem: a LusoTeca respondeu com um erro (404, 409...) ou não
 * respondeu. Os ecrãs apanham-na e mostram a mensagem numa janela de alerta.
 */
public class ApiException extends RuntimeException {

  private static final long serialVersionUID = 1L;

  /** O código HTTP da resposta, ou 0 se não foi possível ligar à API. */
  private final int estado;

  public ApiException(int estado, String mensagem) {
    super(mensagem);
    this.estado = estado;
  }

  public int getEstado() {
    return estado;
  }
}
