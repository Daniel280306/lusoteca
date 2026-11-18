package pt.ul.fc.css.lusoteca.business.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.ManyToOne;

/**
 * Um sócio. A sua subscrição define quantos alugueres pode ter em simultâneo e o prazo de devolução
 * (decisão 3).
 */
@Entity
public class Socio extends Utilizador {

  @ManyToOne private Subscricao subscricao;

  /** O JPA precisa de um construtor sem argumentos. */
  protected Socio() {}

  public Socio(String nome, String email, Subscricao subscricao) {
    super(nome, email);
    this.subscricao = subscricao;
  }

  public Subscricao getSubscricao() {
    return subscricao;
  }
}
