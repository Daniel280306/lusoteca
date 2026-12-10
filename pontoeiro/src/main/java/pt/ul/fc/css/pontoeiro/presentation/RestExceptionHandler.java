package pt.ul.fc.css.pontoeiro.presentation;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import pt.ul.fc.css.pontoeiro.business.exception.ApplicationException;
import pt.ul.fc.css.pontoeiro.business.exception.MembroNaoEncontradoException;

/** Traduz as exceções dos transaction scripts para códigos HTTP. */
@RestControllerAdvice
public class RestExceptionHandler {

  @ExceptionHandler(MembroNaoEncontradoException.class)
  public ProblemDetail membroNaoEncontrado(MembroNaoEncontradoException e) {
    return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, e.getMessage());
  }

  /**
   * Um caso de uso recusou o pedido por uma regra (por exemplo, o email já existe). Se a exceção
   * tiver uma causa, foi um erro da base de dados e não uma regra, por isso é {@code 500}.
   */
  @ExceptionHandler(ApplicationException.class)
  public ProblemDetail recusado(ApplicationException e) {
    if (e.getCause() != null) {
      return ProblemDetail.forStatusAndDetail(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage());
    }
    return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, e.getMessage());
  }

  @ExceptionHandler(MethodArgumentNotValidException.class)
  public ProblemDetail pedidoInvalido(MethodArgumentNotValidException e) {
    return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, e.getMessage());
  }
}
