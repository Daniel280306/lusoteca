package pt.ul.fc.css.lusoteca.business.services;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pt.ul.fc.css.lusoteca.business.dto.UtilizadorResponseDto;
import pt.ul.fc.css.lusoteca.business.entity.Funcionario;
import pt.ul.fc.css.lusoteca.business.entity.Socio;
import pt.ul.fc.css.lusoteca.business.exception.NotFoundException;
import pt.ul.fc.css.lusoteca.dataaccess.UtilizadorRepository;

/**
 * Login mock (decisão 19): qualquer palavra-passe é aceite, só se confirma que o email é de um
 * utilizador do tipo certo. Quem chama guarda o id devolvido (o JavaFX envia-o no {@code X-User}).
 */
@Service
public class SessaoService {

  private final UtilizadorRepository utilizadorRepository;

  public SessaoService(UtilizadorRepository utilizadorRepository) {
    this.utilizadorRepository = utilizadorRepository;
  }

  /** Caso de uso A (JavaFX): o email tem de ser de um funcionário. */
  @Transactional(readOnly = true)
  public UtilizadorResponseDto entrarFuncionario(String email) {
    return utilizadorRepository
        .findByEmail(email)
        .filter(utilizador -> utilizador instanceof Funcionario)
        .map(UtilizadorResponseDto::from)
        .orElseThrow(
            () -> new NotFoundException("Não existe nenhum funcionário com o email " + email));
  }

  /** Caso de uso M (web): o email tem de ser de um sócio. A web guarda o id na sessão HTTP. */
  @Transactional(readOnly = true)
  public UtilizadorResponseDto entrarSocio(String email) {
    return utilizadorRepository
        .findByEmail(email)
        .filter(utilizador -> utilizador instanceof Socio)
        .map(UtilizadorResponseDto::from)
        .orElseThrow(() -> new NotFoundException("Não existe nenhum sócio com o email " + email));
  }
}
