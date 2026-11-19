package pt.ul.fc.css.lusoteca.business.handlers;

import java.math.BigDecimal;
import java.time.LocalDate;
import org.springframework.stereotype.Component;
import pt.ul.fc.css.lusoteca.business.entity.Exemplar;
import pt.ul.fc.css.lusoteca.business.entity.Funcionario;
import pt.ul.fc.css.lusoteca.business.entity.Restauro;
import pt.ul.fc.css.lusoteca.business.entity.Utilizador;
import pt.ul.fc.css.lusoteca.business.exception.BusinessRuleException;
import pt.ul.fc.css.lusoteca.business.exception.NotFoundException;
import pt.ul.fc.css.lusoteca.dataaccess.ExemplarRepository;
import pt.ul.fc.css.lusoteca.dataaccess.RestauroRepository;
import pt.ul.fc.css.lusoteca.dataaccess.UtilizadorRepository;

/**
 * Caso de uso H: um funcionário regista um restauro sobre um exemplar. O exemplar passa a {@code
 * EM_RESTAURO} e o restauro começa hoje, ainda sem data de fim.
 */
@Component
public class RegistarRestauroHandler {

  private final UtilizadorRepository utilizadorRepository;
  private final ExemplarRepository exemplarRepository;
  private final RestauroRepository restauroRepository;

  public RegistarRestauroHandler(
      UtilizadorRepository utilizadorRepository,
      ExemplarRepository exemplarRepository,
      RestauroRepository restauroRepository) {
    this.utilizadorRepository = utilizadorRepository;
    this.exemplarRepository = exemplarRepository;
    this.restauroRepository = restauroRepository;
  }

  public Restauro registar(Long utilizadorId, Long exemplarId, String descricao, BigDecimal custo) {
    Utilizador utilizador =
        utilizadorRepository
            .findById(utilizadorId)
            .orElseThrow(
                () -> new NotFoundException("Não existe utilizador com id " + utilizadorId));
    if (!(utilizador instanceof Funcionario funcionario)) {
      throw new BusinessRuleException("Só os funcionários podem registar restauros");
    }
    Exemplar exemplar =
        exemplarRepository
            .findById(exemplarId)
            .orElseThrow(() -> new NotFoundException("Não existe exemplar com id " + exemplarId));

    exemplar.entrarEmRestauro();
    return restauroRepository.save(
        new Restauro(exemplar, funcionario, LocalDate.now(), descricao, custo));
  }
}
