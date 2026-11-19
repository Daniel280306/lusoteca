package pt.ul.fc.css.lusoteca.business.services;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pt.ul.fc.css.lusoteca.business.dto.RegistarRestauroRequestDto;
import pt.ul.fc.css.lusoteca.business.dto.RestauroResponseDto;
import pt.ul.fc.css.lusoteca.business.handlers.RegistarRestauroHandler;

/** Fachada dos casos de uso dos restauros: transação, delegação no handler e conversão. */
@Service
public class RestauroService {

  private final RegistarRestauroHandler registarRestauroHandler;

  public RestauroService(RegistarRestauroHandler registarRestauroHandler) {
    this.registarRestauroHandler = registarRestauroHandler;
  }

  @Transactional
  public RestauroResponseDto registar(
      Long utilizadorId, Long exemplarId, RegistarRestauroRequestDto pedido) {
    return RestauroResponseDto.from(
        registarRestauroHandler.registar(
            utilizadorId, exemplarId, pedido.descricao(), pedido.custo()));
  }
}
