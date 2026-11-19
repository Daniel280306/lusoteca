package pt.ul.fc.css.lusoteca.business.services;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pt.ul.fc.css.lusoteca.business.dto.AluguerRequestDto;
import pt.ul.fc.css.lusoteca.business.dto.AluguerResponseDto;
import pt.ul.fc.css.lusoteca.business.handlers.LevantarHandler;

/** Fachada dos casos de uso sobre alugueres: abre a transação, delega no handler e converte. */
@Service
public class AluguerService {

  private final LevantarHandler levantarHandler;

  public AluguerService(LevantarHandler levantarHandler) {
    this.levantarHandler = levantarHandler;
  }

  /** Levantar toca na reserva, no exemplar, no aluguer e no limite do sócio: uma só transação. */
  @Transactional
  public AluguerResponseDto levantar(Long utilizadorId, AluguerRequestDto pedido) {
    return AluguerResponseDto.from(
        levantarHandler.levantar(utilizadorId, pedido.reservaId(), pedido.codigoBarras()));
  }
}
