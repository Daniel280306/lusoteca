package pt.ul.fc.css.lusoteca.business.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

/**
 * Um tipo de subscrição (BASE, PLUS...): quantos alugueres um sócio pode ter em simultâneo e o
 * prazo de devolução em dias. Os tipos e os seus valores são dados, não código (decisão 3).
 */
@Entity
public class Subscricao {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  private String nome;

  private int maxAlugueres;

  private int prazoDias;

  /** O JPA precisa de um construtor sem argumentos. */
  protected Subscricao() {}

  public Subscricao(String nome, int maxAlugueres, int prazoDias) {
    this.nome = nome;
    this.maxAlugueres = maxAlugueres;
    this.prazoDias = prazoDias;
  }

  public Long getId() {
    return id;
  }

  public String getNome() {
    return nome;
  }

  public int getMaxAlugueres() {
    return maxAlugueres;
  }

  public int getPrazoDias() {
    return prazoDias;
  }
}
