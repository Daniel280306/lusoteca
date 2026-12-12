package pt.ul.fc.css.lusoteca.business.services;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClientException;
import pt.ul.fc.css.lusoteca.business.entity.PedidoPontoeiro;
import pt.ul.fc.css.lusoteca.business.entity.TipoPedidoPontoeiro;
import pt.ul.fc.css.lusoteca.dataaccess.PedidoPontoeiroRepository;
import pt.ul.fc.css.lusoteca.integration.PontoeiroClient;

/**
 * Envia ao Pontoeiro os pedidos pendentes (padrão outbox, decisão 15). Corre logo a seguir aos
 * casos de uso que criam pedidos (quando a sua transação termina) e, de poucos em poucos segundos,
 * numa tarefa periódica, que repete os que falharam enquanto o Pontoeiro esteve desligado.
 *
 * <p>Não abre uma transação à volta do envio todo: cada pedido confirmado é gravado logo como
 * enviado, para uma falha a meio não deitar fora os que já passaram. Se o mesmo pedido for enviado
 * duas vezes (o envio imediato e a tarefa periódica ao mesmo tempo), a idempotência do Pontoeiro
 * garante que conta uma só vez (decisão 14).
 */
@Service
public class EnvioPontoeiroService {

  private static final Logger log = LoggerFactory.getLogger(EnvioPontoeiroService.class);

  private final PedidoPontoeiroRepository pedidoRepository;
  private final PontoeiroClient pontoeiro;

  public EnvioPontoeiroService(
      PedidoPontoeiroRepository pedidoRepository, PontoeiroClient pontoeiro) {
    this.pedidoRepository = pedidoRepository;
    this.pontoeiro = pontoeiro;
  }

  /**
   * Logo a seguir a um caso de uso que criou um pedido, quando a sua transação já foi gravada
   * (AFTER_COMMIT): assim só se envia o que está de certeza na base de dados. Corre fora dessa
   * transação, que já terminou (NOT_SUPPORTED), e cada pedido enviado é gravado à parte.
   */
  @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
  @Transactional(propagation = Propagation.NOT_SUPPORTED)
  public void aposCasoDeUso(PedidoPontoeiroCriado evento) {
    enviarPendentes();
  }

  /**
   * A tarefa periódica: volta a tentar os pendentes. O intervalo está no application.properties.
   */
  @Scheduled(fixedDelayString = "${pontoeiro.reenvio-ms}")
  public void reenviarPendentes() {
    enviarPendentes();
  }

  /**
   * Envia os pedidos pendentes pela ordem em que foram criados. Se o Pontoeiro não responder, pára
   * e deixa o resto para a próxima tentativa. Se recusar um pedido (erro 4xx), esse pedido fica
   * pendente, mas os seguintes continuam a ser enviados.
   */
  public synchronized void enviarPendentes() {
    for (PedidoPontoeiro pedido : pedidoRepository.findByEnviadoFalseOrderByIdAsc()) {
      try {
        enviar(pedido);
        pedido.marcarEnviado();
        pedidoRepository.save(pedido);
      } catch (HttpClientErrorException e) {
        log.warn("O Pontoeiro recusou o pedido {}: {}", pedido.getId(), e.getStatusCode());
      } catch (RestClientException e) {
        log.info("Pontoeiro indisponível; os pedidos pendentes seguem mais tarde.");
        return;
      }
    }
  }

  private void enviar(PedidoPontoeiro pedido) {
    if (pedido.getTipo() == TipoPedidoPontoeiro.REGISTAR_MEMBRO) {
      pontoeiro.registarMembro(pedido.getEmail(), pedido.getNome());
    } else {
      pontoeiro.atribuirPontos(
          pedido.getEmail(),
          pedido.getPontos(),
          pedido.getDataValidade(),
          pedido.getMotivo(),
          pedido.getReferencia());
    }
  }
}
