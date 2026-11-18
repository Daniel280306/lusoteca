package pt.ul.fc.css.lusoteca.business.entity;

import jakarta.persistence.Entity;

/** Um título do tipo jogo de tabuleiro. */
@Entity
public class JogoTabuleiro extends Titulo {

  private int minJogadores;

  private int maxJogadores;

  private int duracaoMedia;

  /** O JPA precisa de um construtor sem argumentos. */
  protected JogoTabuleiro() {}

  public JogoTabuleiro(
      String nome,
      String editora,
      int anoPublicacao,
      int minJogadores,
      int maxJogadores,
      int duracaoMedia) {
    super(nome, editora, anoPublicacao);
    this.minJogadores = minJogadores;
    this.maxJogadores = maxJogadores;
    this.duracaoMedia = duracaoMedia;
  }

  public int getMinJogadores() {
    return minJogadores;
  }

  public int getMaxJogadores() {
    return maxJogadores;
  }

  public int getDuracaoMedia() {
    return duracaoMedia;
  }
}
