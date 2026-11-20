package pt.ul.fc.css.lusoteca.business.handlers;

import java.util.List;
import org.springframework.stereotype.Component;
import pt.ul.fc.css.lusoteca.business.entity.Aluguer;
import pt.ul.fc.css.lusoteca.business.entity.Socio;
import pt.ul.fc.css.lusoteca.business.entity.Utilizador;
import pt.ul.fc.css.lusoteca.business.exception.BusinessRuleException;
import pt.ul.fc.css.lusoteca.business.exception.NotFoundException;
import pt.ul.fc.css.lusoteca.dataaccess.AluguerRepository;
import pt.ul.fc.css.lusoteca.dataaccess.UtilizadorRepository;

/**
 * Histórico de um sócio: todos os alugueres que fez, incluindo os já devolvidos. Só os sócios
 * alugam, por isso pedir o histórico de um funcionário é recusado.
 */
@Component
public class HistoricoSocioHandler {

  private final UtilizadorRepository utilizadorRepository;
  private final AluguerRepository aluguerRepository;

  public HistoricoSocioHandler(
      UtilizadorRepository utilizadorRepository, AluguerRepository aluguerRepository) {
    this.utilizadorRepository = utilizadorRepository;
    this.aluguerRepository = aluguerRepository;
  }

  public List<Aluguer> historico(Long utilizadorId) {
    Utilizador utilizador =
        utilizadorRepository
            .findById(utilizadorId)
            .orElseThrow(
                () -> new NotFoundException("Não existe utilizador com id " + utilizadorId));
    if (!(utilizador instanceof Socio socio)) {
      throw new BusinessRuleException("Só os sócios têm histórico de alugueres");
    }
    return aluguerRepository.findBySocioOrderByDataLevantamentoDescIdDesc(socio);
  }
}
