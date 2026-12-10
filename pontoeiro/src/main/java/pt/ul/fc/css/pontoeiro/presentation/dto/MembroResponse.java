package pt.ul.fc.css.pontoeiro.presentation.dto;

/** Um membro, tal como a API o mostra: pelo email, sem o id interno do Pontoeiro. */
public record MembroResponse(String email, String nome) {}
