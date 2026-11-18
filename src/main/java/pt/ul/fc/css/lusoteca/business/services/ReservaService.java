package pt.ul.fc.css.lusoteca.business.services;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pt.ul.fc.css.lusoteca.business.dto.ReservaRequestDto;
import pt.ul.fc.css.lusoteca.business.dto.ReservaResponseDto;
import pt.ul.fc.css.lusoteca.business.handlers.ReservarHandler;

/** Fachada dos casos de uso sobre reservas: abre a transação, delega no handler e converte. */
@Service
public class ReservaService {

  private final ReservarHandler reservarHandler;

  public ReservaService(ReservarHandler reservarHandler) {
    this.reservarHandler = reservarHandler;
  }

  @Transactional
  public ReservaResponseDto reservar(Long utilizadorId, ReservaRequestDto pedido) {
    return ReservaResponseDto.from(
        reservarHandler.reservar(utilizadorId, pedido.tituloId(), pedido.clubeId()));
  }
}
