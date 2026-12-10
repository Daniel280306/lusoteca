package pt.ul.fc.css.pontoeiro.presentation.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

/**
 * Os dados de uma atribuição de pontos. A referência externa é obrigatória, porque é ela que torna
 * a atribuição idempotente.
 */
public record AtribuirPontosRequest(
    @NotNull Integer pontos,
    @NotNull LocalDate dataValidade,
    @NotBlank String motivo,
    @NotBlank String referenciaExterna) {}
