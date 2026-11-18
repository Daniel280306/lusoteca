package pt.ul.fc.css.lusoteca.presentation;

import jakarta.validation.Valid;
import java.net.URI;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import pt.ul.fc.css.lusoteca.business.dto.ClubeRequestDto;
import pt.ul.fc.css.lusoteca.business.dto.ClubeResponseDto;
import pt.ul.fc.css.lusoteca.business.services.ClubeService;

@RestController
@RequestMapping("/api/clubes")
public class ClubeController {

  private final ClubeService service;

  public ClubeController(ClubeService service) {
    this.service = service;
  }

  /** Caso de uso A: registar um novo clube. */
  @PostMapping
  public ResponseEntity<ClubeResponseDto> registar(@Valid @RequestBody ClubeRequestDto pedido) {
    ClubeResponseDto criado = service.registar(pedido);
    return ResponseEntity.created(URI.create("/api/clubes/" + criado.id())).body(criado);
  }
}
