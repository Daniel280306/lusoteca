package pt.ul.fc.css.pontoeiro;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import pt.ul.fc.css.pontoeiro.business.MembroTransactionScripts;
import pt.ul.fc.css.pontoeiro.business.PontosTransactionScripts;
import pt.ul.fc.css.pontoeiro.business.exception.ApplicationException;
import pt.ul.fc.css.pontoeiro.dataaccess.ConnectionManager;
import pt.ul.fc.css.pontoeiro.dataaccess.LoteRowDataGateway;
import pt.ul.fc.css.pontoeiro.dataaccess.MembroRowDataGateway;
import pt.ul.fc.css.pontoeiro.dataaccess.exception.PersistenceException;

class ResgateTest {

  private final MembroTransactionScripts membros = new MembroTransactionScripts();
  private final PontosTransactionScripts pontos = new PontosTransactionScripts();

  // cada teste comeca com uma base de dados H2 acabada de criar a partir do schema.sql
  @BeforeEach
  void recriarBaseDeDados() throws SQLException {
    try (Connection con = ConnectionManager.getConnection();
        Statement st = con.createStatement()) {
      st.execute("DROP ALL OBJECTS");
      st.execute("RUNSCRIPT FROM 'classpath:schema.sql'");
    }
  }

  @Test
  void t10_resgateMenorQueOSaldoDescontaEMantemORestante() throws ApplicationException {
    LocalDate hoje = LocalDate.now();
    membros.registarMembro("ana@exemplo.pt", "Ana");
    pontos.atribuirPontos("ana@exemplo.pt", 300, hoje.plusDays(60), "compra", "fatura 1");

    pontos.resgatarPontos("ana@exemplo.pt", 100, "desconto", "fatura 2");

    assertEquals(200, pontos.consultarSaldo("ana@exemplo.pt", hoje, "teste").saldo());
  }

  @Test
  void t11_consomePrimeiroOLoteDeValidadeMaisProxima() throws ApplicationException {
    LocalDate hoje = LocalDate.now();
    membros.registarMembro("ana@exemplo.pt", "Ana");
    // o lote com a validade mais próxima é criado depois
    pontos.atribuirPontos("ana@exemplo.pt", 300, hoje.plusDays(100), "compra", "fatura 1");
    pontos.atribuirPontos("ana@exemplo.pt", 300, hoje.plusDays(10), "compra", "fatura 2");

    pontos.resgatarPontos("ana@exemplo.pt", 100, "desconto", "fatura 3");

    assertEquals(500, pontos.consultarSaldo("ana@exemplo.pt", hoje, "teste").saldo());
    // daqui a 11 dias o lote mais curto já expirou e só conta o outro, que tem de estar intacto
    // (ver decisão 13)
    assertEquals(300, pontos.consultarSaldo("ana@exemplo.pt", hoje.plusDays(11), "teste").saldo());
  }

  @Test
  void t12_resgateMaiorQueOPrimeiroLoteConsomeOTodoEParteDoSeguinte() throws ApplicationException {
    LocalDate hoje = LocalDate.now();
    membros.registarMembro("ana@exemplo.pt", "Ana");
    pontos.atribuirPontos("ana@exemplo.pt", 100, hoje.plusDays(10), "compra", "fatura 1");
    pontos.atribuirPontos("ana@exemplo.pt", 200, hoje.plusDays(100), "compra", "fatura 2");

    pontos.resgatarPontos("ana@exemplo.pt", 150, "desconto", "fatura 3");

    assertEquals(150, pontos.consultarSaldo("ana@exemplo.pt", hoje, "teste").saldo());
    // o primeiro lote foi todo gasto, por isso a sua expiração não muda o saldo: ao segundo só
    // foram tirados 50 (ver decisão 13)
    assertEquals(150, pontos.consultarSaldo("ana@exemplo.pt", hoje.plusDays(11), "teste").saldo());
  }

  @Test
  void t13_resgateIgualAoSaldoDeixaOSaldoAZero() throws ApplicationException {
    LocalDate hoje = LocalDate.now();
    membros.registarMembro("ana@exemplo.pt", "Ana");
    pontos.atribuirPontos("ana@exemplo.pt", 300, hoje.plusDays(60), "compra", "fatura 1");

    pontos.resgatarPontos("ana@exemplo.pt", 300, "desconto", "fatura 2");

    assertEquals(0, pontos.consultarSaldo("ana@exemplo.pt", hoje, "teste").saldo());
  }

  @Test
  void t14_resgateMaiorQueOSaldoERejeitadoSemAlterarNada() throws ApplicationException {
    LocalDate hoje = LocalDate.now();
    membros.registarMembro("ana@exemplo.pt", "Ana");
    pontos.atribuirPontos("ana@exemplo.pt", 300, hoje.plusDays(60), "compra", "fatura 1");

    ApplicationException e =
        assertThrows(
            ApplicationException.class,
            () -> pontos.resgatarPontos("ana@exemplo.pt", 400, "desconto", "fatura 2"));
    assertEquals("Saldo insuficiente: o membro tem 300 pontos disponíveis", e.getMessage());

    // nada foi consumido: o saldo continua igual
    assertEquals(300, pontos.consultarSaldo("ana@exemplo.pt", hoje, "teste").saldo());
  }

  @Test
  void t15_nuncaConsomeLotesExpirados()
      throws ApplicationException, SQLException, PersistenceException {
    LocalDate hoje = LocalDate.now();
    membros.registarMembro("ana@exemplo.pt", "Ana");

    // lote que expirou ontem; é criado com o gateway porque o caso B não aceita validades passadas
    try (Connection con = ConnectionManager.getConnection()) {
      int membroId = MembroRowDataGateway.findWithEmail(con, "ana@exemplo.pt").getId();
      new LoteRowDataGateway(
              membroId, 100, hoje.minusDays(60), hoje.minusDays(1), "compra", "ref-0")
          .insert(con);
    }
    pontos.atribuirPontos("ana@exemplo.pt", 100, hoje.plusDays(60), "compra", "fatura 1");

    pontos.resgatarPontos("ana@exemplo.pt", 100, "desconto", "fatura 2");

    // o lote expirado tem a validade mais próxima, mas os 100 pontos tiveram de sair do válido
    assertEquals(0, pontos.consultarSaldo("ana@exemplo.pt", hoje, "teste").saldo());
  }

  @Test
  void t16_resgatarAEmailNaoRegistadoERejeitado() {
    ApplicationException e =
        assertThrows(
            ApplicationException.class,
            () -> pontos.resgatarPontos("ninguem@exemplo.pt", 10, "desconto", "fatura 1"));
    // a mensagem tem de ser a da validação do script
    assertEquals("Não existe nenhum membro com o email ninguem@exemplo.pt", e.getMessage());
  }

  @Test
  void t17_resgatarQuantidadeNulaOuNegativaERejeitado() throws ApplicationException {
    membros.registarMembro("ana@exemplo.pt", "Ana");
    pontos.atribuirPontos(
        "ana@exemplo.pt", 100, LocalDate.now().plusDays(30), "compra", "fatura 1");

    // a mensagem tem de ser a da validação do script, e não a do erro da base de dados (CHECK)
    ApplicationException zero =
        assertThrows(
            ApplicationException.class,
            () -> pontos.resgatarPontos("ana@exemplo.pt", 0, "desconto", "fatura 2"));
    assertEquals("A quantidade de pontos tem de ser maior que zero", zero.getMessage());

    ApplicationException negativo =
        assertThrows(
            ApplicationException.class,
            () -> pontos.resgatarPontos("ana@exemplo.pt", -5, "desconto", "fatura 3"));
    assertEquals("A quantidade de pontos tem de ser maior que zero", negativo.getMessage());
  }
}
