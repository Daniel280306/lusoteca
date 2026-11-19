package pt.ul.fc.css.lusoteca.business.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import pt.ul.fc.css.lusoteca.business.exception.BusinessRuleException;

/**
 * Uma reserva de um título num clube, feita por um sócio. Guarda o exemplar que ficou retido, que
 * já sabe o seu título e o seu clube (decisão 5). Cancelar não apaga a reserva (decisão 6).
 */
@Entity
public class Reserva {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @ManyToOne(optional = false)
  private Socio socio;

  @ManyToOne(optional = false)
  private Exemplar exemplar;

  @Enumerated(EnumType.STRING)
  private EstadoReserva estado;

  /** O JPA precisa de um construtor sem argumentos. */
  protected Reserva() {}

  /** Uma reserva nova começa ativa, com o exemplar retido. */
  public Reserva(Socio socio, Exemplar exemplar) {
    this.socio = socio;
    this.exemplar = exemplar;
    this.estado = EstadoReserva.ATIVA;
  }

  public Long getId() {
    return id;
  }

  public Socio getSocio() {
    return socio;
  }

  public Exemplar getExemplar() {
    return exemplar;
  }

  public EstadoReserva getEstado() {
    return estado;
  }

  public boolean isAtiva() {
    return estado == EstadoReserva.ATIVA;
  }

  /**
   * Cancela a reserva e liberta o exemplar retido. Só uma reserva ativa pode ser cancelada, e a
   * reserva não é apagada (decisão 6).
   */
  public void cancelar() {
    if (!isAtiva()) {
      throw new BusinessRuleException("A reserva " + id + " não está ativa (está " + estado + ")");
    }
    estado = EstadoReserva.CANCELADA;
    exemplar.libertarReserva();
  }

  /**
   * Conclui a reserva quando o sócio levanta o exemplar retido, que passa a alugado. Só uma reserva
   * ativa pode ser concluída.
   */
  public void concluir() {
    if (!isAtiva()) {
      throw new BusinessRuleException("A reserva " + id + " não está ativa (está " + estado + ")");
    }
    estado = EstadoReserva.CONCLUIDA;
    exemplar.alugarReservado();
  }
}
