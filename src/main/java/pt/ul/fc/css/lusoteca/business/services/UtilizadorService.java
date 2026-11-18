package pt.ul.fc.css.lusoteca.business.services;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pt.ul.fc.css.lusoteca.business.dto.RegistarFuncionarioRequestDto;
import pt.ul.fc.css.lusoteca.business.dto.RegistarSocioRequestDto;
import pt.ul.fc.css.lusoteca.business.dto.UtilizadorResponseDto;
import pt.ul.fc.css.lusoteca.business.handlers.RegistarUtilizadorHandler;

/** Fachada dos casos de uso dos utilizadores: transação, delegação no handler e conversão. */
@Service
public class UtilizadorService {

  private final RegistarUtilizadorHandler registarUtilizadorHandler;

  public UtilizadorService(RegistarUtilizadorHandler registarUtilizadorHandler) {
    this.registarUtilizadorHandler = registarUtilizadorHandler;
  }

  @Transactional
  public UtilizadorResponseDto registarSocio(RegistarSocioRequestDto pedido) {
    return UtilizadorResponseDto.from(
        registarUtilizadorHandler.registarSocio(
            pedido.nome(), pedido.email(), pedido.subscricaoId()));
  }

  @Transactional
  public UtilizadorResponseDto registarFuncionario(RegistarFuncionarioRequestDto pedido) {
    return UtilizadorResponseDto.from(
        registarUtilizadorHandler.registarFuncionario(
            pedido.nome(), pedido.email(), pedido.clubeId()));
  }
}
