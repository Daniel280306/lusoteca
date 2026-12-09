package pt.ul.fc.css.pontoeiro.business;

import java.sql.Connection;
import java.sql.SQLException;
import pt.ul.fc.css.pontoeiro.business.exception.ApplicationException;
import pt.ul.fc.css.pontoeiro.dataaccess.ConnectionManager;
import pt.ul.fc.css.pontoeiro.dataaccess.MembroRowDataGateway;
import pt.ul.fc.css.pontoeiro.dataaccess.exception.PersistenceException;
import pt.ul.fc.css.pontoeiro.dataaccess.exception.RecordNotFoundException;

/** Casos de uso sobre membros. */
public class MembroTransactionScripts {

  /** Caso de uso A: regista um membro novo com este email e nome. */
  public void registarMembro(String email, String nome) throws ApplicationException {
    if (!isFilled(email) || !isFilled(nome))
      throw new ApplicationException("O email e o nome têm de estar preenchidos");

    try (Connection con = ConnectionManager.getConnection()) {
      if (existeMembro(con, email))
        throw new ApplicationException("Já existe um membro com o email " + email);

      MembroRowDataGateway membro = new MembroRowDataGateway(email, nome);
      membro.insert(con);
    } catch (PersistenceException | SQLException e) {
      throw new ApplicationException("Erro ao registar o membro " + email, e);
    }
  }

  private boolean existeMembro(Connection con, String email) throws PersistenceException {
    try {
      MembroRowDataGateway.findWithEmail(con, email);
      return true;
    } catch (RecordNotFoundException e) {
      return false;
    }
  }

  private boolean isFilled(String texto) {
    return texto != null && !texto.isBlank();
  }
}
