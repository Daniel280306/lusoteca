package pt.ul.fc.css.lusoteca.business.handlers;

import java.time.LocalDate;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;
import pt.ul.fc.css.lusoteca.business.entity.Aluguer;
import pt.ul.fc.css.lusoteca.business.entity.PedidoPontoeiro;
import pt.ul.fc.css.lusoteca.business.entity.RegraPontos;
import pt.ul.fc.css.lusoteca.business.exception.BusinessRuleException;
import pt.ul.fc.css.lusoteca.business.exception.NotFoundException;
import pt.ul.fc.css.lusoteca.business.services.PedidoPontoeiroCriado;
import pt.ul.fc.css.lusoteca.dataaccess.AluguerRepository;
import pt.ul.fc.css.lusoteca.dataaccess.PedidoPontoeiroRepository;
import pt.ul.fc.css.lusoteca.dataaccess.RegraPontosRepository;
import pt.ul.fc.css.lusoteca.dataaccess.UtilizadorRepository;

/**
 * Caso de uso O: um sócio devolve um exemplar alugado. Fica registada a data efetiva de devolução,
 * o exemplar volta a ficar disponível e o sócio liberta uma vaga para novos alugueres.
 *
 * <p>Caso de uso V (fase 3): se a devolução foi dentro do prazo, grava-se na mesma transação um
 * pedido de pontos para o Pontoeiro. A devolução não chama o Pontoeiro, por isso nunca falha por
 * ele estar desligado (decisão 15).
 */
@Component
public class DevolverHandler {

  private final UtilizadorRepository utilizadorRepository;
  private final AluguerRepository aluguerRepository;
  private final RegraPontosRepository regraPontosRepository;
  private final PedidoPontoeiroRepository pedidoPontoeiroRepository;
  private final ApplicationEventPublisher eventos;

  public DevolverHandler(
      UtilizadorRepository utilizadorRepository,
      AluguerRepository aluguerRepository,
      RegraPontosRepository regraPontosRepository,
      PedidoPontoeiroRepository pedidoPontoeiroRepository,
      ApplicationEventPublisher eventos) {
    this.utilizadorRepository = utilizadorRepository;
    this.aluguerRepository = aluguerRepository;
    this.regraPontosRepository = regraPontosRepository;
    this.pedidoPontoeiroRepository = pedidoPontoeiroRepository;
    this.eventos = eventos;
  }

  public Aluguer devolver(Long utilizadorId, Long aluguerId) {
    if (!utilizadorRepository.existsById(utilizadorId)) {
      throw new NotFoundException("Não existe utilizador com id " + utilizadorId);
    }
    Aluguer aluguer =
        aluguerRepository
            .findById(aluguerId)
            .orElseThrow(() -> new NotFoundException("Não existe aluguer com id " + aluguerId));
    if (!aluguer.getSocio().getId().equals(utilizadorId)) {
      throw new BusinessRuleException("Só o sócio que fez o aluguer pode devolver o exemplar");
    }
    LocalDate hoje = LocalDate.now();
    aluguer.devolver(hoje);
    if (!aluguer.isForaDoPrazo()) {
      pedirPontos(aluguer, hoje);
    }
    return aluguer;
  }

  /**
   * Grava o pedido dos pontos da devolução dentro do prazo, com o id do aluguer como referência
   * externa. Os pontos e a validade vêm da regra do evento (decisão 17); se o evento não tiver
   * regra, não há pontos.
   */
  private void pedirPontos(Aluguer aluguer, LocalDate hoje) {
    regraPontosRepository
        .findByEvento(RegraPontos.DEVOLUCAO_NO_PRAZO)
        .ifPresent(
            regra -> {
              pedidoPontoeiroRepository.save(
                  PedidoPontoeiro.atribuirPontos(
                      aluguer.getSocio().getEmail(), regra, hoje, "aluguer-" + aluguer.getId()));
              eventos.publishEvent(new PedidoPontoeiroCriado());
            });
  }
}
