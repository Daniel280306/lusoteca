package pt.ul.fc.css.lusoteca.business.handlers;

import java.time.LocalDate;
import org.springframework.stereotype.Component;
import pt.ul.fc.css.lusoteca.business.entity.Aluguer;
import pt.ul.fc.css.lusoteca.business.entity.Exemplar;
import pt.ul.fc.css.lusoteca.business.entity.Reserva;
import pt.ul.fc.css.lusoteca.business.entity.Socio;
import pt.ul.fc.css.lusoteca.business.entity.Utilizador;
import pt.ul.fc.css.lusoteca.business.exception.BusinessRuleException;
import pt.ul.fc.css.lusoteca.business.exception.NotFoundException;
import pt.ul.fc.css.lusoteca.dataaccess.AluguerRepository;
import pt.ul.fc.css.lusoteca.dataaccess.ExemplarRepository;
import pt.ul.fc.css.lusoteca.dataaccess.ReservaRepository;
import pt.ul.fc.css.lusoteca.dataaccess.UtilizadorRepository;

/**
 * Caso de uso N: um sócio levanta um exemplar, com reserva (o exemplar retido pela reserva) ou sem
 * reserva (um exemplar disponível indicado pelo código de barras). O sócio não pode exceder o
 * número de alugueres em simultâneo da sua subscrição.
 */
@Component
public class LevantarHandler {

  private final UtilizadorRepository utilizadorRepository;
  private final ReservaRepository reservaRepository;
  private final ExemplarRepository exemplarRepository;
  private final AluguerRepository aluguerRepository;

  public LevantarHandler(
      UtilizadorRepository utilizadorRepository,
      ReservaRepository reservaRepository,
      ExemplarRepository exemplarRepository,
      AluguerRepository aluguerRepository) {
    this.utilizadorRepository = utilizadorRepository;
    this.reservaRepository = reservaRepository;
    this.exemplarRepository = exemplarRepository;
    this.aluguerRepository = aluguerRepository;
  }

  public Aluguer levantar(Long utilizadorId, Long reservaId, String codigoBarras) {
    // com o sócio trancado, dois levantamentos seus não contam os alugueres ao mesmo tempo
    Utilizador utilizador =
        utilizadorRepository
            .findWithLockById(utilizadorId)
            .orElseThrow(
                () -> new NotFoundException("Não existe utilizador com id " + utilizadorId));
    if (!(utilizador instanceof Socio socio)) {
      throw new BusinessRuleException("Só os sócios podem levantar exemplares");
    }

    // as reservas não contam para o limite, só os alugueres ainda não devolvidos
    long ativos = aluguerRepository.countBySocioAndDataDevolucaoIsNull(socio);
    if (ativos >= socio.getSubscricao().getMaxAlugueres()) {
      throw new BusinessRuleException(
          "O sócio já tem " + ativos + " alugueres ativos, o máximo da sua subscrição");
    }

    Exemplar exemplar;
    if (reservaId != null) {
      Reserva reserva =
          reservaRepository
              .findById(reservaId)
              .orElseThrow(() -> new NotFoundException("Não existe reserva com id " + reservaId));
      if (!reserva.getSocio().getId().equals(socio.getId())) {
        throw new BusinessRuleException("Só o sócio que fez a reserva pode levantar o exemplar");
      }
      reserva.concluir();
      exemplar = reserva.getExemplar();
    } else {
      exemplar =
          exemplarRepository
              .findByCodigoBarras(codigoBarras)
              .orElseThrow(
                  () ->
                      new NotFoundException(
                          "Não existe exemplar com o código de barras " + codigoBarras));
      exemplar.alugar();
    }

    return aluguerRepository.save(Aluguer.levantar(socio, exemplar, LocalDate.now()));
  }
}
