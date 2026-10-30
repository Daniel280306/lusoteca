package pt.ul.fc.css.lusoteca.business.exception;

public class NotFoundException extends ApplicationException {

  private static final long serialVersionUID = 4484081634671467186L;

  public NotFoundException(String message) {
    super(message);
  }
}
