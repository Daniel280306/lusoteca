package pt.ul.fc.css.lusoteca.javafx.model;

import java.time.LocalDate;

/**
 * Um aluguer do histórico de um sócio (AluguerResponseDto do backend). A data de devolução é null
 * enquanto o exemplar não for devolvido.
 */
public record Aluguer(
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

  public boolean isDevolvido() {
    return dataDevolucao != null;
  }
}
