package pt.ul.fc.css.lusoteca.business.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/** Os dados para adicionar um livro ao catálogo (caso de uso D). */
public record LivroRequestDto(
    @NotBlank String nome,
    @NotBlank String editora,
    @NotNull Integer anoPublicacao,
    @NotBlank String isbn,
    @NotBlank String autor) {}
