package pt.ul.fc.css.pontoeiro;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import pt.ul.fc.css.pontoeiro.business.ConsultaTransactionScripts;
import pt.ul.fc.css.pontoeiro.business.MembroTransactionScripts;
import pt.ul.fc.css.pontoeiro.business.PontosTransactionScripts;
import pt.ul.fc.css.pontoeiro.business.RegistoConsulta;
import pt.ul.fc.css.pontoeiro.business.exception.ApplicationException;
import pt.ul.fc.css.pontoeiro.dataaccess.ConnectionManager;

/** Testes do caso de uso E (histórico de auditoria). */
class AuditoriaTest {

  private final MembroTransactionScripts membros = new MembroTransactionScripts();
  private final PontosTransactionScripts pontos = new PontosTransactionScripts();
  private final ConsultaTransactionScripts consultas = new ConsultaTransactionScripts();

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
  void t25_umaConsultaGeraExatamenteUmRegistoDeAuditoria() throws ApplicationException {
    membros.registarMembro("ana@exemplo.pt", "Ana");

    // margem de um segundo para os dois lados, porque a base de dados arredonda o instante
    LocalDateTime antes = LocalDateTime.now().minusSeconds(1);
    pontos.consultarSaldo("ana@exemplo.pt", LocalDate.now(), "joao");
    LocalDateTime depois = LocalDateTime.now().plusSeconds(1);

    List<RegistoConsulta> historico = consultas.historicoDeAuditoria();
    assertEquals(1, historico.size());
    RegistoConsulta registo = historico.get(0);
    assertEquals("joao", registo.autor());
    assertEquals("ana@exemplo.pt", registo.emailMembro());
    assertTrue(registo.instante().isAfter(antes) && registo.instante().isBefore(depois));
  }

  @Test
  void t26_aposVariasConsultasOHistoricoDevolveTodas() throws ApplicationException {
    LocalDate hoje = LocalDate.now();
    membros.registarMembro("ana@exemplo.pt", "Ana");
    membros.registarMembro("bruno@exemplo.pt", "Bruno");

    pontos.consultarSaldo("ana@exemplo.pt", hoje, "joao");
    pontos.consultarSaldo("bruno@exemplo.pt", hoje, "maria");
    pontos.consultarSaldo("ana@exemplo.pt", hoje.minusDays(10), "pedro");

    // o histórico vem da consulta mais antiga para a mais recente
    List<RegistoConsulta> historico = consultas.historicoDeAuditoria();
    assertEquals(3, historico.size());
    assertEquals("joao", historico.get(0).autor());
    assertEquals("ana@exemplo.pt", historico.get(0).emailMembro());
    assertEquals("maria", historico.get(1).autor());
    assertEquals("bruno@exemplo.pt", historico.get(1).emailMembro());
    assertEquals("pedro", historico.get(2).autor());
    assertEquals("ana@exemplo.pt", historico.get(2).emailMembro());
  }
}
