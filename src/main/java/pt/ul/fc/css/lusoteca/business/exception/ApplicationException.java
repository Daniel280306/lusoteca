package pt.ul.fc.css.lusoteca.business.exception;

public abstract class ApplicationException extends RuntimeException {

  private static final long serialVersionUID = -3416001628323171383L;

  protected ApplicationException(String message) {
    super(message);
  }

  protected ApplicationException(String message, Throwable cause) {
    super(message, cause);
  }
}
