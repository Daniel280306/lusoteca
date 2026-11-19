package pt.ul.fc.css.lusoteca.business.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import pt.ul.fc.css.lusoteca.business.entity.Restauro;

public record RestauroResponseDto(
    Long id,
    Long exemplarId,
    String codigoBarras,
    String estadoExemplar,
    Long funcionarioId,
    String funcionario,
    LocalDate dataInicio,
    LocalDate dataFim,
    String descricao,
    BigDecimal custo) {

  public static RestauroResponseDto from(Restauro restauro) {
    return new RestauroResponseDto(
        restauro.getId(),
        restauro.getExemplar().getId(),
        restauro.getExemplar().getCodigoBarras(),
        restauro.getExemplar().getEstado().name(),
        restauro.getFuncionario().getId(),
        restauro.getFuncionario().getNome(),
        restauro.getDataInicio(),
        restauro.getDataFim(),
        restauro.getDescricao(),
        restauro.getCusto());
  }
}
