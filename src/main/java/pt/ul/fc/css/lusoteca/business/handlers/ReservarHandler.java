package pt.ul.fc.css.lusoteca.business.handlers;

import org.springframework.stereotype.Component;
import pt.ul.fc.css.lusoteca.business.entity.Clube;
import pt.ul.fc.css.lusoteca.business.entity.EstadoExemplar;
import pt.ul.fc.css.lusoteca.business.entity.Exemplar;
import pt.ul.fc.css.lusoteca.business.entity.Reserva;
import pt.ul.fc.css.lusoteca.business.entity.Socio;
import pt.ul.fc.css.lusoteca.business.entity.Titulo;
import pt.ul.fc.css.lusoteca.business.entity.Utilizador;
import pt.ul.fc.css.lusoteca.business.exception.BusinessRuleException;
import pt.ul.fc.css.lusoteca.business.exception.NotFoundException;
import pt.ul.fc.css.lusoteca.dataaccess.ClubeRepository;
import pt.ul.fc.css.lusoteca.dataaccess.ExemplarRepository;
import pt.ul.fc.css.lusoteca.dataaccess.ReservaRepository;
import pt.ul.fc.css.lusoteca.dataaccess.TituloRepository;
import pt.ul.fc.css.lusoteca.dataaccess.UtilizadorRepository;

/**
 * Caso de uso L: um sócio reserva um título num clube. O sistema retém um exemplar disponível desse
 * título nesse clube, sem que o sócio o escolha.
 */
@Component
public class ReservarHandler {

  private final UtilizadorRepository utilizadorRepository;
  private final TituloRepository tituloRepository;
  private final ClubeRepository clubeRepository;
  private final ExemplarRepository exemplarRepository;
  private final ReservaRepository reservaRepository;

  public ReservarHandler(
      UtilizadorRepository utilizadorRepository,
      TituloRepository tituloRepository,
      ClubeRepository clubeRepository,
      ExemplarRepository exemplarRepository,
      ReservaRepository reservaRepository) {
    this.utilizadorRepository = utilizadorRepository;
    this.tituloRepository = tituloRepository;
    this.clubeRepository = clubeRepository;
    this.exemplarRepository = exemplarRepository;
    this.reservaRepository = reservaRepository;
  }

  public Reserva reservar(Long utilizadorId, Long tituloId, Long clubeId) {
    Utilizador utilizador =
        utilizadorRepository
            .findById(utilizadorId)
            .orElseThrow(
                () -> new NotFoundException("Não existe utilizador com id " + utilizadorId));
    if (!(utilizador instanceof Socio socio)) {
      throw new BusinessRuleException("Só os sócios podem fazer reservas");
    }
    Titulo titulo =
        tituloRepository
            .findById(tituloId)
            .orElseThrow(() -> new NotFoundException("Não existe título com id " + tituloId));
    Clube clube =
        clubeRepository
            .findById(clubeId)
            .orElseThrow(() -> new NotFoundException("Não existe clube com id " + clubeId));

    Exemplar exemplar =
        exemplarRepository
            .findFirstByTituloAndClubeAndEstadoOrderByIdAsc(
                titulo, clube, EstadoExemplar.DISPONIVEL)
            .orElseThrow(
                () ->
                    new BusinessRuleException(
                        "Não há exemplares disponíveis de '"
                            + titulo.getNome()
                            + "' no clube "
                            + clube.getNome()));

    exemplar.reservar();
    return reservaRepository.save(new Reserva(socio, exemplar));
  }
}
