package pt.ul.fc.css.lusoteca.business.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;

/**
 * Uma obra do catálogo (um jogo de tabuleiro, um filme ou um livro). Todos os títulos ficam numa só
 * tabela, com uma coluna que indica o tipo de cada linha (decisão 2).
 */
@Entity
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
public abstract class Titulo {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  private String nome;

  private String editora;

  private int anoPublicacao;

  /** O JPA precisa de um construtor sem argumentos. */
  protected Titulo() {}

  protected Titulo(String nome, String editora, int anoPublicacao) {
    this.nome = nome;
    this.editora = editora;
    this.anoPublicacao = anoPublicacao;
  }

  public Long getId() {
    return id;
  }

  public String getNome() {
    return nome;
  }

  public String getEditora() {
    return editora;
  }

  public int getAnoPublicacao() {
    return anoPublicacao;
  }
}
