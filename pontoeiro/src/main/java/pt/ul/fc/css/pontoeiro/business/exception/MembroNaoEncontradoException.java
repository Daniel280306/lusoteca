package pt.ul.fc.css.pontoeiro.business.exception;

/**
 * Não existe nenhum membro com este email. É uma {@link ApplicationException}, como as outras
 * recusas, mas separada para a API REST poder responder {@code 404}.
 */
public class MembroNaoEncontradoException extends ApplicationException {

  private static final long serialVersionUID = 1L;

  public MembroNaoEncontradoException(String email) {
    super("Não existe nenhum membro com o email " + email);
  }
}
