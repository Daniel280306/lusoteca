package pt.ul.fc.css.lusoteca.business.services;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pt.ul.fc.css.lusoteca.business.dto.ClubeRequestDto;
import pt.ul.fc.css.lusoteca.business.dto.ClubeResponseDto;
import pt.ul.fc.css.lusoteca.business.dto.ExemplarRequestDto;
import pt.ul.fc.css.lusoteca.business.dto.ExemplarResponseDto;
import pt.ul.fc.css.lusoteca.business.entity.Clube;
import pt.ul.fc.css.lusoteca.business.handlers.AdicionarExemplarHandler;
import pt.ul.fc.css.lusoteca.dataaccess.ClubeRepository;

/**
 * Casos de uso dos clubes. Registar um clube não tem regras de negócio, por isso não precisa de
 * handler; adicionar um exemplar tem, e delega no {@link AdicionarExemplarHandler}.
 */
@Service
public class ClubeService {

  private final ClubeRepository clubeRepository;
  private final AdicionarExemplarHandler adicionarExemplarHandler;

  public ClubeService(
      ClubeRepository clubeRepository, AdicionarExemplarHandler adicionarExemplarHandler) {
    this.clubeRepository = clubeRepository;
    this.adicionarExemplarHandler = adicionarExemplarHandler;
  }

  /** Caso de uso A: registar um novo clube. */
  @Transactional
  public ClubeResponseDto registar(ClubeRequestDto pedido) {
    Clube clube =
        new Clube(
            pedido.nome(),
            pedido.morada(),
            pedido.latitude(),
            pedido.longitude(),
            pedido.horario());
    return ClubeResponseDto.from(clubeRepository.save(clube));
  }

  /** Caso de uso E: adicionar um novo exemplar de um título a um clube. */
  @Transactional
  public ExemplarResponseDto adicionarExemplar(Long clubeId, ExemplarRequestDto pedido) {
    return ExemplarResponseDto.from(
        adicionarExemplarHandler.adicionar(clubeId, pedido.tituloId(), pedido.codigoBarras()));
  }
}
