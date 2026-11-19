package pt.ul.fc.css.lusoteca.business.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Version;
import pt.ul.fc.css.lusoteca.business.exception.BusinessRuleException;

/**
 * Uma cópia física de um título, num clube, identificada pelo código de barras. É o exemplar que se
 * reserva, aluga e restaura. As mudanças de estado são métodos desta classe (decisão 4), e o
 * {@code @Version} impede que duas operações concorrentes alterem o mesmo exemplar (decisão 7).
 */
@Entity
public class Exemplar {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Version private Long version;

  @Column(unique = true)
  private String codigoBarras;

  @Enumerated(EnumType.STRING)
  private EstadoExemplar estado;

  @ManyToOne(optional = false)
  private Titulo titulo;

  @ManyToOne(optional = false)
  private Clube clube;

  /** O JPA precisa de um construtor sem argumentos. */
  protected Exemplar() {}

  /** Um exemplar novo começa disponível no clube a que pertence. */
  public Exemplar(String codigoBarras, Titulo titulo, Clube clube) {
    this.codigoBarras = codigoBarras;
    this.titulo = titulo;
    this.clube = clube;
    this.estado = EstadoExemplar.DISPONIVEL;
  }

  public Long getId() {
    return id;
  }

  public String getCodigoBarras() {
    return codigoBarras;
  }

  public EstadoExemplar getEstado() {
    return estado;
  }

  public Titulo getTitulo() {
    return titulo;
  }

  public Clube getClube() {
    return clube;
  }

  public boolean isDisponivel() {
    return estado == EstadoExemplar.DISPONIVEL;
  }

  /** Retém o exemplar para uma reserva. Só um exemplar disponível pode ser reservado. */
  public void reservar() {
    if (!isDisponivel()) {
      throw new BusinessRuleException(
          "O exemplar " + codigoBarras + " não está disponível (está " + estado + ")");
    }
    estado = EstadoExemplar.RESERVADO;
  }

  /** Liberta o exemplar retido por uma reserva cancelada, que volta a ficar disponível. */
  public void libertarReserva() {
    if (estado != EstadoExemplar.RESERVADO) {
      throw new BusinessRuleException(
          "O exemplar " + codigoBarras + " não está reservado (está " + estado + ")");
    }
    estado = EstadoExemplar.DISPONIVEL;
  }

  /**
   * Levanta o exemplar sem reserva: só um exemplar disponível pode ser alugado. Um exemplar em
   * restauro, alugado, reservado ou perdido é recusado.
   */
  public void alugar() {
    if (!isDisponivel()) {
      throw new BusinessRuleException(
          "O exemplar " + codigoBarras + " não está disponível (está " + estado + ")");
    }
    estado = EstadoExemplar.ALUGADO;
  }

  /** Levanta o exemplar retido por uma reserva, que passa de reservado a alugado. */
  public void alugarReservado() {
    if (estado != EstadoExemplar.RESERVADO) {
      throw new BusinessRuleException(
          "O exemplar " + codigoBarras + " não está reservado (está " + estado + ")");
    }
    estado = EstadoExemplar.ALUGADO;
  }

  /** Recebe o exemplar devolvido, que volta a ficar disponível no clube. */
  public void devolver() {
    if (estado != EstadoExemplar.ALUGADO) {
      throw new BusinessRuleException(
          "O exemplar " + codigoBarras + " não está alugado (está " + estado + ")");
    }
    estado = EstadoExemplar.DISPONIVEL;
  }

  /** Envia o exemplar para restauro. Só um exemplar disponível pode entrar em restauro. */
  public void entrarEmRestauro() {
    if (!isDisponivel()) {
      throw new BusinessRuleException(
          "O exemplar " + codigoBarras + " não está disponível (está " + estado + ")");
    }
    estado = EstadoExemplar.EM_RESTAURO;
  }
}
