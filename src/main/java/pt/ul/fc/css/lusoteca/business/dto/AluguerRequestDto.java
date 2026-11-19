package pt.ul.fc.css.lusoteca.business.dto;

import jakarta.validation.constraints.AssertTrue;

/**
 * Pedido para levantar um exemplar. Com reserva, traz o id da reserva; sem reserva, traz o código
 * de barras do exemplar. Tem de trazer exatamente um dos dois. O sócio é quem faz o pedido
 * (cabeçalho X-User).
 */
public record AluguerRequestDto(Long reservaId, String codigoBarras) {

  @AssertTrue(message = "Indique o id da reserva ou o código de barras do exemplar, e só um deles")
  public boolean isReservaOuCodigoBarras() {
    boolean temReserva = reservaId != null;
    boolean temCodigo = codigoBarras != null && !codigoBarras.isBlank();
    return temReserva != temCodigo;
  }
}
