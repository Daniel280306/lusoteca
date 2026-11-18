package pt.ul.fc.css.lusoteca.business.handlers;

import org.springframework.stereotype.Component;
import pt.ul.fc.css.lusoteca.business.entity.Reserva;
import pt.ul.fc.css.lusoteca.business.exception.BusinessRuleException;
import pt.ul.fc.css.lusoteca.business.exception.NotFoundException;
import pt.ul.fc.css.lusoteca.dataaccess.ReservaRepository;
import pt.ul.fc.css.lusoteca.dataaccess.UtilizadorRepository;

/**
 * Caso de uso M: um sócio cancela uma reserva sua. O exemplar retido volta a ficar disponível para
 * outro sócio.
 */
@Component
public class CancelarReservaHandler {

  private final UtilizadorRepository utilizadorRepository;
  private final ReservaRepository reservaRepository;

  public CancelarReservaHandler(
      UtilizadorRepository utilizadorRepository, ReservaRepository reservaRepository) {
    this.utilizadorRepository = utilizadorRepository;
    this.reservaRepository = reservaRepository;
  }

  public Reserva cancelar(Long utilizadorId, Long reservaId) {
    if (!utilizadorRepository.existsById(utilizadorId)) {
      throw new NotFoundException("Não existe utilizador com id " + utilizadorId);
    }
    Reserva reserva =
        reservaRepository
            .findById(reservaId)
            .orElseThrow(() -> new NotFoundException("Não existe reserva com id " + reservaId));
    if (!reserva.getSocio().getId().equals(utilizadorId)) {
      throw new BusinessRuleException("Só o sócio que fez a reserva a pode cancelar");
    }
    reserva.cancelar();
    return reserva;
  }
}
