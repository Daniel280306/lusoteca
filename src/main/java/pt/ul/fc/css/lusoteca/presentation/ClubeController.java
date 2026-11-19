package pt.ul.fc.css.lusoteca.presentation;

import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import pt.ul.fc.css.lusoteca.business.dto.ClubeDetalheResponseDto;
import pt.ul.fc.css.lusoteca.business.dto.ClubeRequestDto;
import pt.ul.fc.css.lusoteca.business.dto.ClubeResponseDto;
import pt.ul.fc.css.lusoteca.business.dto.ExemplarRequestDto;
import pt.ul.fc.css.lusoteca.business.dto.ExemplarResponseDto;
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

  /** Caso de uso E: adicionar um novo exemplar de um título a um clube. */
  @PostMapping("/{id}/exemplares")
  public ResponseEntity<ExemplarResponseDto> adicionarExemplar(
      @PathVariable Long id, @Valid @RequestBody ExemplarRequestDto pedido) {
    ExemplarResponseDto criado = service.adicionarExemplar(id, pedido);
    return ResponseEntity.created(URI.create("/api/exemplares/" + criado.id())).body(criado);
  }

  /** Caso de uso B: listar todos os clubes. */
  @GetMapping
  public List<ClubeResponseDto> listar() {
    return service.listar();
  }

  /** Caso de uso C: os detalhes de um clube, com os seus exemplares. */
  @GetMapping("/{id}")
  public ClubeDetalheResponseDto obter(@PathVariable Long id) {
    return service.obter(id);
  }
}
