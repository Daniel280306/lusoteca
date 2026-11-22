package pt.ul.fc.css.lusoteca.business.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;

/**
 * Um utilizador da LusoTeca (um sócio ou um funcionário), com nome e e-mail. Todos os utilizadores
 * ficam numa só tabela, com uma coluna que indica o tipo de cada linha (decisão 2).
 */
@Entity
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
public abstract class Utilizador {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  private String nome;

  @Column(unique = true)
  private String email;

  /** O JPA precisa de um construtor sem argumentos. */
  protected Utilizador() {}

  protected Utilizador(String nome, String email) {
    this.nome = nome;
    this.email = email;
  }

  public Long getId() {
    return id;
  }

  public String getNome() {
    return nome;
  }

  public String getEmail() {
    return email;
  }
}
