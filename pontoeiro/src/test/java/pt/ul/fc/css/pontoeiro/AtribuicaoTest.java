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

/** Testes do caso de uso B (atribuir pontos). */
class AtribuicaoTest {

  private final MembroTransactionScripts membros = new MembroTransactionScripts();
  private final PontosTransactionScripts pontos = new PontosTransactionScripts();

  // cada teste começa com uma base de dados H2 acabada de criar a partir do schema.sql
  @BeforeEach
  void recriarBaseDeDados() throws SQLException, ApplicationException {
    try (Connection con = ConnectionManager.getConnection();
        Statement st = con.createStatement()) {
      st.execute("DROP ALL OBJECTS");
      st.execute("RUNSCRIPT FROM 'classpath:schema.sql'");
    }
    // o membro existe, para a rejeição só poder vir da quantidade ou da validade
    membros.registarMembro("ana@exemplo.pt", "Ana");
  }

  @Test
  void t3_atribuirPontosAumentaOSaldoNesseMontante() throws ApplicationException {
    LocalDate hoje = LocalDate.now();
    int saldoAntes = pontos.consultarSaldo("ana@exemplo.pt", hoje, "teste").saldo();

    pontos.atribuirPontos("ana@exemplo.pt", 100, hoje.plusDays(30), "compra", "ref-1");

    int saldoDepois = pontos.consultarSaldo("ana@exemplo.pt", hoje, "teste").saldo();
    assertEquals(saldoAntes + 100, saldoDepois);
  }

  @Test
  void t4_atribuirAEmailNaoRegistadoERejeitado() {
    LocalDate validade = LocalDate.now().plusDays(30);

    ApplicationException e =
        assertThrows(
            ApplicationException.class,
            () -> pontos.atribuirPontos("ninguem@exemplo.pt", 100, validade, "compra", "ref-1"));

    // sem a validação, o erro viria do gateway com outra mensagem
    assertEquals("Não existe nenhum membro com o email ninguem@exemplo.pt", e.getMessage());
  }

  @Test
  void t5_quantidadeMenorOuIgualAZeroERejeitada() {
    LocalDate validade = LocalDate.now().plusDays(30);

    ApplicationException zero =
        assertThrows(
            ApplicationException.class,
            () -> pontos.atribuirPontos("ana@exemplo.pt", 0, validade, "compra", "ref-1"));
    ApplicationException negativa =
        assertThrows(
            ApplicationException.class,
            () -> pontos.atribuirPontos("ana@exemplo.pt", -10, validade, "compra", "ref-2"));

    // a mensagem prova que foi o script a rejeitar, e não o CHECK (pontos > 0) da base de dados
    assertEquals("A quantidade de pontos tem de ser maior que zero", zero.getMessage());
    assertEquals("A quantidade de pontos tem de ser maior que zero", negativa.getMessage());
  }

  @Test
  void t6_validadeJaPassadaERejeitada() {
    LocalDate ontem = LocalDate.now().minusDays(1);

    ApplicationException e =
        assertThrows(
            ApplicationException.class,
            () -> pontos.atribuirPontos("ana@exemplo.pt", 100, ontem, "compra", "ref-1"));

    assertEquals("A data de validade não pode já ter passado", e.getMessage());
  }

  @Test
  void t7_loteExpiradoNaoContaParaOSaldo()
      throws ApplicationException, SQLException, PersistenceException {
    LocalDate hoje = LocalDate.now();
    pontos.atribuirPontos("ana@exemplo.pt", 100, hoje.plusDays(30), "compra", "ref-1");
    inserirLoteExpirado("ana@exemplo.pt", 50);

    // só conta o lote de 100, que ainda é válido
    assertEquals(100, pontos.consultarSaldo("ana@exemplo.pt", hoje, "teste").saldo());
  }

  @Test
  void t8_todosOsLotesExpiradosSaldoZeroMasContinuaRegistado()
      throws ApplicationException, SQLException, PersistenceException {
    inserirLoteExpirado("ana@exemplo.pt", 50);
    inserirLoteExpirado("ana@exemplo.pt", 70);

    // a consulta não é rejeitada (o membro continua registado) e o saldo é 0
    assertEquals(0, pontos.consultarSaldo("ana@exemplo.pt", LocalDate.now(), "teste").saldo());
  }

  /**
   * Insere um lote que já expirou ontem. É feito com o gateway porque o caso B não aceita validades
   * passadas; o resultado é sempre verificado pelo caso D.
   */
  private void inserirLoteExpirado(String email, int quantidade)
      throws SQLException, PersistenceException {
    LocalDate hoje = LocalDate.now();
    try (Connection con = ConnectionManager.getConnection()) {
      int membroId = MembroRowDataGateway.findWithEmail(con, email).getId();
      new LoteRowDataGateway(
              membroId,
              quantidade,
              hoje.minusDays(60),
              hoje.minusDays(1),
              "compra antiga",
              "ref-antiga-" + quantidade)
          .insert(con);
    }
  }
}
