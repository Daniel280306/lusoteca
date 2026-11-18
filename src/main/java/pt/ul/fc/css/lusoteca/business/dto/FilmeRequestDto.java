package pt.ul.fc.css.lusoteca.business.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/** Os dados para adicionar um filme ao catálogo (caso de uso D). */
public record FilmeRequestDto(
    @NotBlank String nome,
    @NotBlank String editora,
    @NotNull Integer anoPublicacao,
    @NotNull Integer duracao,
    @NotNull Integer classificacaoEtaria) {}
