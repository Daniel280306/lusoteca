package pt.ul.fc.css.lusoteca.presentation;

import jakarta.validation.Valid;
import java.net.URI;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import pt.ul.fc.css.lusoteca.business.dto.AlterarEstadoRequestDto;
import pt.ul.fc.css.lusoteca.business.dto.ExemplarResponseDto;
import pt.ul.fc.css.lusoteca.business.dto.RegistarRestauroRequestDto;
import pt.ul.fc.css.lusoteca.business.dto.RestauroResponseDto;
import pt.ul.fc.css.lusoteca.business.services.ExemplarService;
import pt.ul.fc.css.lusoteca.business.services.RestauroService;

@RestController
@RequestMapping("/api/exemplares")
public class ExemplarController {

  private final RestauroService restauroService;
  private final ExemplarService exemplarService;
  private final Autenticacao autenticacao;

  public ExemplarController(
      RestauroService restauroService, ExemplarService exemplarService, Autenticacao autenticacao) {
    this.restauroService = restauroService;
    this.exemplarService = exemplarService;
    this.autenticacao = autenticacao;
  }

  /** Caso de uso G: alterar o estado de um exemplar. */
  @PatchMapping("/{id}/estado")
  public ExemplarResponseDto alterarEstado(
      @PathVariable Long id, @Valid @RequestBody AlterarEstadoRequestDto pedido) {
    return exemplarService.alterarEstado(id, pedido);
  }

  /** Caso de uso H: registar um restauro sobre um exemplar. */
  @PostMapping("/{id}/restauros")
  public ResponseEntity<RestauroResponseDto> registarRestauro(
      @PathVariable Long id, @Valid @RequestBody RegistarRestauroRequestDto pedido) {
    RestauroResponseDto restauro =
        restauroService.registar(autenticacao.utilizadorId(), id, pedido);
    return ResponseEntity.created(
            URI.create("/api/exemplares/" + id + "/restauros/" + restauro.id()))
        .body(restauro);
  }
}
