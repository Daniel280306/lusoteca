package pt.ul.fc.css.lusoteca.business.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

/**
 * Quantos pontos dá um evento (por exemplo, uma devolução dentro do prazo) e durante quantos meses
 * são válidos. Os valores são dados, não código: mudá-los ou acrescentar um evento novo não mexe na
 * lógica (decisão 17).
 */
@Entity
public class RegraPontos {

  /** O evento das devoluções dentro do prazo, o único que dá pontos nesta fase. */
  public static final String DEVOLUCAO_NO_PRAZO = "DEVOLUCAO_NO_PRAZO";

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(unique = true)
  private String evento;

  private int pontos;

  private int mesesValidade;

  /** O JPA precisa de um construtor sem argumentos. */
  protected RegraPontos() {}

  public RegraPontos(String evento, int pontos, int mesesValidade) {
    this.evento = evento;
    this.pontos = pontos;
    this.mesesValidade = mesesValidade;
  }

  public Long getId() {
    return id;
  }

  public String getEvento() {
    return evento;
  }

  public int getPontos() {
    return pontos;
  }

  public int getMesesValidade() {
    return mesesValidade;
  }
}
