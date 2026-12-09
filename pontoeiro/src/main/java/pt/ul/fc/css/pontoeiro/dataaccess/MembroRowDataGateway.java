package pt.ul.fc.css.pontoeiro.dataaccess;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import pt.ul.fc.css.pontoeiro.dataaccess.exception.PersistenceException;
import pt.ul.fc.css.pontoeiro.dataaccess.exception.RecordNotFoundException;

/** Row Data Gateway da tabela membro: cada objeto corresponde a uma linha da tabela. */
public class MembroRowDataGateway {

  private static final String INSERT_MEMBRO_SQL = "INSERT INTO membro (email, nome) VALUES (?, ?)";

  private static final String GET_MEMBRO_BY_ID_SQL =
      "SELECT id, email, nome FROM membro WHERE id = ?";

  private static final String GET_MEMBRO_BY_EMAIL_SQL =
      "SELECT id, email, nome FROM membro WHERE email = ?";

  private int id;
  private String email;
  private String nome;

  /** Cria um membro novo, ainda sem id (o id é dado pela base de dados no insert). */
  public MembroRowDataGateway(String email, String nome) {
    this.email = email;
    this.nome = nome;
  }

  /** Usado pelo load. */
  private MembroRowDataGateway() {}

  public int getId() {
    return id;
  }

  public String getEmail() {
    return email;
  }

  public String getNome() {
    return nome;
  }

  /** Insere o membro na base de dados e guarda o id gerado. */
  public void insert(Connection con) throws PersistenceException {
    try (PreparedStatement ps =
        con.prepareStatement(INSERT_MEMBRO_SQL, Statement.RETURN_GENERATED_KEYS)) {
      ps.setString(1, email);
      ps.setString(2, nome);
      ps.executeUpdate();
      try (ResultSet rs = ps.getGeneratedKeys()) {
        rs.next();
        id = rs.getInt(1);
      }
    } catch (SQLException e) {
      throw new PersistenceException("Erro ao inserir o membro " + email, e);
    }
  }

  /** Devolve o membro com este id. */
  public static MembroRowDataGateway find(Connection con, int id) throws PersistenceException {
    try (PreparedStatement ps = con.prepareStatement(GET_MEMBRO_BY_ID_SQL)) {
      ps.setInt(1, id);
      try (ResultSet rs = ps.executeQuery()) {
        if (!rs.next()) throw new RecordNotFoundException("Não existe membro com o id " + id);
        return load(rs);
      }
    } catch (SQLException e) {
      throw new PersistenceException("Erro ao procurar o membro com o id " + id, e);
    }
  }

  /** Devolve o membro com este email. */
  public static MembroRowDataGateway findWithEmail(Connection con, String email)
      throws PersistenceException {
    try (PreparedStatement ps = con.prepareStatement(GET_MEMBRO_BY_EMAIL_SQL)) {
      ps.setString(1, email);
      try (ResultSet rs = ps.executeQuery()) {
        if (!rs.next()) throw new RecordNotFoundException("Não existe membro com o email " + email);
        return load(rs);
      }
    } catch (SQLException e) {
      throw new PersistenceException("Erro ao procurar o membro com o email " + email, e);
    }
  }

  /** Constrói um membro a partir da linha atual do ResultSet. */
  private static MembroRowDataGateway load(ResultSet rs) throws SQLException {
    MembroRowDataGateway membro = new MembroRowDataGateway();
    membro.id = rs.getInt("id");
    membro.email = rs.getString("email");
    membro.nome = rs.getString("nome");
    return membro;
  }
}
