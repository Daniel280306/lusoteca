package pt.ul.fc.css.lusoteca.presentation.web;

import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import pt.ul.fc.css.lusoteca.business.dto.UtilizadorResponseDto;
import pt.ul.fc.css.lusoteca.business.exception.NotFoundException;
import pt.ul.fc.css.lusoteca.business.services.SessaoService;

/**
 * Interface web dos sócios (Thymeleaf). Como no exemplo das aulas, chama os mesmos services que a
 * API REST, põe o resultado no {@code Model} e devolve o nome do template. O sócio que entrou fica
 * guardado na sessão HTTP (decisão 19); as páginas sem sessão voltam ao login.
 */
@Controller
public class WebController {

  private static final String SOCIO_ID = "socioId";
  private static final String SOCIO_NOME = "socioNome";

  private final SessaoService sessaoService;

  public WebController(SessaoService sessaoService) {
    this.sessaoService = sessaoService;
  }

  // ----------------- Login (M) -----------------
  @GetMapping("/web/login")
  public String login() {
    return "login";
  }

  @PostMapping("/web/login")
  public String entrar(
      @RequestParam("email") String email,
      @RequestParam(value = "palavraPasse", required = false) String palavraPasse,
      HttpSession session,
      RedirectAttributes ra,
      Model model) {
    try {
      UtilizadorResponseDto socio = sessaoService.entrarSocio(email);
      session.setAttribute(SOCIO_ID, socio.id());
      session.setAttribute(SOCIO_NOME, socio.nome());
      ra.addFlashAttribute("message", "Bem-vindo, " + socio.nome() + ".");
      return "redirect:/web";
    } catch (NotFoundException ex) {
      model.addAttribute("error", ex.getMessage());
      return "login";
    }
  }

  @PostMapping("/web/logout")
  public String sair(HttpSession session, RedirectAttributes ra) {
    session.invalidate();
    ra.addFlashAttribute("message", "Saiu da sua conta.");
    return "redirect:/web/login";
  }

  // ----------------- Início -----------------
  @GetMapping("/web")
  public String inicio(HttpSession session, Model model) {
    if (session.getAttribute(SOCIO_ID) == null) {
      return "redirect:/web/login";
    }
    model.addAttribute("nome", session.getAttribute(SOCIO_NOME));
    return "index";
  }
}
