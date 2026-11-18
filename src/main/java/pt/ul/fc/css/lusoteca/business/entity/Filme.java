package pt.ul.fc.css.lusoteca.business.entity;

import jakarta.persistence.Entity;

/** Um título do tipo filme. */
@Entity
public class Filme extends Titulo {

  private int duracao;

  private int classificacaoEtaria;

  /** O JPA precisa de um construtor sem argumentos. */
  protected Filme() {}

  public Filme(
      String nome, String editora, int anoPublicacao, int duracao, int classificacaoEtaria) {
    super(nome, editora, anoPublicacao);
    this.duracao = duracao;
    this.classificacaoEtaria = classificacaoEtaria;
  }

  public int getDuracao() {
    return duracao;
  }

  public int getClassificacaoEtaria() {
    return classificacaoEtaria;
  }
}
