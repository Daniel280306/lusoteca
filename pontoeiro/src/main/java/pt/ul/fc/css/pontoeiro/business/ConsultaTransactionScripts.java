package pt.ul.fc.css.pontoeiro.business;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import pt.ul.fc.css.pontoeiro.business.exception.ApplicationException;
import pt.ul.fc.css.pontoeiro.dataaccess.ConnectionManager;
import pt.ul.fc.css.pontoeiro.dataaccess.ConsultaRowDataGateway;
import pt.ul.fc.css.pontoeiro.dataaccess.MembroRowDataGateway;
import pt.ul.fc.css.pontoeiro.dataaccess.exception.PersistenceException;

/** Casos de uso sobre as consultas registadas (auditoria). */
public class ConsultaTransactionScripts {

  /**
   * Caso de uso E: devolve todas as consultas registadas, da mais antiga para a mais recente, com o
   * autor, o email do membro consultado e o instante.
   */
  public List<RegistoConsulta> historicoDeAuditoria() throws ApplicationException {
    try (Connection con = ConnectionManager.getConnection()) {
      List<RegistoConsulta> historico = new ArrayList<>();
      for (ConsultaRowDataGateway consulta : ConsultaRowDataGateway.findConsultas(con)) {
        MembroRowDataGateway membro = MembroRowDataGateway.find(con, consulta.getMembroId());
        historico.add(
            new RegistoConsulta(consulta.getAutor(), membro.getEmail(), consulta.getInstante()));
      }
      return historico;
    } catch (PersistenceException | SQLException e) {
      throw new ApplicationException("Erro ao ler o histórico de auditoria", e);
    }
  }
}
