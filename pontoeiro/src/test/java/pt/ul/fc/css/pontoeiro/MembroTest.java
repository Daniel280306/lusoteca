package pt.ul.fc.css.pontoeiro;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import pt.ul.fc.css.pontoeiro.business.MembroTransactionScripts;
import pt.ul.fc.css.pontoeiro.business.exception.ApplicationException;
import pt.ul.fc.css.pontoeiro.dataaccess.ConnectionManager;
import pt.ul.fc.css.pontoeiro.dataaccess.MembroRowDataGateway;
import pt.ul.fc.css.pontoeiro.dataaccess.exception.PersistenceException;

class MembroTest {

  private final MembroTransactionScripts membros = new MembroTransactionScripts();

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
  void t2_emailJaExistenteERejeitado()
      throws ApplicationException, SQLException, PersistenceException {
    membros.registarMembro("ana@exemplo.pt", "Ana");

    ApplicationException e =
        assertThrows(
            ApplicationException.class,
            () -> membros.registarMembro("ana@exemplo.pt", "Outra Ana"));
    // a mensagem tem de ser a da validação do script, e não a do erro da base de dados (UNIQUE)
    assertEquals("Já existe um membro com o email ana@exemplo.pt", e.getMessage());

    // o membro original continua lá, sem alterações
    try (Connection con = ConnectionManager.getConnection()) {
      MembroRowDataGateway membro = MembroRowDataGateway.findWithEmail(con, "ana@exemplo.pt");
      assertEquals("Ana", membro.getNome());
    }
  }
}
