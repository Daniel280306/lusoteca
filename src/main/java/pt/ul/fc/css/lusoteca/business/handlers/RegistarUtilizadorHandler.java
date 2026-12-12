package pt.ul.fc.css.lusoteca.business.handlers;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;
import pt.ul.fc.css.lusoteca.business.entity.Clube;
import pt.ul.fc.css.lusoteca.business.entity.Funcionario;
import pt.ul.fc.css.lusoteca.business.entity.PedidoPontoeiro;
import pt.ul.fc.css.lusoteca.business.entity.Socio;
import pt.ul.fc.css.lusoteca.business.entity.Subscricao;
import pt.ul.fc.css.lusoteca.business.exception.BusinessRuleException;
import pt.ul.fc.css.lusoteca.business.exception.NotFoundException;
import pt.ul.fc.css.lusoteca.business.services.PedidoPontoeiroCriado;
import pt.ul.fc.css.lusoteca.dataaccess.ClubeRepository;
import pt.ul.fc.css.lusoteca.dataaccess.PedidoPontoeiroRepository;
import pt.ul.fc.css.lusoteca.dataaccess.SubscricaoRepository;
import pt.ul.fc.css.lusoteca.dataaccess.UtilizadorRepository;

/**
 * Caso de uso I: registar um utilizador. Um sócio fica com uma subscrição e um funcionário fica
 * afeto a um clube. O email não pode estar já registado.
 *
 * <p>Fase 3: um sócio novo também tem de existir no Pontoeiro, para poder receber pontos. O registo
 * grava, na mesma transação, um pedido pendente para o registar lá, que segue pelo mesmo caminho
 * dos pontos (decisão 16). Como os pedidos são enviados por ordem, o membro é sempre registado
 * antes de receber os primeiros pontos.
 */
@Component
public class RegistarUtilizadorHandler {

  private final UtilizadorRepository utilizadorRepository;
  private final SubscricaoRepository subscricaoRepository;
  private final ClubeRepository clubeRepository;
  private final PedidoPontoeiroRepository pedidoPontoeiroRepository;
  private final ApplicationEventPublisher eventos;

  public RegistarUtilizadorHandler(
      UtilizadorRepository utilizadorRepository,
      SubscricaoRepository subscricaoRepository,
      ClubeRepository clubeRepository,
      PedidoPontoeiroRepository pedidoPontoeiroRepository,
      ApplicationEventPublisher eventos) {
    this.utilizadorRepository = utilizadorRepository;
    this.subscricaoRepository = subscricaoRepository;
    this.clubeRepository = clubeRepository;
    this.pedidoPontoeiroRepository = pedidoPontoeiroRepository;
    this.eventos = eventos;
  }

  public Socio registarSocio(String nome, String email, Long subscricaoId) {
    verificarEmailLivre(email);
    Subscricao subscricao =
        subscricaoRepository
            .findById(subscricaoId)
            .orElseThrow(
                () -> new NotFoundException("Não existe subscrição com id " + subscricaoId));
    Socio socio = utilizadorRepository.save(new Socio(nome, email, subscricao));
    pedidoPontoeiroRepository.save(PedidoPontoeiro.registarMembro(email, nome));
    eventos.publishEvent(new PedidoPontoeiroCriado());
    return socio;
  }

  public Funcionario registarFuncionario(String nome, String email, Long clubeId) {
    verificarEmailLivre(email);
    Clube clube =
        clubeRepository
            .findById(clubeId)
            .orElseThrow(() -> new NotFoundException("Não existe clube com id " + clubeId));
    return utilizadorRepository.save(new Funcionario(nome, email, clube));
  }

  private void verificarEmailLivre(String email) {
    if (utilizadorRepository.existsByEmail(email)) {
      throw new BusinessRuleException("Já existe um utilizador com o email " + email);
    }
  }
}
