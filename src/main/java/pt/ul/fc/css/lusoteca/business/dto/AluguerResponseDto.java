package pt.ul.fc.css.lusoteca.business.dto;

import java.time.LocalDate;
import pt.ul.fc.css.lusoteca.business.entity.Aluguer;
import pt.ul.fc.css.lusoteca.business.entity.Exemplar;

/**
 * Um aluguer. A data de devolução fica a {@code null} enquanto o exemplar não for devolvido, e
 * {@code foraDoPrazo} só passa a {@code true} se a devolução for depois da data prevista.
 */
public record AluguerResponseDto(
    Long id,
    Long socioId,
    Long tituloId,
    Long clubeId,
    Long exemplarId,
    String codigoBarras,
    LocalDate dataLevantamento,
    LocalDate dataPrevistaDevolucao,
    LocalDate dataDevolucao,
    boolean foraDoPrazo) {

  public static AluguerResponseDto from(Aluguer aluguer) {
    Exemplar exemplar = aluguer.getExemplar();
    return new AluguerResponseDto(
        aluguer.getId(),
        aluguer.getSocio().getId(),
        exemplar.getTitulo().getId(),
        exemplar.getClube().getId(),
        exemplar.getId(),
        exemplar.getCodigoBarras(),
        aluguer.getDataLevantamento(),
        aluguer.getDataPrevistaDevolucao(),
        aluguer.getDataDevolucao(),
        aluguer.isForaDoPrazo());
  }
}
