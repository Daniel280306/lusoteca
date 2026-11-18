package pt.ul.fc.css.lusoteca.business.services;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pt.ul.fc.css.lusoteca.business.dto.ReservaRequestDto;
import pt.ul.fc.css.lusoteca.business.dto.ReservaResponseDto;
import pt.ul.fc.css.lusoteca.business.handlers.CancelarReservaHandler;
import pt.ul.fc.css.lusoteca.business.handlers.ReservarHandler;

/** Fachada dos casos de uso sobre reservas: abre a transação, delega no handler e converte. */
@Service
public class ReservaService {

  private final ReservarHandler reservarHandler;
  private final CancelarReservaHandler cancelarReservaHandler;

  public ReservaService(
      ReservarHandler reservarHandler, CancelarReservaHandler cancelarReservaHandler) {
    this.reservarHandler = reservarHandler;
    this.cancelarReservaHandler = cancelarReservaHandler;
  }

  @Transactional
  public ReservaResponseDto reservar(Long utilizadorId, ReservaRequestDto pedido) {
    return ReservaResponseDto.from(
        reservarHandler.reservar(utilizadorId, pedido.tituloId(), pedido.clubeId()));
  }

  @Transactional
  public ReservaResponseDto cancelar(Long utilizadorId, Long reservaId) {
    return ReservaResponseDto.from(cancelarReservaHandler.cancelar(utilizadorId, reservaId));
  }
}
