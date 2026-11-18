package pt.ul.fc.css.lusoteca.business.dto;

import pt.ul.fc.css.lusoteca.business.entity.EstadoExemplar;
import pt.ul.fc.css.lusoteca.business.entity.Exemplar;

public record ExemplarResponseDto(
    Long id,
    String codigoBarras,
    EstadoExemplar estado,
    Long tituloId,
    String tituloNome,
    Long clubeId) {

  public static ExemplarResponseDto from(Exemplar exemplar) {
    return new ExemplarResponseDto(
        exemplar.getId(),
        exemplar.getCodigoBarras(),
        exemplar.getEstado(),
        exemplar.getTitulo().getId(),
        exemplar.getTitulo().getNome(),
        exemplar.getClube().getId());
  }
}
