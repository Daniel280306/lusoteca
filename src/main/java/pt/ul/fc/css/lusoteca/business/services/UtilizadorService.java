package pt.ul.fc.css.lusoteca.business.services;

import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pt.ul.fc.css.lusoteca.business.dto.AluguerResponseDto;
import pt.ul.fc.css.lusoteca.business.dto.RegistarFuncionarioRequestDto;
import pt.ul.fc.css.lusoteca.business.dto.RegistarSocioRequestDto;
import pt.ul.fc.css.lusoteca.business.dto.UtilizadorResponseDto;
import pt.ul.fc.css.lusoteca.business.exception.NotFoundException;
import pt.ul.fc.css.lusoteca.business.handlers.HistoricoSocioHandler;
import pt.ul.fc.css.lusoteca.business.handlers.RegistarUtilizadorHandler;
import pt.ul.fc.css.lusoteca.dataaccess.UtilizadorRepository;

/** Fachada dos casos de uso dos utilizadores: transação, delegação no handler e conversão. */
@Service
public class UtilizadorService {

  private final RegistarUtilizadorHandler registarUtilizadorHandler;
  private final HistoricoSocioHandler historicoSocioHandler;
  private final UtilizadorRepository utilizadorRepository;

  public UtilizadorService(
      RegistarUtilizadorHandler registarUtilizadorHandler,
      HistoricoSocioHandler historicoSocioHandler,
      UtilizadorRepository utilizadorRepository) {
    this.registarUtilizadorHandler = registarUtilizadorHandler;
    this.historicoSocioHandler = historicoSocioHandler;
    this.utilizadorRepository = utilizadorRepository;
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

  /** Caso de uso J: todos os utilizadores, sócios e funcionários. */
  @Transactional(readOnly = true)
  public List<UtilizadorResponseDto> listar() {
    return utilizadorRepository.findAll().stream().map(UtilizadorResponseDto::from).toList();
  }

  /** Caso de uso K: os detalhes de um utilizador. */
  @Transactional(readOnly = true)
  public UtilizadorResponseDto obter(Long id) {
    return utilizadorRepository
        .findById(id)
        .map(UtilizadorResponseDto::from)
        .orElseThrow(() -> new NotFoundException("Não existe utilizador com id " + id));
  }

  /** Histórico de um sócio (T19): os alugueres que fez, incluindo os já devolvidos. */
  @Transactional(readOnly = true)
  public List<AluguerResponseDto> historico(Long id) {
    return historicoSocioHandler.historico(id).stream().map(AluguerResponseDto::from).toList();
  }
}
