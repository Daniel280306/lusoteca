package pt.ul.fc.css.pontoeiro.presentation;

import jakarta.validation.Valid;
import java.time.LocalDate;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import pt.ul.fc.css.pontoeiro.business.MembroTransactionScripts;
import pt.ul.fc.css.pontoeiro.business.PontosTransactionScripts;
import pt.ul.fc.css.pontoeiro.business.SaldoMembro;
import pt.ul.fc.css.pontoeiro.business.exception.ApplicationException;
import pt.ul.fc.css.pontoeiro.presentation.dto.AtribuicaoResponse;
import pt.ul.fc.css.pontoeiro.presentation.dto.AtribuirPontosRequest;
import pt.ul.fc.css.pontoeiro.presentation.dto.MembroResponse;
import pt.ul.fc.css.pontoeiro.presentation.dto.RegistarMembroRequest;
import pt.ul.fc.css.pontoeiro.presentation.dto.SaldoResponse;

/**
 * API REST dos membros. Só traduz HTTP para chamadas aos transaction scripts da fase 1, que
 * continuam a ter as regras e o acesso à base de dados (decisão 13).
 */
@RestController
@RequestMapping("/api/membros")
public class MembroController {

  private final MembroTransactionScripts membros = new MembroTransactionScripts();
  private final PontosTransactionScripts pontos = new PontosTransactionScripts();

  /** Caso de uso A da fase 1: registar um membro. */
  @PostMapping
  @ResponseStatus(HttpStatus.CREATED)
  public MembroResponse registar(@Valid @RequestBody RegistarMembroRequest pedido)
      throws ApplicationException {
    membros.registarMembro(pedido.email(), pedido.nome());
    return new MembroResponse(pedido.email(), pedido.nome());
  }

  /**
   * Caso de uso B da fase 1: atribuir pontos a um membro. Responde {@code 201} se criou o lote e
   * {@code 200} se a referência externa já tinha sido usada, sem criar outro (decisão 14).
   */
  @PostMapping("/{email}/atribuicoes")
  public ResponseEntity<AtribuicaoResponse> atribuir(
      @PathVariable String email, @Valid @RequestBody AtribuirPontosRequest pedido)
      throws ApplicationException {
    boolean criado =
        pontos.atribuirPontos(
            email,
            pedido.pontos(),
            pedido.dataValidade(),
            pedido.motivo(),
            pedido.referenciaExterna());
    AtribuicaoResponse resposta =
        new AtribuicaoResponse(
            email,
            pedido.pontos(),
            pedido.dataValidade(),
            pedido.motivo(),
            pedido.referenciaExterna());
    return ResponseEntity.status(criado ? HttpStatus.CREATED : HttpStatus.OK).body(resposta);
  }

  /**
   * Caso de uso D da fase 1: o saldo e o escalão de um membro numa data. A data e o autor são
   * parâmetros do pedido porque a consulta não altera dados; o autor fica registado na auditoria.
   */
  @GetMapping("/{email}/saldo")
  public SaldoResponse saldo(
      @PathVariable String email,
      @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate data,
      @RequestParam String autor)
      throws ApplicationException {
    SaldoMembro saldo = pontos.consultarSaldo(email, data, autor);
    return new SaldoResponse(email, data, saldo.saldo(), saldo.escalao(), saldo.pontosAExpirar());
  }
}
