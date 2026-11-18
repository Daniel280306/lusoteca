package pt.ul.fc.css.lusoteca.business.services;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pt.ul.fc.css.lusoteca.business.dto.ClubeRequestDto;
import pt.ul.fc.css.lusoteca.business.dto.ClubeResponseDto;
import pt.ul.fc.css.lusoteca.business.entity.Clube;
import pt.ul.fc.css.lusoteca.dataaccess.ClubeRepository;

/**
 * Casos de uso dos clubes. Registar um clube não tem regras de negócio, por isso não precisa de
 * handler.
 */
@Service
public class ClubeService {

  private final ClubeRepository clubeRepository;

  public ClubeService(ClubeRepository clubeRepository) {
    this.clubeRepository = clubeRepository;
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
}
