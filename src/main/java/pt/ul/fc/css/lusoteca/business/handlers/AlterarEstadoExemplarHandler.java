package pt.ul.fc.css.lusoteca.business.handlers;

import java.time.LocalDate;
import org.springframework.stereotype.Component;
import pt.ul.fc.css.lusoteca.business.entity.EstadoExemplar;
import pt.ul.fc.css.lusoteca.business.entity.Exemplar;
import pt.ul.fc.css.lusoteca.business.exception.NotFoundException;
import pt.ul.fc.css.lusoteca.dataaccess.ExemplarRepository;
import pt.ul.fc.css.lusoteca.dataaccess.RestauroRepository;

/**
 * Caso de uso G: alterar o estado de um exemplar. Quando o exemplar sai do restauro, o restauro em
 * curso fica com a data de fim de hoje.
 */
@Component
public class AlterarEstadoExemplarHandler {

  private final ExemplarRepository exemplarRepository;
  private final RestauroRepository restauroRepository;

  public AlterarEstadoExemplarHandler(
      ExemplarRepository exemplarRepository, RestauroRepository restauroRepository) {
    this.exemplarRepository = exemplarRepository;
    this.restauroRepository = restauroRepository;
  }

  public Exemplar alterarEstado(Long exemplarId, EstadoExemplar novo) {
    Exemplar exemplar =
        exemplarRepository
            .findById(exemplarId)
            .orElseThrow(() -> new NotFoundException("Não existe exemplar com id " + exemplarId));

    boolean estavaEmRestauro = exemplar.getEstado() == EstadoExemplar.EM_RESTAURO;
    exemplar.alterarEstado(novo);
    if (estavaEmRestauro) {
      restauroRepository
          .findByExemplarAndDataFimIsNull(exemplar)
          .ifPresent(restauro -> restauro.terminar(LocalDate.now()));
    }
    return exemplar;
  }
}
