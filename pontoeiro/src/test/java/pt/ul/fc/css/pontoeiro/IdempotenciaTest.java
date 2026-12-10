package pt.ul.fc.css.pontoeiro;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import pt.ul.fc.css.pontoeiro.business.MembroTransactionScripts;
import pt.ul.fc.css.pontoeiro.business.PontosTransactionScripts;
import pt.ul.fc.css.pontoeiro.business.exception.ApplicationException;
import pt.ul.fc.css.pontoeiro.dataaccess.ConnectionManager;

/**
 * Testes da idempotência da atribuição de pontos (fase 3, decisão 14 da LusoTeca): a mesma
 * referência externa nunca dá pontos duas vezes ao mesmo membro.
 */
class IdempotenciaTest {

  private final MembroTransactionScripts membros = new MembroTransactionScripts();
  private final PontosTransactionScripts pontos = new PontosTransactionScripts();
  private final LocalDate hoje = LocalDate.now();
  private final LocalDate validade = hoje.plusMonths(12);

  // cada teste começa com uma base de dados H2 acabada de criar a partir do schema.sql
  @BeforeEach
  void recriarBaseDeDados() throws SQLException, ApplicationException {
    try (Connection con = ConnectionManager.getConnection();
        Statement st = con.createStatement()) {
      st.execute("DROP ALL OBJECTS");
      st.execute("RUNSCRIPT FROM 'classpath:schema.sql'");
    }
    membros.registarMembro("ana@exemplo.pt", "Ana");
    membros.registarMembro("bruno@exemplo.pt", "Bruno");
  }

  @Test
  void mesmaReferenciaDuasVezesSoContaUmaVez() throws ApplicationException {
    assertTrue(pontos.atribuirPontos("ana@exemplo.pt", 10, validade, "devolucao", "aluguer-1"));
    assertFalse(pontos.atribuirPontos("ana@exemplo.pt", 10, validade, "devolucao", "aluguer-1"));

    assertEquals(10, saldo("ana@exemplo.pt"));
  }

  @Test
  void referenciasDiferentesContamAsDuas() throws ApplicationException {
    assertTrue(pontos.atribuirPontos("ana@exemplo.pt", 10, validade, "devolucao", "aluguer-1"));
    assertTrue(pontos.atribuirPontos("ana@exemplo.pt", 10, validade, "devolucao", "aluguer-2"));

    assertEquals(20, saldo("ana@exemplo.pt"));
  }

  @Test
  void aMesmaReferenciaEmMembrosDiferentesContaParaCadaUm() throws ApplicationException {
    assertTrue(pontos.atribuirPontos("ana@exemplo.pt", 10, validade, "devolucao", "aluguer-1"));
    assertTrue(pontos.atribuirPontos("bruno@exemplo.pt", 10, validade, "devolucao", "aluguer-1"));

    assertEquals(10, saldo("ana@exemplo.pt"));
    assertEquals(10, saldo("bruno@exemplo.pt"));
  }

  @Test
  void dezPedidosIguaisAoMesmoTempoSoCriamUmLote() throws Exception {
    int pedidos = 10;
    CountDownLatch partida = new CountDownLatch(1);
    ExecutorService threads = Executors.newFixedThreadPool(pedidos);
    try {
      List<Future<Boolean>> respostas = new ArrayList<>();
      for (int i = 0; i < pedidos; i++) {
        Callable<Boolean> tarefa =
            () -> {
              partida.await();
              return pontos.atribuirPontos(
                  "ana@exemplo.pt", 10, validade, "devolucao", "aluguer-1");
            };
        respostas.add(threads.submit(tarefa));
      }
      partida.countDown(); // todos arrancam ao mesmo tempo

      int criados = 0;
      for (Future<Boolean> resposta : respostas) {
        if (resposta.get()) criados++;
      }
      assertEquals(1, criados);
      assertEquals(10, saldo("ana@exemplo.pt"));
    } finally {
      threads.shutdown();
    }
  }

  private int saldo(String email) throws ApplicationException {
    return pontos.consultarSaldo(email, hoje, "teste").saldo();
  }
}
