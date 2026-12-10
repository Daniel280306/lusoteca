package pt.ul.fc.css.pontoeiro.presentation.dto;

import jakarta.validation.constraints.NotBlank;

/** Os dados para registar um membro: o email, que o identifica, e o nome. */
public record RegistarMembroRequest(@NotBlank String email, @NotBlank String nome) {}
