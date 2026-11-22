package pt.ul.fc.css.lusoteca.presentation;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import pt.ul.fc.css.lusoteca.business.exception.BusinessRuleException;
import pt.ul.fc.css.lusoteca.business.exception.NotFoundException;

@RestControllerAdvice
public class RestExceptionHandler {

  @ExceptionHandler(NotFoundException.class)
  public ProblemDetail naoEncontrado(NotFoundException e) {
    return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, e.getMessage());
  }

  @ExceptionHandler(BusinessRuleException.class)
  public ProblemDetail regraDeNegocio(BusinessRuleException e) {
    return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, e.getMessage());
  }

  @ExceptionHandler(MethodArgumentNotValidException.class)
  public ProblemDetail pedidoInvalido(MethodArgumentNotValidException e) {
    return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, e.getMessage());
  }

  // rede de segurança das restrições da base de dados (ex.: dois registos com o mesmo email ao
  // mesmo tempo, que passam ambos a verificação do handler)
  @ExceptionHandler(DataIntegrityViolationException.class)
  public ProblemDetail restricaoViolada(DataIntegrityViolationException e) {
    return ProblemDetail.forStatusAndDetail(
        HttpStatus.CONFLICT, "O pedido viola uma restrição dos dados.");
  }

  @ExceptionHandler(OptimisticLockingFailureException.class)
  public ProblemDetail conflitoDeConcorrencia(OptimisticLockingFailureException e) {
    return ProblemDetail.forStatusAndDetail(
        HttpStatus.CONFLICT, "O recurso foi alterado por outro pedido. Tente novamente.");
  }
}
