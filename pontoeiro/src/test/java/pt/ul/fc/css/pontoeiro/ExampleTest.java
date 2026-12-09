package pt.ul.fc.css.pontoeiro;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import pt.ul.fc.css.pontoeiro.dataaccess.ConnectionManager;

class ExampleTest {

  // cada teste comeca com uma base de dados H2 acabada de criar a partir do schema.sql
  // Não utilize essa classe. Crie novas classes para testar o que deseja.
  @BeforeEach
  void recriarBaseDeDados() throws SQLException {
    try (Connection con = ConnectionManager.getConnection();
        Statement st = con.createStatement()) {
      st.execute("DROP ALL OBJECTS");
      st.execute("RUNSCRIPT FROM 'classpath:schema.sql'");
    }
  }

  @Test
  void ligacaoABaseDeDados() throws SQLException {
    try (Connection con = ConnectionManager.getConnection();
        Statement st = con.createStatement();
        ResultSet rs = st.executeQuery("SELECT 1")) {
      rs.next();
      assertEquals(1, rs.getInt(1));
    }
  }

  // TODO testes dos cenarios do enunciado
}
