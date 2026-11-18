package pt.ul.fc.css.lusoteca.presentation;

import jakarta.validation.Valid;
import java.net.URI;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import pt.ul.fc.css.lusoteca.business.dto.ReservaRequestDto;
import pt.ul.fc.css.lusoteca.business.dto.ReservaResponseDto;
import pt.ul.fc.css.lusoteca.business.services.ReservaService;

@RestController
@RequestMapping("/api/reservas")
public class ReservaController {

  private final ReservaService service;
  private final Autenticacao autenticacao;

  public ReservaController(ReservaService service, Autenticacao autenticacao) {
    this.service = service;
    this.autenticacao = autenticacao;
  }

  /** Caso de uso L: reservar um título num clube. */
  @PostMapping
  public ResponseEntity<ReservaResponseDto> reservar(@Valid @RequestBody ReservaRequestDto pedido) {
    ReservaResponseDto reserva = service.reservar(autenticacao.utilizadorId(), pedido);
    return ResponseEntity.created(URI.create("/api/reservas/" + reserva.id())).body(reserva);
  }

  /** Caso de uso M: cancelar uma reserva. A reserva não é apagada, passa a cancelada. */
  @PostMapping("/{id}/cancelamento")
  public ReservaResponseDto cancelar(@PathVariable Long id) {
    return service.cancelar(autenticacao.utilizadorId(), id);
  }
}
