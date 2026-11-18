package pt.ul.fc.css.lusoteca.business.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/** Os dados para adicionar um exemplar de um título a um clube (caso de uso E). */
public record ExemplarRequestDto(@NotNull Long tituloId, @NotBlank String codigoBarras) {}
