package pt.ul.fc.css.lusoteca.business.dto;

import pt.ul.fc.css.lusoteca.business.entity.Filme;
import pt.ul.fc.css.lusoteca.business.entity.JogoTabuleiro;
import pt.ul.fc.css.lusoteca.business.entity.Livro;
import pt.ul.fc.css.lusoteca.business.entity.Titulo;

/**
 * Um título do catálogo. O {@code tipo} é JOGO, FILME ou LIVRO, e os campos que não são desse tipo
 * ficam a {@code null}.
 */
public record TituloResponseDto(
    Long id,
    String tipo,
    String nome,
    String editora,
    int anoPublicacao,
    Integer minJogadores,
    Integer maxJogadores,
    Integer duracaoMedia,
    Integer duracao,
    Integer classificacaoEtaria,
    String isbn,
    String autor) {

  public static TituloResponseDto from(Titulo titulo) {
    if (titulo instanceof JogoTabuleiro jogo) {
      return new TituloResponseDto(
          jogo.getId(),
          "JOGO",
          jogo.getNome(),
          jogo.getEditora(),
          jogo.getAnoPublicacao(),
          jogo.getMinJogadores(),
          jogo.getMaxJogadores(),
          jogo.getDuracaoMedia(),
          null,
          null,
          null,
          null);
    }
    if (titulo instanceof Filme filme) {
      return new TituloResponseDto(
          filme.getId(),
          "FILME",
          filme.getNome(),
          filme.getEditora(),
          filme.getAnoPublicacao(),
          null,
          null,
          null,
          filme.getDuracao(),
          filme.getClassificacaoEtaria(),
          null,
          null);
    }
    Livro livro = (Livro) titulo;
    return new TituloResponseDto(
        livro.getId(),
        "LIVRO",
        livro.getNome(),
        livro.getEditora(),
        livro.getAnoPublicacao(),
        null,
        null,
        null,
        null,
        null,
        livro.getIsbn(),
        livro.getAutor());
  }
}
