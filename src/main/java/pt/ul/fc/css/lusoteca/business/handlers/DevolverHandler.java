package pt.ul.fc.css.lusoteca.business.handlers;

import java.time.LocalDate;
import org.springframework.stereotype.Component;
import pt.ul.fc.css.lusoteca.business.entity.Aluguer;
import pt.ul.fc.css.lusoteca.business.exception.BusinessRuleException;
import pt.ul.fc.css.lusoteca.business.exception.NotFoundException;
import pt.ul.fc.css.lusoteca.dataaccess.AluguerRepository;
import pt.ul.fc.css.lusoteca.dataaccess.UtilizadorRepository;

/**
 * Caso de uso O: um sócio devolve um exemplar alugado. Fica registada a data efetiva de devolução,
 * o exemplar volta a ficar disponível e o sócio liberta uma vaga para novos alugueres.
 */
@Component
public class DevolverHandler {

  private final UtilizadorRepository utilizadorRepository;
  private final AluguerRepository aluguerRepository;

  public DevolverHandler(
      UtilizadorRepository utilizadorRepository, AluguerRepository aluguerRepository) {
    this.utilizadorRepository = utilizadorRepository;
    this.aluguerRepository = aluguerRepository;
  }

  public Aluguer devolver(Long utilizadorId, Long aluguerId) {
    if (!utilizadorRepository.existsById(utilizadorId)) {
      throw new NotFoundException("Não existe utilizador com id " + utilizadorId);
    }
    Aluguer aluguer =
        aluguerRepository
            .findById(aluguerId)
            .orElseThrow(() -> new NotFoundException("Não existe aluguer com id " + aluguerId));
    if (!aluguer.getSocio().getId().equals(utilizadorId)) {
      throw new BusinessRuleException("Só o sócio que fez o aluguer pode devolver o exemplar");
    }
    aluguer.devolver(LocalDate.now());
    return aluguer;
  }
}
