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
import pt.ul.fc.css.lusoteca.business.dto.AluguerResponseDto;
import pt.ul.fc.css.lusoteca.business.dto.RegistarFuncionarioRequestDto;
import pt.ul.fc.css.lusoteca.business.dto.RegistarSocioRequestDto;
import pt.ul.fc.css.lusoteca.business.dto.UtilizadorResponseDto;
import pt.ul.fc.css.lusoteca.business.services.UtilizadorService;

@RestController
@RequestMapping("/api/utilizadores")
public class UtilizadorController {

  private final UtilizadorService service;

  public UtilizadorController(UtilizadorService service) {
    this.service = service;
  }

  @PostMapping("/socios")
  public ResponseEntity<UtilizadorResponseDto> registarSocio(
      @Valid @RequestBody RegistarSocioRequestDto pedido) {
    UtilizadorResponseDto criado = service.registarSocio(pedido);
    return ResponseEntity.created(URI.create("/api/utilizadores/" + criado.id())).body(criado);
  }

  @PostMapping("/funcionarios")
  public ResponseEntity<UtilizadorResponseDto> registarFuncionario(
      @Valid @RequestBody RegistarFuncionarioRequestDto pedido) {
    UtilizadorResponseDto criado = service.registarFuncionario(pedido);
    return ResponseEntity.created(URI.create("/api/utilizadores/" + criado.id())).body(criado);
  }

  @GetMapping
  public List<UtilizadorResponseDto> listar() {
    return service.listar();
  }

  @GetMapping("/{id}")
  public UtilizadorResponseDto obter(@PathVariable Long id) {
    return service.obter(id);
  }

  /** Histórico de um sócio: os alugueres que fez, incluindo os já devolvidos. */
  @GetMapping("/{id}/alugueres")
  public List<AluguerResponseDto> historico(@PathVariable Long id) {
    return service.historico(id);
  }
}
