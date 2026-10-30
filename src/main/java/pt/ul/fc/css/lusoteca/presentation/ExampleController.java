package pt.ul.fc.css.lusoteca.presentation;

import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import pt.ul.fc.css.lusoteca.business.dto.ExampleRequestDto;
import pt.ul.fc.css.lusoteca.business.dto.ExampleResponseDto;
import pt.ul.fc.css.lusoteca.business.services.ExampleService;

@RestController
@RequestMapping("/api/exemplos")
public class ExampleController {

  private final ExampleService service;

  public ExampleController(ExampleService service) {
    this.service = service;
  }

  @PostMapping
  public ResponseEntity<ExampleResponseDto> criar(
      @RequestHeader(value = "X-User", required = false) String utilizador,
      @Valid @RequestBody ExampleRequestDto pedido) {
    ExampleResponseDto criado = service.criar(pedido);
    return ResponseEntity.created(URI.create("/api/exemplos/" + criado.id())).body(criado);
  }

  @GetMapping
  public List<ExampleResponseDto> listar() {
    return service.listar();
  }

  @GetMapping("/{id}")
  public ExampleResponseDto obter(@PathVariable Long id) {
    return service.obter(id);
  }
}
