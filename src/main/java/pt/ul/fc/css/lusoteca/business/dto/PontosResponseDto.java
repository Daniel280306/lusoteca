package pt.ul.fc.css.lusoteca.business.dto;

/**
 * O saldo e o escalão de um sócio, pedidos ao Pontoeiro (decisão 18). Se o Pontoeiro não responder,
 * {@code disponivel} é falso e o saldo e o escalão vêm vazios, para o ecrã mostrar "saldo
 * indisponível" em vez de dar erro.
 */
public record PontosResponseDto(boolean disponivel, Integer saldo, String escalao) {

  public static PontosResponseDto de(int saldo, String escalao) {
    return new PontosResponseDto(true, saldo, escalao);
  }

  public static PontosResponseDto indisponivel() {
    return new PontosResponseDto(false, null, null);
  }
}
