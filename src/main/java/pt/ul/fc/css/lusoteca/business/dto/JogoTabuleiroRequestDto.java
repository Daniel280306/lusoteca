package pt.ul.fc.css.lusoteca.business.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/** Os dados para adicionar um jogo de tabuleiro ao catálogo (caso de uso D). */
public record JogoTabuleiroRequestDto(
    @NotBlank String nome,
    @NotBlank String editora,
    @NotNull Integer anoPublicacao,
    @NotNull Integer minJogadores,
    @NotNull Integer maxJogadores,
    @NotNull Integer duracaoMedia) {}
