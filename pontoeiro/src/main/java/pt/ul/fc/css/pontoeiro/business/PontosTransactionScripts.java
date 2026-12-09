package pt.ul.fc.css.pontoeiro.business;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import pt.ul.fc.css.pontoeiro.business.exception.ApplicationException;
import pt.ul.fc.css.pontoeiro.dataaccess.ConnectionManager;
import pt.ul.fc.css.pontoeiro.dataaccess.ConsultaRowDataGateway;
import pt.ul.fc.css.pontoeiro.dataaccess.ConsumoRowDataGateway;
import pt.ul.fc.css.pontoeiro.dataaccess.EscalaoRowDataGateway;
import pt.ul.fc.css.pontoeiro.dataaccess.LoteRowDataGateway;
import pt.ul.fc.css.pontoeiro.dataaccess.MembroRowDataGateway;
import pt.ul.fc.css.pontoeiro.dataaccess.ResgateRowDataGateway;
import pt.ul.fc.css.pontoeiro.dataaccess.exception.PersistenceException;
import pt.ul.fc.css.pontoeiro.dataaccess.exception.RecordNotFoundException;

/** Casos de uso sobre pontos: atribuição, resgate e consulta de saldo. */
public class PontosTransactionScripts {

  /**
   * Caso de uso B: atribui pontos ao membro com este email, criando um lote novo com a data de
   * validade indicada pela aplicação cliente. A data de atribuição é o dia de hoje.
   */
  public void atribuirPontos(
      String email, int pontos, LocalDate dataValidade, String motivo, String referenciaExterna)
      throws ApplicationException {
    if (pontos <= 0)
      throw new ApplicationException("A quantidade de pontos tem de ser maior que zero");
    if (dataValidade == null || dataValidade.isBefore(LocalDate.now()))
      throw new ApplicationException("A data de validade não pode já ter passado");

    try (Connection con = ConnectionManager.getConnection()) {
      MembroRowDataGateway membro = procurarMembro(con, email);
      LoteRowDataGateway lote =
          new LoteRowDataGateway(
              membro.getId(), pontos, LocalDate.now(), dataValidade, motivo, referenciaExterna);
      lote.insert(con);
    } catch (PersistenceException | SQLException e) {
      throw new ApplicationException("Erro ao atribuir pontos ao membro " + email, e);
    }
  }

  /**
   * Caso de uso C: resgata pontos do membro com este email. Os lotes são consumidos por ordem
   * crescente de data de validade, tirando de cada um o que ainda tem disponível, e fica registado
   * quanto foi tirado de cada lote. A data do resgate é o dia de hoje.
   */
  public void resgatarPontos(String email, int pontos, String motivo, String referenciaExterna)
      throws ApplicationException {
    if (pontos <= 0)
      throw new ApplicationException("A quantidade de pontos tem de ser maior que zero");

    LocalDate hoje = LocalDate.now();
    try (Connection con = ConnectionManager.getConnection()) {
      // o resgate e os consumos ficam todos gravados ou nenhum
      con.setAutoCommit(false);
      try {
        MembroRowDataGateway membro = procurarMembro(con, email);

        int saldo = saldoDisponivel(con, membro.getId(), hoje);
        if (pontos > saldo)
          throw new ApplicationException(
              "Saldo insuficiente: o membro tem " + saldo + " pontos disponíveis");

        ResgateRowDataGateway resgate =
            new ResgateRowDataGateway(membro.getId(), pontos, hoje, motivo, referenciaExterna);
        resgate.insert(con);

        // os lotes já vêm ordenados por data de validade
        int emFalta = pontos;
        for (LoteRowDataGateway lote : LoteRowDataGateway.findLotesDoMembro(con, membro.getId())) {
          if (emFalta == 0) break;
          int tirar = Math.min(emFalta, pontosDisponiveis(con, lote, hoje));
          if (tirar > 0) {
            new ConsumoRowDataGateway(resgate.getId(), lote.getId(), tirar).insert(con);
            emFalta -= tirar;
          }
        }
        con.commit();
      } catch (PersistenceException | ApplicationException e) {
        con.rollback();
        throw e;
      }
    } catch (PersistenceException | SQLException e) {
      throw new ApplicationException("Erro ao resgatar pontos do membro " + email, e);
    }
  }

  /**
   * Caso de uso D: consulta, na data indicada, o saldo disponível do membro com este email, o seu
   * escalão e os pontos que expiram nos trinta dias seguintes. A data pode ser passada ou futura.
   * Cada consulta fica registada na auditoria, com o autor, o membro e o instante em que foi feita.
   */
  public SaldoMembro consultarSaldo(String email, LocalDate data, String autor)
      throws ApplicationException {
    if (data == null) throw new ApplicationException("A data da consulta tem de estar preenchida");
    if (autor == null || autor.isBlank())
      throw new ApplicationException("O autor da consulta tem de estar preenchido");

    try (Connection con = ConnectionManager.getConnection()) {
      MembroRowDataGateway membro = procurarMembro(con, email);
      SaldoMembro saldo =
          new SaldoMembro(
              saldoDisponivel(con, membro.getId(), data),
              escalao(con, membro.getId(), data),
              pontosAExpirar(con, membro.getId(), data));

      // auditoria: regista quem consultou, que membro e quando
      ConsultaRowDataGateway consulta =
          new ConsultaRowDataGateway(autor, membro.getId(), LocalDateTime.now());
      consulta.insert(con);
      return saldo;
    } catch (PersistenceException | SQLException e) {
      throw new ApplicationException("Erro ao consultar o saldo do membro " + email, e);
    }
  }

  /** Devolve o membro com este email ou, se não existir, rejeita a operação. */
  private MembroRowDataGateway procurarMembro(Connection con, String email)
      throws ApplicationException, PersistenceException {
    try {
      return MembroRowDataGateway.findWithEmail(con, email);
    } catch (RecordNotFoundException e) {
      throw new ApplicationException("Não existe nenhum membro com o email " + email);
    }
  }

  /**
   * Pontos que ainda sobravam deste lote na data indicada. O lote só conta se nessa data já tinha
   * sido atribuído e ainda era válido (a validade é inclusiva). Aos pontos do lote tira-se o que
   * foi consumido por resgates feitos até essa data.
   */
  private int pontosDisponiveis(Connection con, LoteRowDataGateway lote, LocalDate data)
      throws PersistenceException {
    if (lote.getDataAtribuicao().isAfter(data) || lote.getDataValidade().isBefore(data)) return 0;

    int disponiveis = lote.getPontos();
    for (ConsumoRowDataGateway consumo :
        ConsumoRowDataGateway.findConsumosDoLote(con, lote.getId())) {
      ResgateRowDataGateway resgate = ResgateRowDataGateway.find(con, consumo.getResgateId());
      if (!resgate.getDataResgate().isAfter(data)) disponiveis -= consumo.getPontos();
    }
    return disponiveis;
  }

  /** Saldo disponível do membro na data indicada: a soma dos pontos disponíveis de cada lote. */
  private int saldoDisponivel(Connection con, int membroId, LocalDate data)
      throws PersistenceException {
    int saldo = 0;
    for (LoteRowDataGateway lote : LoteRowDataGateway.findLotesDoMembro(con, membroId))
      saldo += pontosDisponiveis(con, lote, data);
    return saldo;
  }

  /**
   * Pontos do membro que expiram nos trinta dias seguintes à data indicada: a soma do que ainda
   * está disponível nos lotes cuja validade fica entre essa data e trinta dias depois. Um lote que
   * expira no próprio dia também conta, porque esses pontos perdem-se a seguir.
   */
  private int pontosAExpirar(Connection con, int membroId, LocalDate data)
      throws PersistenceException {
    LocalDate limite = data.plusDays(30);
    int aExpirar = 0;
    for (LoteRowDataGateway lote : LoteRowDataGateway.findLotesDoMembro(con, membroId)) {
      if (!lote.getDataValidade().isAfter(limite)) aExpirar += pontosDisponiveis(con, lote, data);
    }
    return aExpirar;
  }

  /**
   * Escalão do membro na data indicada. Somam-se os pontos atribuídos desde doze meses antes dessa
   * data até à própria data (os dois extremos contam), com os pontos originais de cada lote, mesmo
   * que já tenham sido gastos ou tenham expirado. O escalão é o de maior número mínimo de pontos
   * que essa soma atinge.
   */
  private String escalao(Connection con, int membroId, LocalDate data) throws PersistenceException {
    LocalDate inicio = data.minusMonths(12);
    int pontosAtribuidos = 0;
    for (LoteRowDataGateway lote : LoteRowDataGateway.findLotesDoMembro(con, membroId)) {
      LocalDate atribuicao = lote.getDataAtribuicao();
      if (!atribuicao.isBefore(inicio) && !atribuicao.isAfter(data))
        pontosAtribuidos += lote.getPontos();
    }

    // os escalões vêm por ordem crescente de pontos mínimos: fica o último que é atingido
    String escalao = null;
    for (EscalaoRowDataGateway e : EscalaoRowDataGateway.findEscaloes(con)) {
      if (pontosAtribuidos >= e.getPontosMinimos()) escalao = e.getNome();
    }
    return escalao;
  }
}
