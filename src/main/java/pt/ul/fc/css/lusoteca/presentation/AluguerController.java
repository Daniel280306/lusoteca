package pt.ul.fc.css.lusoteca.presentation;

import jakarta.validation.Valid;
import java.net.URI;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import pt.ul.fc.css.lusoteca.business.dto.AluguerRequestDto;
import pt.ul.fc.css.lusoteca.business.dto.AluguerResponseDto;
import pt.ul.fc.css.lusoteca.business.services.AluguerService;

@RestController
@RequestMapping("/api/alugueres")
public class AluguerController {

  private final AluguerService service;
  private final Autenticacao autenticacao;

  public AluguerController(AluguerService service, Autenticacao autenticacao) {
    this.service = service;
    this.autenticacao = autenticacao;
  }

  /** Caso de uso N: levantar um exemplar, com ou sem reserva prévia. */
  @PostMapping
  public ResponseEntity<AluguerResponseDto> levantar(@Valid @RequestBody AluguerRequestDto pedido) {
    AluguerResponseDto aluguer = service.levantar(autenticacao.utilizadorId(), pedido);
    return ResponseEntity.created(URI.create("/api/alugueres/" + aluguer.id())).body(aluguer);
  }

  /** Caso de uso O: devolver um exemplar alugado. */
  @PostMapping("/{id}/devolucao")
  public AluguerResponseDto devolver(@PathVariable Long id) {
    return service.devolver(autenticacao.utilizadorId(), id);
  }
}
