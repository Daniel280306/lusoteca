package pt.ul.fc.css.pontoeiro.presentation;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import pt.ul.fc.css.pontoeiro.business.MembroTransactionScripts;
import pt.ul.fc.css.pontoeiro.business.exception.ApplicationException;
import pt.ul.fc.css.pontoeiro.presentation.dto.MembroResponse;
import pt.ul.fc.css.pontoeiro.presentation.dto.RegistarMembroRequest;

/**
 * API REST dos membros. Só traduz HTTP para chamadas aos transaction scripts da fase 1, que
 * continuam a ter as regras e o acesso à base de dados (decisão 13).
 */
@RestController
@RequestMapping("/api/membros")
public class MembroController {

  private final MembroTransactionScripts membros = new MembroTransactionScripts();

  /** Caso de uso A da fase 1: registar um membro. */
  @PostMapping
  @ResponseStatus(HttpStatus.CREATED)
  public MembroResponse registar(@Valid @RequestBody RegistarMembroRequest pedido)
      throws ApplicationException {
    membros.registarMembro(pedido.email(), pedido.nome());
    return new MembroResponse(pedido.email(), pedido.nome());
  }
}
