package pt.ul.fc.css.pontoeiro.dataaccess;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import pt.ul.fc.css.pontoeiro.dataaccess.exception.PersistenceException;

/**
 * Row Data Gateway da tabela escalao: cada objeto corresponde a um escalão e ao número mínimo de
 * pontos para o atingir. Os escalões são configurados no schema.sql.
 */
public class EscalaoRowDataGateway {

  private static final String GET_ALL_ESCALOES_SQL =
      "SELECT id, nome, pontos_minimos FROM escalao ORDER BY pontos_minimos";

  private int id;
  private String nome;
  private int pontosMinimos;

  /** Usado pelo load. */
  private EscalaoRowDataGateway() {}

  public int getId() {
    return id;
  }

  public String getNome() {
    return nome;
  }

  public int getPontosMinimos() {
    return pontosMinimos;
  }

  /** Devolve todos os escalões, por ordem crescente de pontos mínimos. */
  public static List<EscalaoRowDataGateway> findEscaloes(Connection con)
      throws PersistenceException {
    try (PreparedStatement ps = con.prepareStatement(GET_ALL_ESCALOES_SQL);
        ResultSet rs = ps.executeQuery()) {
      List<EscalaoRowDataGateway> escaloes = new ArrayList<>();
      while (rs.next()) escaloes.add(load(rs));
      return escaloes;
    } catch (SQLException e) {
      throw new PersistenceException("Erro ao ler os escalões", e);
    }
  }

  /** Constrói um escalão a partir da linha atual do ResultSet. */
  private static EscalaoRowDataGateway load(ResultSet rs) throws SQLException {
    EscalaoRowDataGateway escalao = new EscalaoRowDataGateway();
    escalao.id = rs.getInt("id");
    escalao.nome = rs.getString("nome");
    escalao.pontosMinimos = rs.getInt("pontos_minimos");
    return escalao;
  }
}
