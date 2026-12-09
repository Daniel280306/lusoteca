package pt.ul.fc.css.pontoeiro.dataaccess;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import pt.ul.fc.css.pontoeiro.dataaccess.exception.PersistenceException;

/**
 * Row Data Gateway da tabela consumo: cada objeto diz quantos pontos um resgate tirou de um lote. A
 * chave é o par (resgate, lote), por isso não há id gerado. Os consumos nunca são alterados.
 */
public class ConsumoRowDataGateway {

  private static final String INSERT_CONSUMO_SQL =
      "INSERT INTO consumo (resgate_id, lote_id, pontos) VALUES (?, ?, ?)";

  private static final String GET_CONSUMOS_BY_LOTE_SQL =
      "SELECT resgate_id, lote_id, pontos FROM consumo WHERE lote_id = ?";

  private int resgateId;
  private int loteId;
  private int pontos;

  /** Cria um consumo: o resgate tirou estes pontos deste lote. */
  public ConsumoRowDataGateway(int resgateId, int loteId, int pontos) {
    this.resgateId = resgateId;
    this.loteId = loteId;
    this.pontos = pontos;
  }

  public int getResgateId() {
    return resgateId;
  }

  public int getLoteId() {
    return loteId;
  }

  public int getPontos() {
    return pontos;
  }

  /** Insere o consumo na base de dados. */
  public void insert(Connection con) throws PersistenceException {
    try (PreparedStatement ps = con.prepareStatement(INSERT_CONSUMO_SQL)) {
      ps.setInt(1, resgateId);
      ps.setInt(2, loteId);
      ps.setInt(3, pontos);
      ps.executeUpdate();
    } catch (SQLException e) {
      throw new PersistenceException(
          "Erro ao inserir o consumo do lote " + loteId + " no resgate " + resgateId, e);
    }
  }

  /**
   * Devolve todos os consumos feitos a este lote, por todos os resgates. Se o lote nunca foi usado,
   * devolve uma lista vazia.
   */
  public static List<ConsumoRowDataGateway> findConsumosDoLote(Connection con, int loteId)
      throws PersistenceException {
    try (PreparedStatement ps = con.prepareStatement(GET_CONSUMOS_BY_LOTE_SQL)) {
      ps.setInt(1, loteId);
      try (ResultSet rs = ps.executeQuery()) {
        List<ConsumoRowDataGateway> consumos = new ArrayList<>();
        while (rs.next()) consumos.add(load(rs));
        return consumos;
      }
    } catch (SQLException e) {
      throw new PersistenceException("Erro ao procurar os consumos do lote " + loteId, e);
    }
  }

  /** Constrói um consumo a partir da linha atual do ResultSet. */
  private static ConsumoRowDataGateway load(ResultSet rs) throws SQLException {
    return new ConsumoRowDataGateway(
        rs.getInt("resgate_id"), rs.getInt("lote_id"), rs.getInt("pontos"));
  }
}
