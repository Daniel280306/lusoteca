package pt.ul.fc.css.pontoeiro;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import pt.ul.fc.css.pontoeiro.business.MembroTransactionScripts;
import pt.ul.fc.css.pontoeiro.business.PontosTransactionScripts;
import pt.ul.fc.css.pontoeiro.business.SaldoMembro;
import pt.ul.fc.css.pontoeiro.business.exception.ApplicationException;
import pt.ul.fc.css.pontoeiro.dataaccess.ConnectionManager;
import pt.ul.fc.css.pontoeiro.dataaccess.LoteRowDataGateway;
import pt.ul.fc.css.pontoeiro.dataaccess.MembroRowDataGateway;
import pt.ul.fc.css.pontoeiro.dataaccess.exception.PersistenceException;

/** Testes do caso de uso D (consultar saldo e escalão). */
class ConsultaSaldoTest {

  private final MembroTransactionScripts membros = new MembroTransactionScripts();
  private final PontosTransactionScripts pontos = new PontosTransactionScripts();

  // cada teste começa com uma base de dados H2 acabada de criar a partir do schema.sql
  @BeforeEach
  void recriarBaseDeDados() throws SQLException {
    try (Connection con = ConnectionManager.getConnection();
        Statement st = con.createStatement()) {
      st.execute("DROP ALL OBJECTS");
      st.execute("RUNSCRIPT FROM 'classpath:schema.sql'");
    }
  }

  @Test
  void t1_membroNovoTemSaldoZeroEBronze() throws ApplicationException {
    membros.registarMembro("ana@exemplo.pt", "Ana");

    SaldoMembro consulta = pontos.consultarSaldo("ana@exemplo.pt", LocalDate.now(), "teste");

    assertEquals(0, consulta.saldo());
    assertEquals("BRONZE", consulta.escalao());
  }

  @Test
  void t18_cadaEscalaoEAtingidoPeloTotalCorrespondente() throws ApplicationException {
    LocalDate hoje = LocalDate.now();
    LocalDate validade = hoje.plusDays(30);
    membros.registarMembro("ana@exemplo.pt", "Ana");

    pontos.atribuirPontos("ana@exemplo.pt", 100, validade, "compra", "ref-1");
    assertEquals("BRONZE", pontos.consultarSaldo("ana@exemplo.pt", hoje, "teste").escalao());

    pontos.atribuirPontos("ana@exemplo.pt", 900, validade, "compra", "ref-2"); // total 1000
    assertEquals("PRATA", pontos.consultarSaldo("ana@exemplo.pt", hoje, "teste").escalao());

    pontos.atribuirPontos("ana@exemplo.pt", 2000, validade, "compra", "ref-3"); // total 3000
    assertEquals("OURO", pontos.consultarSaldo("ana@exemplo.pt", hoje, "teste").escalao());
  }

  @Test
  void t19_limitesDosEscaloesDosDoisLados() throws ApplicationException {
    LocalDate hoje = LocalDate.now();
    LocalDate validade = hoje.plusDays(30);
    membros.registarMembro("ana@exemplo.pt", "Ana");

    pontos.atribuirPontos("ana@exemplo.pt", 499, validade, "compra", "ref-1"); // total 499
    assertEquals("BRONZE", pontos.consultarSaldo("ana@exemplo.pt", hoje, "teste").escalao());

    pontos.atribuirPontos("ana@exemplo.pt", 1, validade, "compra", "ref-2"); // total 500
    assertEquals("PRATA", pontos.consultarSaldo("ana@exemplo.pt", hoje, "teste").escalao());

    pontos.atribuirPontos("ana@exemplo.pt", 1499, validade, "compra", "ref-3"); // total 1999
    assertEquals("PRATA", pontos.consultarSaldo("ana@exemplo.pt", hoje, "teste").escalao());

    pontos.atribuirPontos("ana@exemplo.pt", 1, validade, "compra", "ref-4"); // total 2000
    assertEquals("OURO", pontos.consultarSaldo("ana@exemplo.pt", hoje, "teste").escalao());
  }

  @Test
  void t20_pontosComMaisDe12MesesNaoContam()
      throws ApplicationException, SQLException, PersistenceException {
    LocalDate hoje = LocalDate.now();
    membros.registarMembro("ana@exemplo.pt", "Ana");

    // lote atribuído há 12 meses e 1 dia, mas ainda válido; é criado com o gateway porque o caso B
    // usa sempre a data de hoje como data de atribuição
    try (Connection con = ConnectionManager.getConnection()) {
      int membroId = MembroRowDataGateway.findWithEmail(con, "ana@exemplo.pt").getId();
      new LoteRowDataGateway(
              membroId,
              600,
              hoje.minusMonths(12).minusDays(1),
              hoje.plusDays(30),
              "compra",
              "ref-1")
          .insert(con);
    }

    SaldoMembro consulta = pontos.consultarSaldo("ana@exemplo.pt", hoje, "teste");

    // os 600 pontos ainda contam para o saldo, mas não para o escalão (senão seria PRATA)
    assertEquals(600, consulta.saldo());
    assertEquals("BRONZE", consulta.escalao());
  }

  @Test
  void t9_consultaAUmaDataPassadaDaOSaldoDessaData()
      throws ApplicationException, SQLException, PersistenceException {
    LocalDate hoje = LocalDate.now();
    membros.registarMembro("ana@exemplo.pt", "Ana");

    // lote atribuído há 10 dias; é criado com o gateway porque o caso B usa sempre a data de hoje
    try (Connection con = ConnectionManager.getConnection()) {
      int membroId = MembroRowDataGateway.findWithEmail(con, "ana@exemplo.pt").getId();
      new LoteRowDataGateway(
              membroId, 300, hoje.minusDays(10), hoje.plusDays(30), "compra", "ref-1")
          .insert(con);
    }

    pontos.resgatarPontos("ana@exemplo.pt", 100, "desconto", "ref-2");

    // há 5 dias o resgate de hoje ainda não tinha acontecido
    assertEquals(300, pontos.consultarSaldo("ana@exemplo.pt", hoje.minusDays(5), "teste").saldo());
    assertEquals(200, pontos.consultarSaldo("ana@exemplo.pt", hoje, "teste").saldo());
  }

  @Test
  void t21_pontosGastosContinuamAContarParaOEscalao() throws ApplicationException {
    LocalDate hoje = LocalDate.now();
    membros.registarMembro("ana@exemplo.pt", "Ana");

    pontos.atribuirPontos("ana@exemplo.pt", 600, hoje.plusDays(30), "compra", "ref-1");
    pontos.resgatarPontos("ana@exemplo.pt", 200, "desconto", "ref-2");

    SaldoMembro consulta = pontos.consultarSaldo("ana@exemplo.pt", hoje, "teste");

    // o saldo desce para 400, mas o escalão conta os 600 atribuídos (com 400 seria BRONZE)
    assertEquals(400, consulta.saldo());
    assertEquals("PRATA", consulta.escalao());
  }

  @Test
  void t22_pontosExpiradosContinuamAContarParaOEscalao()
      throws ApplicationException, SQLException, PersistenceException {
    LocalDate hoje = LocalDate.now();
    membros.registarMembro("ana@exemplo.pt", "Ana");

    // lote atribuído há 60 dias que expirou ontem; é criado com o gateway porque o caso B não
    // aceita validades passadas
    try (Connection con = ConnectionManager.getConnection()) {
      int membroId = MembroRowDataGateway.findWithEmail(con, "ana@exemplo.pt").getId();
      new LoteRowDataGateway(
              membroId, 600, hoje.minusDays(60), hoje.minusDays(1), "compra", "ref-1")
          .insert(con);
    }

    SaldoMembro consulta = pontos.consultarSaldo("ana@exemplo.pt", hoje, "teste");

    // os 600 pontos já não contam para o saldo, mas ainda contam para o escalão
    assertEquals(0, consulta.saldo());
    assertEquals("PRATA", consulta.escalao());
  }

  @Test
  void t23_pontosAExpirarSaoOsQueExpiramNos30DiasSeguintes() throws ApplicationException {
    LocalDate hoje = LocalDate.now();
    membros.registarMembro("ana@exemplo.pt", "Ana");
    pontos.atribuirPontos("ana@exemplo.pt", 100, hoje.plusDays(10), "compra", "ref-1");
    pontos.atribuirPontos("ana@exemplo.pt", 200, hoje.plusDays(60), "compra", "ref-2");

    SaldoMembro consulta = pontos.consultarSaldo("ana@exemplo.pt", hoje, "teste");

    // só o lote que expira daqui a 10 dias conta; o saldo total é 300
    assertEquals(100, consulta.pontosAExpirar());
    assertEquals(300, consulta.saldo());
  }

  @Test
  void t24_pontosJaResgatadosNaoContamComoAExpirar() throws ApplicationException {
    LocalDate hoje = LocalDate.now();
    membros.registarMembro("ana@exemplo.pt", "Ana");
    pontos.atribuirPontos("ana@exemplo.pt", 300, hoje.plusDays(10), "compra", "ref-1");

    pontos.resgatarPontos("ana@exemplo.pt", 100, "desconto", "ref-2");

    // dos 300 do lote, 100 já foram gastos: só os 200 que sobram vão expirar
    assertEquals(200, pontos.consultarSaldo("ana@exemplo.pt", hoje, "teste").pontosAExpirar());
  }
}
