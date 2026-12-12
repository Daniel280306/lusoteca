package pt.ul.fc.css.lusoteca.javafx.model;

/**
 * O saldo e o escalão de um sócio (GET /api/utilizadores/{id}/pontos, PontosResponseDto do
 * backend). Se o Pontoeiro não responder, disponivel vem a false e o saldo e o escalão a null.
 */
public record Pontos(boolean disponivel, Integer saldo, String escalao) {}
