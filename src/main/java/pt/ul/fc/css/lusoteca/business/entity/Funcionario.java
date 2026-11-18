package pt.ul.fc.css.lusoteca.business.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.ManyToOne;

/** Um funcionário, afeto a um clube. É quem regista os restauros. */
@Entity
public class Funcionario extends Utilizador {

  @ManyToOne private Clube clube;

  /** O JPA precisa de um construtor sem argumentos. */
  protected Funcionario() {}

  public Funcionario(String nome, String email, Clube clube) {
    super(nome, email);
    this.clube = clube;
  }

  public Clube getClube() {
    return clube;
  }
}
