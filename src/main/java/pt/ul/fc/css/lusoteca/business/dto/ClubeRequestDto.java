package pt.ul.fc.css.lusoteca.business.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/** Os dados para registar um clube (caso de uso A). */
public record ClubeRequestDto(
    @NotBlank String nome,
    @NotBlank String morada,
    @NotNull Double latitude,
    @NotNull Double longitude,
    @NotBlank String horario) {}
