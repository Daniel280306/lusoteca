package pt.ul.fc.css.lusoteca.business.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import java.math.BigDecimal;

public record RegistarRestauroRequestDto(
    @NotBlank String descricao, @NotNull @PositiveOrZero BigDecimal custo) {}
