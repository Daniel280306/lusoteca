package pt.ul.fc.css.pontoeiro.dataaccess;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import pt.ul.fc.css.pontoeiro.dataaccess.exception.PersistenceException;

/**
 * Row Data Gateway da tabela consulta (auditoria): cada objeto corresponde a um registo de uma
 * consulta de saldo.
 */
public class ConsultaRowDataGateway {

  private static final String INSERT_CONSULTA_SQL =
      "INSERT INTO consulta (autor, membro_id, instante) VALUES (?, ?, ?)";

  private static final String GET_ALL_CONSULTAS_SQL =
      "SELECT id, autor, membro_id, instante FROM consulta ORDER BY instante, id";

  private int id;
  private String autor;
  private int membroId;
  private LocalDateTime instante;

  /** Cria um registo de consulta novo, ainda sem id (o id é dado pela base de dados no insert). */
  public ConsultaRowDataGateway(String autor, int membroId, LocalDateTime instante) {
    this.autor = autor;
    this.membroId = membroId;
    this.instante = instante;
  }

  /** Usado pelo load. */
  private ConsultaRowDataGateway() {}

  public int getId() {
    return id;
  }

  public String getAutor() {
    return autor;
  }

  public int getMembroId() {
    return membroId;
  }

  public LocalDateTime getInstante() {
    return instante;
  }

  /** Insere o registo de consulta na base de dados e guarda o id gerado. */
  public void insert(Connection con) throws PersistenceException {
    try (PreparedStatement ps =
        con.prepareStatement(INSERT_CONSULTA_SQL, Statement.RETURN_GENERATED_KEYS)) {
      ps.setString(1, autor);
      ps.setInt(2, membroId);
      ps.setTimestamp(3, Timestamp.valueOf(instante));
      ps.executeUpdate();
      try (ResultSet rs = ps.getGeneratedKeys()) {
        rs.next();
        id = rs.getInt(1);
      }
    } catch (SQLException e) {
      throw new PersistenceException("Erro ao inserir a consulta do membro " + membroId, e);
    }
  }

  /** Devolve todas as consultas registadas, da mais antiga para a mais recente. */
  public static List<ConsultaRowDataGateway> findConsultas(Connection con)
      throws PersistenceException {
    try (PreparedStatement ps = con.prepareStatement(GET_ALL_CONSULTAS_SQL);
        ResultSet rs = ps.executeQuery()) {
      List<ConsultaRowDataGateway> consultas = new ArrayList<>();
      while (rs.next()) consultas.add(load(rs));
      return consultas;
    } catch (SQLException e) {
      throw new PersistenceException("Erro ao ler as consultas", e);
    }
  }

  /** Constrói um registo de consulta a partir da linha atual do ResultSet. */
  private static ConsultaRowDataGateway load(ResultSet rs) throws SQLException {
    ConsultaRowDataGateway consulta = new ConsultaRowDataGateway();
    consulta.id = rs.getInt("id");
    consulta.autor = rs.getString("autor");
    consulta.membroId = rs.getInt("membro_id");
    consulta.instante = rs.getTimestamp("instante").toLocalDateTime();
    return consulta;
  }
}
