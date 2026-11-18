package pt.ul.fc.css.lusoteca.business.dto;

import pt.ul.fc.css.lusoteca.business.entity.Funcionario;
import pt.ul.fc.css.lusoteca.business.entity.Socio;
import pt.ul.fc.css.lusoteca.business.entity.Utilizador;

/**
 * Um utilizador, sócio ou funcionário. O tipo diz qual é; os campos da subscrição só se preenchem
 * nos sócios e os do clube só nos funcionários.
 */
public record UtilizadorResponseDto(
    Long id,
    String tipo,
    String nome,
    String email,
    Long subscricaoId,
    String subscricao,
    Long clubeId,
    String clube) {

  public static UtilizadorResponseDto from(Utilizador utilizador) {
    if (utilizador instanceof Socio socio) {
      return new UtilizadorResponseDto(
          socio.getId(),
          "SOCIO",
          socio.getNome(),
          socio.getEmail(),
          socio.getSubscricao().getId(),
          socio.getSubscricao().getNome(),
          null,
          null);
    }
    Funcionario funcionario = (Funcionario) utilizador;
    return new UtilizadorResponseDto(
        funcionario.getId(),
        "FUNCIONARIO",
        funcionario.getNome(),
        funcionario.getEmail(),
        null,
        null,
        funcionario.getClube().getId(),
        funcionario.getClube().getNome());
  }
}
