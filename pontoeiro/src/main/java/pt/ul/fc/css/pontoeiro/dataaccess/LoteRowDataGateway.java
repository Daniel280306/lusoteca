package pt.ul.fc.css.pontoeiro.dataaccess;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import pt.ul.fc.css.pontoeiro.dataaccess.exception.PersistenceException;
import pt.ul.fc.css.pontoeiro.dataaccess.exception.RecordNotFoundException;

/**
 * Row Data Gateway da tabela lote: cada objeto corresponde a um lote de pontos atribuído a um
 * membro. Os lotes nunca são alterados depois de inseridos, por isso não há update.
 */
public class LoteRowDataGateway {

  private static final String INSERT_LOTE_SQL =
      "INSERT INTO lote (membro_id, pontos, data_atribuicao, data_validade, motivo,"
          + " referencia_externa) VALUES (?, ?, ?, ?, ?, ?)";

  private static final String GET_LOTE_BY_ID_SQL =
      "SELECT id, membro_id, pontos, data_atribuicao, data_validade, motivo, referencia_externa"
          + " FROM lote WHERE id = ?";

  private static final String GET_LOTES_BY_MEMBRO_SQL =
      "SELECT id, membro_id, pontos, data_atribuicao, data_validade, motivo, referencia_externa"
          + " FROM lote WHERE membro_id = ? ORDER BY data_validade, id";

  private static final String EXISTE_LOTE_COM_REFERENCIA_SQL =
      "SELECT 1 FROM lote WHERE membro_id = ? AND referencia_externa = ?";

  private int id;
  private int membroId;
  private int pontos;
  private LocalDate dataAtribuicao;
  private LocalDate dataValidade;
  private String motivo;
  private String referenciaExterna;

  /** Cria um lote novo, ainda sem id (o id é dado pela base de dados no insert). */
  public LoteRowDataGateway(
      int membroId,
      int pontos,
      LocalDate dataAtribuicao,
      LocalDate dataValidade,
      String motivo,
      String referenciaExterna) {
    this.membroId = membroId;
    this.pontos = pontos;
    this.dataAtribuicao = dataAtribuicao;
    this.dataValidade = dataValidade;
    this.motivo = motivo;
    this.referenciaExterna = referenciaExterna;
  }

  /** Usado pelo load. */
  private LoteRowDataGateway() {}

  public int getId() {
    return id;
  }

  public int getMembroId() {
    return membroId;
  }

  public int getPontos() {
    return pontos;
  }

  public LocalDate getDataAtribuicao() {
    return dataAtribuicao;
  }

  public LocalDate getDataValidade() {
    return dataValidade;
  }

  public String getMotivo() {
    return motivo;
  }

  public String getReferenciaExterna() {
    return referenciaExterna;
  }

  /** Insere o lote na base de dados e guarda o id gerado. */
  public void insert(Connection con) throws PersistenceException {
    try (PreparedStatement ps =
        con.prepareStatement(INSERT_LOTE_SQL, Statement.RETURN_GENERATED_KEYS)) {
      ps.setInt(1, membroId);
      ps.setInt(2, pontos);
      ps.setDate(3, Date.valueOf(dataAtribuicao));
      ps.setDate(4, Date.valueOf(dataValidade));
      ps.setString(5, motivo);
      ps.setString(6, referenciaExterna);
      ps.executeUpdate();
      try (ResultSet rs = ps.getGeneratedKeys()) {
        rs.next();
        id = rs.getInt(1);
      }
    } catch (SQLException e) {
      throw new PersistenceException("Erro ao inserir o lote do membro " + membroId, e);
    }
  }

  /** Diz se o membro já tem um lote com esta referência externa. */
  public static boolean existeComReferencia(Connection con, int membroId, String referenciaExterna)
      throws PersistenceException {
    try (PreparedStatement ps = con.prepareStatement(EXISTE_LOTE_COM_REFERENCIA_SQL)) {
      ps.setInt(1, membroId);
      ps.setString(2, referenciaExterna);
      try (ResultSet rs = ps.executeQuery()) {
        return rs.next();
      }
    } catch (SQLException e) {
      throw new PersistenceException(
          "Erro ao procurar o lote " + referenciaExterna + " do membro " + membroId, e);
    }
  }

  /** Devolve o lote com este id. */
  public static LoteRowDataGateway find(Connection con, int id) throws PersistenceException {
    try (PreparedStatement ps = con.prepareStatement(GET_LOTE_BY_ID_SQL)) {
      ps.setInt(1, id);
      try (ResultSet rs = ps.executeQuery()) {
        if (!rs.next()) throw new RecordNotFoundException("Não existe lote com o id " + id);
        return load(rs);
      }
    } catch (SQLException e) {
      throw new PersistenceException("Erro ao procurar o lote com o id " + id, e);
    }
  }

  /**
   * Devolve todos os lotes de um membro, por ordem crescente de data de validade (e, em caso de
   * empate, pela ordem de criação). Se o membro não tiver lotes, devolve uma lista vazia.
   */
  public static List<LoteRowDataGateway> findLotesDoMembro(Connection con, int membroId)
      throws PersistenceException {
    try (PreparedStatement ps = con.prepareStatement(GET_LOTES_BY_MEMBRO_SQL)) {
      ps.setInt(1, membroId);
      try (ResultSet rs = ps.executeQuery()) {
        List<LoteRowDataGateway> lotes = new ArrayList<>();
        while (rs.next()) lotes.add(load(rs));
        return lotes;
      }
    } catch (SQLException e) {
      throw new PersistenceException("Erro ao procurar os lotes do membro " + membroId, e);
    }
  }

  /** Constrói um lote a partir da linha atual do ResultSet. */
  private static LoteRowDataGateway load(ResultSet rs) throws SQLException {
    LoteRowDataGateway lote = new LoteRowDataGateway();
    lote.id = rs.getInt("id");
    lote.membroId = rs.getInt("membro_id");
    lote.pontos = rs.getInt("pontos");
    lote.dataAtribuicao = rs.getDate("data_atribuicao").toLocalDate();
    lote.dataValidade = rs.getDate("data_validade").toLocalDate();
    lote.motivo = rs.getString("motivo");
    lote.referenciaExterna = rs.getString("referencia_externa");
    return lote;
  }
}
