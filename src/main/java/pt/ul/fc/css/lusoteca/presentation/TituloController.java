package pt.ul.fc.css.lusoteca.presentation;

import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import pt.ul.fc.css.lusoteca.business.dto.FilmeRequestDto;
import pt.ul.fc.css.lusoteca.business.dto.JogoTabuleiroRequestDto;
import pt.ul.fc.css.lusoteca.business.dto.LivroRequestDto;
import pt.ul.fc.css.lusoteca.business.dto.TituloResponseDto;
import pt.ul.fc.css.lusoteca.business.services.TituloService;

@RestController
@RequestMapping("/api/titulos")
public class TituloController {

  private final TituloService service;

  public TituloController(TituloService service) {
    this.service = service;
  }

  /** Caso de uso D: adicionar um jogo de tabuleiro ao catálogo. */
  @PostMapping("/jogos")
  public ResponseEntity<TituloResponseDto> adicionarJogo(
      @Valid @RequestBody JogoTabuleiroRequestDto pedido) {
    return criado(service.adicionarJogo(pedido));
  }

  /** Caso de uso D: adicionar um filme ao catálogo. */
  @PostMapping("/filmes")
  public ResponseEntity<TituloResponseDto> adicionarFilme(
      @Valid @RequestBody FilmeRequestDto pedido) {
    return criado(service.adicionarFilme(pedido));
  }

  /** Caso de uso D: adicionar um livro ao catálogo. */
  @PostMapping("/livros")
  public ResponseEntity<TituloResponseDto> adicionarLivro(
      @Valid @RequestBody LivroRequestDto pedido) {
    return criado(service.adicionarLivro(pedido));
  }

  /**
   * Caso de uso F: listar os títulos do catálogo, com filtros opcionais por clube, por tipo (JOGO,
   * FILME ou LIVRO) e por disponibilidade.
   */
  @GetMapping
  public List<TituloResponseDto> listar(
      @RequestParam(required = false) Long clube,
      @RequestParam(required = false) String tipo,
      @RequestParam(defaultValue = "false") boolean disponivel) {
    return service.listar(clube, tipo, disponivel);
  }

  private ResponseEntity<TituloResponseDto> criado(TituloResponseDto titulo) {
    return ResponseEntity.created(URI.create("/api/titulos/" + titulo.id())).body(titulo);
  }
}
