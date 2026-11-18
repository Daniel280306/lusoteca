package pt.ul.fc.css.lusoteca.business.services;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pt.ul.fc.css.lusoteca.business.dto.FilmeRequestDto;
import pt.ul.fc.css.lusoteca.business.dto.JogoTabuleiroRequestDto;
import pt.ul.fc.css.lusoteca.business.dto.LivroRequestDto;
import pt.ul.fc.css.lusoteca.business.dto.TituloResponseDto;
import pt.ul.fc.css.lusoteca.business.entity.Filme;
import pt.ul.fc.css.lusoteca.business.entity.JogoTabuleiro;
import pt.ul.fc.css.lusoteca.business.entity.Livro;
import pt.ul.fc.css.lusoteca.dataaccess.TituloRepository;

/**
 * Casos de uso do catálogo. Adicionar um título não tem regras de negócio, por isso não precisa de
 * handler. Um título novo não tem exemplares (T3).
 */
@Service
public class TituloService {

  private final TituloRepository tituloRepository;

  public TituloService(TituloRepository tituloRepository) {
    this.tituloRepository = tituloRepository;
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
}
