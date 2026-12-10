package pt.ul.fc.css.lusoteca.javafx.model;

/**
 * Um utilizador tal como a API o devolve (UtilizadorResponseDto do backend). O tipo é "SOCIO" ou
 * "FUNCIONARIO"; os campos da subscrição só vêm nos sócios e os do clube só nos funcionários.
 */
public record Utilizador(
    Long id,
    String tipo,
    String nome,
    String email,
    Long subscricaoId,
    String subscricao,
    Long clubeId,
    String clube) {}
