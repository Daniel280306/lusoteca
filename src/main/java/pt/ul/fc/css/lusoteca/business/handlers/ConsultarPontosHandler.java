package pt.ul.fc.css.lusoteca.business.handlers;

import java.time.LocalDate;
import java.util.Optional;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClientException;
import pt.ul.fc.css.lusoteca.business.entity.Socio;
import pt.ul.fc.css.lusoteca.business.entity.Utilizador;
import pt.ul.fc.css.lusoteca.business.exception.BusinessRuleException;
import pt.ul.fc.css.lusoteca.business.exception.NotFoundException;
import pt.ul.fc.css.lusoteca.dataaccess.UtilizadorRepository;
import pt.ul.fc.css.lusoteca.integration.PontoeiroClient;
import pt.ul.fc.css.lusoteca.integration.PontoeiroClient.Saldo;

/**
 * O saldo e o escalão de um sócio (casos de uso T e L). A LusoTeca não os guarda: pede-os ao
 * Pontoeiro pelo email do sócio, com a data de hoje, e o autor da consulta é quem a faz (decisão
 * 18). Se o Pontoeiro não responder, devolve vazio em vez de falhar.
 */
@Component
public class ConsultarPontosHandler {

  private final UtilizadorRepository utilizadorRepository;
  private final PontoeiroClient pontoeiro;

  public ConsultarPontosHandler(
      UtilizadorRepository utilizadorRepository, PontoeiroClient pontoeiro) {
    this.utilizadorRepository = utilizadorRepository;
    this.pontoeiro = pontoeiro;
  }

  public Optional<Saldo> pontos(Long socioId, Long autorId) {
    Utilizador utilizador = procurar(socioId);
    if (!(utilizador instanceof Socio socio)) {
      throw new BusinessRuleException("Só os sócios têm pontos");
    }
    Utilizador autor = procurar(autorId);
    try {
      return Optional.of(pontoeiro.saldo(socio.getEmail(), LocalDate.now(), autor.getEmail()));
    } catch (RestClientException e) {
      return Optional.empty();
    }
  }

  private Utilizador procurar(Long id) {
    return utilizadorRepository
        .findById(id)
        .orElseThrow(() -> new NotFoundException("Não existe utilizador com id " + id));
  }
}
