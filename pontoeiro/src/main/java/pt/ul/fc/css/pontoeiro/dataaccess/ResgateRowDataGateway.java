package pt.ul.fc.css.pontoeiro.dataaccess;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import pt.ul.fc.css.pontoeiro.dataaccess.exception.PersistenceException;
import pt.ul.fc.css.pontoeiro.dataaccess.exception.RecordNotFoundException;

/**
 * Row Data Gateway da tabela resgate: cada objeto corresponde a um resgate de pontos de um membro.
 * Os resgates nunca são alterados depois de inseridos, por isso não há update.
 */
public class ResgateRowDataGateway {

  private static final String INSERT_RESGATE_SQL =
      "INSERT INTO resgate (membro_id, pontos, data_resgate, motivo, referencia_externa)"
          + " VALUES (?, ?, ?, ?, ?)";

  private static final String GET_RESGATE_BY_ID_SQL =
      "SELECT id, membro_id, pontos, data_resgate, motivo, referencia_externa"
          + " FROM resgate WHERE id = ?";

  private int id;
  private int membroId;
  private int pontos;
  private LocalDate dataResgate;
  private String motivo;
  private String referenciaExterna;

  /** Cria um resgate novo, ainda sem id (o id é dado pela base de dados no insert). */
  public ResgateRowDataGateway(
      int membroId, int pontos, LocalDate dataResgate, String motivo, String referenciaExterna) {
    this.membroId = membroId;
    this.pontos = pontos;
    this.dataResgate = dataResgate;
    this.motivo = motivo;
    this.referenciaExterna = referenciaExterna;
  }

  /** Usado pelo load. */
  private ResgateRowDataGateway() {}

  public int getId() {
    return id;
  }

  public int getMembroId() {
    return membroId;
  }

  public int getPontos() {
    return pontos;
  }

  public LocalDate getDataResgate() {
    return dataResgate;
  }

  public String getMotivo() {
    return motivo;
  }

  public String getReferenciaExterna() {
    return referenciaExterna;
  }

  /** Insere o resgate na base de dados e guarda o id gerado. */
  public void insert(Connection con) throws PersistenceException {
    try (PreparedStatement ps =
        con.prepareStatement(INSERT_RESGATE_SQL, Statement.RETURN_GENERATED_KEYS)) {
      ps.setInt(1, membroId);
      ps.setInt(2, pontos);
      ps.setDate(3, Date.valueOf(dataResgate));
      ps.setString(4, motivo);
      ps.setString(5, referenciaExterna);
      ps.executeUpdate();
      try (ResultSet rs = ps.getGeneratedKeys()) {
        rs.next();
        id = rs.getInt(1);
      }
    } catch (SQLException e) {
      throw new PersistenceException("Erro ao inserir o resgate do membro " + membroId, e);
    }
  }

  /** Devolve o resgate com este id. */
  public static ResgateRowDataGateway find(Connection con, int id) throws PersistenceException {
    try (PreparedStatement ps = con.prepareStatement(GET_RESGATE_BY_ID_SQL)) {
      ps.setInt(1, id);
      try (ResultSet rs = ps.executeQuery()) {
        if (!rs.next()) throw new RecordNotFoundException("Não existe resgate com o id " + id);
        return load(rs);
      }
    } catch (SQLException e) {
      throw new PersistenceException("Erro ao procurar o resgate com o id " + id, e);
    }
  }

  /** Constrói um resgate a partir da linha atual do ResultSet. */
  private static ResgateRowDataGateway load(ResultSet rs) throws SQLException {
    ResgateRowDataGateway resgate = new ResgateRowDataGateway();
    resgate.id = rs.getInt("id");
    resgate.membroId = rs.getInt("membro_id");
    resgate.pontos = rs.getInt("pontos");
    resgate.dataResgate = rs.getDate("data_resgate").toLocalDate();
    resgate.motivo = rs.getString("motivo");
    resgate.referenciaExterna = rs.getString("referencia_externa");
    return resgate;
  }
}
