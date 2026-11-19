package pt.ul.fc.css.lusoteca.business.services;

import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pt.ul.fc.css.lusoteca.business.dto.FilmeRequestDto;
import pt.ul.fc.css.lusoteca.business.dto.JogoTabuleiroRequestDto;
import pt.ul.fc.css.lusoteca.business.dto.LivroRequestDto;
import pt.ul.fc.css.lusoteca.business.dto.TituloResponseDto;
import pt.ul.fc.css.lusoteca.business.entity.Clube;
import pt.ul.fc.css.lusoteca.business.entity.EstadoExemplar;
import pt.ul.fc.css.lusoteca.business.entity.Exemplar;
import pt.ul.fc.css.lusoteca.business.entity.Filme;
import pt.ul.fc.css.lusoteca.business.entity.JogoTabuleiro;
import pt.ul.fc.css.lusoteca.business.entity.Livro;
import pt.ul.fc.css.lusoteca.business.entity.Titulo;
import pt.ul.fc.css.lusoteca.business.exception.NotFoundException;
import pt.ul.fc.css.lusoteca.dataaccess.ClubeRepository;
import pt.ul.fc.css.lusoteca.dataaccess.ExemplarRepository;
import pt.ul.fc.css.lusoteca.dataaccess.TituloRepository;

/**
 * Casos de uso do catálogo. Adicionar um título não tem regras de negócio, por isso não precisa de
 * handler. Um título novo não tem exemplares (T3).
 */
@Service
public class TituloService {

  private final TituloRepository tituloRepository;
  private final ExemplarRepository exemplarRepository;
  private final ClubeRepository clubeRepository;

  public TituloService(
      TituloRepository tituloRepository,
      ExemplarRepository exemplarRepository,
      ClubeRepository clubeRepository) {
    this.tituloRepository = tituloRepository;
    this.exemplarRepository = exemplarRepository;
    this.clubeRepository = clubeRepository;
  }

  /** Caso de uso D: adicionar um jogo de tabuleiro. */
  @Transactional
  public TituloResponseDto adicionarJogo(JogoTabuleiroRequestDto pedido) {
    JogoTabuleiro jogo =
        new JogoTabuleiro(
            pedido.nome(),
            pedido.editora(),
            pedido.anoPublicacao(),
            pedido.minJogadores(),
            pedido.maxJogadores(),
            pedido.duracaoMedia());
    return TituloResponseDto.from(tituloRepository.save(jogo));
  }

  /** Caso de uso D: adicionar um filme. */
  @Transactional
  public TituloResponseDto adicionarFilme(FilmeRequestDto pedido) {
    Filme filme =
        new Filme(
            pedido.nome(),
            pedido.editora(),
            pedido.anoPublicacao(),
            pedido.duracao(),
            pedido.classificacaoEtaria());
    return TituloResponseDto.from(tituloRepository.save(filme));
  }

  /** Caso de uso D: adicionar um livro. */
  @Transactional
  public TituloResponseDto adicionarLivro(LivroRequestDto pedido) {
    Livro livro =
        new Livro(
            pedido.nome(), pedido.editora(), pedido.anoPublicacao(), pedido.isbn(), pedido.autor());
    return TituloResponseDto.from(tituloRepository.save(livro));
  }

  /**
   * Caso de uso F: listar os títulos do catálogo. Os filtros são opcionais e combinam-se:
   *
   * <ul>
   *   <li>{@code clubeId}: só os títulos com pelo menos um exemplar nesse clube;
   *   <li>{@code disponivel}: só os títulos com pelo menos um exemplar {@code DISPONIVEL} (nesse
   *       clube, se for indicado). {@code false} é o mesmo que não filtrar;
   *   <li>{@code tipo}: JOGO, FILME ou LIVRO.
   * </ul>
   */
  @Transactional(readOnly = true)
  public List<TituloResponseDto> listar(Long clubeId, String tipo, boolean disponivel) {
    List<Titulo> titulos;
    if (clubeId == null && !disponivel) {
      titulos = tituloRepository.findAll();
    } else {
      // Os títulos dos exemplares encontrados, sem repetir os que têm vários exemplares.
      titulos =
          exemplares(clubeId, disponivel).stream().map(Exemplar::getTitulo).distinct().toList();
    }
    return titulos.stream()
        .map(TituloResponseDto::from)
        .filter(titulo -> tipo == null || titulo.tipo().equals(tipo))
        .toList();
  }

  /** Os exemplares que contam para os filtros do caso de uso F. */
  private List<Exemplar> exemplares(Long clubeId, boolean disponivel) {
    if (clubeId == null) {
      return exemplarRepository.findByEstado(EstadoExemplar.DISPONIVEL);
    }
    Clube clube =
        clubeRepository
            .findById(clubeId)
            .orElseThrow(() -> new NotFoundException("Não existe clube com id " + clubeId));
    if (disponivel) {
      return exemplarRepository.findByClubeAndEstado(clube, EstadoExemplar.DISPONIVEL);
    }
    return exemplarRepository.findByClube(clube);
  }
}
