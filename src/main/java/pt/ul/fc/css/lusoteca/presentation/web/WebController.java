package pt.ul.fc.css.lusoteca.presentation.web;

import jakarta.servlet.http.HttpSession;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import pt.ul.fc.css.lusoteca.business.dto.AluguerRequestDto;
import pt.ul.fc.css.lusoteca.business.dto.AluguerResponseDto;
import pt.ul.fc.css.lusoteca.business.dto.ClubeResponseDto;
import pt.ul.fc.css.lusoteca.business.dto.TituloResponseDto;
import pt.ul.fc.css.lusoteca.business.dto.UtilizadorResponseDto;
import pt.ul.fc.css.lusoteca.business.exception.BusinessRuleException;
import pt.ul.fc.css.lusoteca.business.exception.NotFoundException;
import pt.ul.fc.css.lusoteca.business.services.AluguerService;
import pt.ul.fc.css.lusoteca.business.services.ClubeService;
import pt.ul.fc.css.lusoteca.business.services.SessaoService;
import pt.ul.fc.css.lusoteca.business.services.TituloService;
import pt.ul.fc.css.lusoteca.business.services.UtilizadorService;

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
  private final UtilizadorService utilizadorService;
  private final TituloService tituloService;
  private final ClubeService clubeService;
  private final AluguerService aluguerService;

  public WebController(
      SessaoService sessaoService,
      UtilizadorService utilizadorService,
      TituloService tituloService,
      ClubeService clubeService,
      AluguerService aluguerService) {
    this.sessaoService = sessaoService;
    this.utilizadorService = utilizadorService;
    this.tituloService = tituloService;
    this.clubeService = clubeService;
    this.aluguerService = aluguerService;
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

  // ----------------- Detalhes do sócio (T) -----------------
  @GetMapping("/web/socio")
  public String detalhesSocio(HttpSession session, Model model) {
    Long socioId = (Long) session.getAttribute(SOCIO_ID);
    if (socioId == null) {
      return "redirect:/web/login";
    }
    model.addAttribute("socio", utilizadorService.obter(socioId));
    // O saldo vem do Pontoeiro; quem consulta é o próprio sócio (decisão 18).
    model.addAttribute("pontos", utilizadorService.pontos(socioId, socioId));
    model.addAttribute("alugueres", utilizadorService.historico(socioId));
    // O histórico só traz os ids; os nomes servem para a tabela ser legível.
    Map<Long, String> titulos =
        tituloService.listar(null, null, false).stream()
            .collect(Collectors.toMap(TituloResponseDto::id, TituloResponseDto::nome));
    Map<Long, String> clubes =
        clubeService.listar().stream()
            .collect(Collectors.toMap(ClubeResponseDto::id, ClubeResponseDto::nome));
    model.addAttribute("titulos", titulos);
    model.addAttribute("clubes", clubes);
    return "socio";
  }

  // ----------------- Levantar exemplar (R) -----------------
  @GetMapping("/web/levantar")
  public String levantarForm(HttpSession session) {
    if (session.getAttribute(SOCIO_ID) == null) {
      return "redirect:/web/login";
    }
    return "levantar";
  }

  /**
   * Levanta com a reserva ou pelo código de barras. Cada formulário da página envia só um dos dois,
   * por isso o pedido traz sempre exatamente um.
   */
  @PostMapping("/web/levantar")
  public String levantar(
      @RequestParam(value = "reservaId", required = false) Long reservaId,
      @RequestParam(value = "codigoBarras", required = false) String codigoBarras,
      HttpSession session,
      RedirectAttributes ra,
      Model model) {
    Long socioId = (Long) session.getAttribute(SOCIO_ID);
    if (socioId == null) {
      return "redirect:/web/login";
    }
    AluguerRequestDto pedido = new AluguerRequestDto(reservaId, codigoBarras);
    if (!pedido.isReservaOuCodigoBarras()) {
      model.addAttribute("error", "Indique o número da reserva ou o código de barras.");
      return "levantar";
    }
    try {
      AluguerResponseDto aluguer = aluguerService.levantar(socioId, pedido);
      ra.addFlashAttribute(
          "message",
          "Levantou o exemplar "
              + aluguer.codigoBarras()
              + ". Devolva-o até "
              + aluguer.dataPrevistaDevolucao()
              + ".");
      return "redirect:/web/socio";
    } catch (NotFoundException | BusinessRuleException ex) {
      model.addAttribute("error", ex.getMessage());
      return "levantar";
    } catch (OptimisticLockingFailureException ex) {
      model.addAttribute("error", "O exemplar foi alterado por outro pedido. Tente novamente.");
      return "levantar";
    }
  }

  // ----------------- Devolver exemplar (S) -----------------
  /** Volta sempre aos detalhes do sócio, que mostram o saldo e o escalão atualizados (UC V). */
  @PostMapping("/web/alugueres/{id}/devolucao")
  public String devolver(
      @PathVariable("id") Long aluguerId, HttpSession session, RedirectAttributes ra) {
    Long socioId = (Long) session.getAttribute(SOCIO_ID);
    if (socioId == null) {
      return "redirect:/web/login";
    }
    try {
      AluguerResponseDto aluguer = aluguerService.devolver(socioId, aluguerId);
      ra.addFlashAttribute(
          "message",
          "Devolveu o exemplar "
              + aluguer.codigoBarras()
              + (aluguer.foraDoPrazo() ? " fora do prazo." : " dentro do prazo."));
    } catch (NotFoundException | BusinessRuleException ex) {
      ra.addFlashAttribute("error", ex.getMessage());
    } catch (OptimisticLockingFailureException ex) {
      ra.addFlashAttribute("error", "O aluguer foi alterado por outro pedido. Tente novamente.");
    }
    return "redirect:/web/socio";
  }

  // ----------------- Listar clubes (N) -----------------
  @GetMapping("/web/clubes")
  public String clubes(HttpSession session, Model model) {
    if (session.getAttribute(SOCIO_ID) == null) {
      return "redirect:/web/login";
    }
    model.addAttribute("clubes", clubeService.listar());
    return "clubes";
  }

  // ----------------- Catálogo disponível de um clube (O) -----------------
  @GetMapping("/web/clubes/{id}/catalogo")
  public String catalogo(
      @PathVariable("id") Long id, HttpSession session, RedirectAttributes ra, Model model) {
    if (session.getAttribute(SOCIO_ID) == null) {
      return "redirect:/web/login";
    }
    try {
      model.addAttribute("clube", clubeService.obter(id));
      // Só os títulos com pelo menos um exemplar DISPONIVEL neste clube.
      model.addAttribute("titulos", tituloService.listar(id, null, true));
      return "catalogo";
    } catch (NotFoundException ex) {
      ra.addFlashAttribute("error", ex.getMessage());
      return "redirect:/web/clubes";
    }
  }
}
