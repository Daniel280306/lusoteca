package pt.ul.fc.css.lusoteca.business.dto;

import jakarta.validation.constraints.NotBlank;

public record ExampleRequestDto(@NotBlank String descricao) {}
