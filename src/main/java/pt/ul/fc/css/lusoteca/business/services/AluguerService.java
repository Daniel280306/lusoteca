package pt.ul.fc.css.lusoteca.business.services;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pt.ul.fc.css.lusoteca.business.dto.AluguerRequestDto;
import pt.ul.fc.css.lusoteca.business.dto.AluguerResponseDto;
import pt.ul.fc.css.lusoteca.business.handlers.DevolverHandler;
import pt.ul.fc.css.lusoteca.business.handlers.LevantarHandler;

/** Fachada dos casos de uso sobre alugueres: abre a transação, delega no handler e converte. */
@Service
public class AluguerService {

  private final LevantarHandler levantarHandler;
  private final DevolverHandler devolverHandler;

  public AluguerService(LevantarHandler levantarHandler, DevolverHandler devolverHandler) {
    this.levantarHandler = levantarHandler;
    this.devolverHandler = devolverHandler;
  }

  /** Devolver toca no aluguer e no exemplar: uma só transação. */
  @Transactional
  public AluguerResponseDto devolver(Long utilizadorId, Long aluguerId) {
    return AluguerResponseDto.from(devolverHandler.devolver(utilizadorId, aluguerId));
  }

  /** Levantar toca na reserva, no exemplar, no aluguer e no limite do sócio: uma só transação. */
  @Transactional
  public AluguerResponseDto levantar(Long utilizadorId, AluguerRequestDto pedido) {
    return AluguerResponseDto.from(
        levantarHandler.levantar(utilizadorId, pedido.reservaId(), pedido.codigoBarras()));
  }
}
