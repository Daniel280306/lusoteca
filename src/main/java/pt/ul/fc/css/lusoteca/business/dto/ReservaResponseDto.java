package pt.ul.fc.css.lusoteca.business.dto;

import pt.ul.fc.css.lusoteca.business.entity.Exemplar;
import pt.ul.fc.css.lusoteca.business.entity.Reserva;

/** Uma reserva, com o exemplar que ficou retido. */
public record ReservaResponseDto(
    Long id,
    Long socioId,
    Long tituloId,
    Long clubeId,
    Long exemplarId,
    String codigoBarras,
    String estado) {

  public static ReservaResponseDto from(Reserva reserva) {
    Exemplar exemplar = reserva.getExemplar();
    return new ReservaResponseDto(
        reserva.getId(),
        reserva.getSocio().getId(),
        exemplar.getTitulo().getId(),
        exemplar.getClube().getId(),
        exemplar.getId(),
        exemplar.getCodigoBarras(),
        reserva.getEstado().name());
  }
}
