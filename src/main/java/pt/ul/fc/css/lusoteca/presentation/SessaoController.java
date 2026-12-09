package pt.ul.fc.css.lusoteca.presentation;

import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import pt.ul.fc.css.lusoteca.business.dto.LoginRequestDto;
import pt.ul.fc.css.lusoteca.business.dto.UtilizadorResponseDto;
import pt.ul.fc.css.lusoteca.business.services.SessaoService;

@RestController
@RequestMapping("/api/sessoes")
public class SessaoController {

  private final SessaoService service;

  public SessaoController(SessaoService service) {
    this.service = service;
  }

  /** Login mock do funcionário (caso de uso A, JavaFX): devolve o funcionário e o seu id. */
  @PostMapping("/funcionarios")
  public UtilizadorResponseDto entrarFuncionario(@Valid @RequestBody LoginRequestDto pedido) {
    return service.entrarFuncionario(pedido.email());
  }
}
