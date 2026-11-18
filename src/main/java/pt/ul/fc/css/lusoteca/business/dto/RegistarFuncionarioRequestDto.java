package pt.ul.fc.css.lusoteca.business.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record RegistarFuncionarioRequestDto(
    @NotBlank String nome, @NotBlank @Email String email, @NotNull Long clubeId) {}
