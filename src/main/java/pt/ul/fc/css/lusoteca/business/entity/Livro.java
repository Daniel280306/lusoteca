package pt.ul.fc.css.lusoteca.business.entity;

import jakarta.persistence.Entity;

/** Um título do tipo livro. */
@Entity
public class Livro extends Titulo {

  private String isbn;

  private String autor;

  /** O JPA precisa de um construtor sem argumentos. */
  protected Livro() {}

  public Livro(String nome, String editora, int anoPublicacao, String isbn, String autor) {
    super(nome, editora, anoPublicacao);
    this.isbn = isbn;
    this.autor = autor;
  }

  public String getIsbn() {
    return isbn;
  }

  public String getAutor() {
    return autor;
  }
}
