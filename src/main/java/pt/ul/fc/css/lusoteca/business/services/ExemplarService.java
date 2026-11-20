package pt.ul.fc.css.lusoteca.business.services;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pt.ul.fc.css.lusoteca.business.dto.AlterarEstadoRequestDto;
import pt.ul.fc.css.lusoteca.business.dto.ExemplarResponseDto;
import pt.ul.fc.css.lusoteca.business.handlers.AlterarEstadoExemplarHandler;

/** Fachada dos casos de uso sobre um exemplar: transação, delegação no handler e conversão. */
@Service
public class ExemplarService {

  private final AlterarEstadoExemplarHandler alterarEstadoExemplarHandler;

  public ExemplarService(AlterarEstadoExemplarHandler alterarEstadoExemplarHandler) {
    this.alterarEstadoExemplarHandler = alterarEstadoExemplarHandler;
  }

  /** O exemplar e o restauro que termina mudam juntos: uma só transação. */
  @Transactional
  public ExemplarResponseDto alterarEstado(Long exemplarId, AlterarEstadoRequestDto pedido) {
    return ExemplarResponseDto.from(
        alterarEstadoExemplarHandler.alterarEstado(exemplarId, pedido.estado()));
  }
}
