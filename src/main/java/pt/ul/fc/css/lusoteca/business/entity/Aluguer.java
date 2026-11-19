package pt.ul.fc.css.lusoteca.business.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import java.time.LocalDate;
import pt.ul.fc.css.lusoteca.business.exception.BusinessRuleException;

/**
 * O aluguer de um exemplar por um sócio: começa quando o sócio levanta o exemplar e termina quando
 * o devolve. A data de devolução fica vazia enquanto o exemplar não for devolvido.
 */
@Entity
public class Aluguer {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @ManyToOne(optional = false)
  private Socio socio;

  @ManyToOne(optional = false)
  private Exemplar exemplar;

  private LocalDate dataLevantamento;

  private LocalDate dataPrevistaDevolucao;

  private LocalDate dataDevolucao;

  /** O JPA precisa de um construtor sem argumentos. */
  protected Aluguer() {}

  public Aluguer(
      Socio socio, Exemplar exemplar, LocalDate dataLevantamento, LocalDate dataPrevistaDevolucao) {
    this.socio = socio;
    this.exemplar = exemplar;
    this.dataLevantamento = dataLevantamento;
    this.dataPrevistaDevolucao = dataPrevistaDevolucao;
  }

  /**
   * Começa o aluguer de um exemplar levantado nesta data. A data prevista de devolução é calculada
   * pelo prazo da subscrição do sócio (decisão 3).
   */
  public static Aluguer levantar(Socio socio, Exemplar exemplar, LocalDate dataLevantamento) {
    LocalDate prevista = dataLevantamento.plusDays(socio.getSubscricao().getPrazoDias());
    return new Aluguer(socio, exemplar, dataLevantamento, prevista);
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

  public LocalDate getDataLevantamento() {
    return dataLevantamento;
  }

  public LocalDate getDataPrevistaDevolucao() {
    return dataPrevistaDevolucao;
  }

  public LocalDate getDataDevolucao() {
    return dataDevolucao;
  }

  /** Um aluguer está ativo enquanto o exemplar não for devolvido. */
  public boolean isAtivo() {
    return dataDevolucao == null;
  }

  /**
   * Termina o aluguer: regista a data efetiva de devolução e o exemplar volta a ficar disponível.
   * Só um aluguer ativo pode ser devolvido.
   */
  public void devolver(LocalDate data) {
    if (!isAtivo()) {
      throw new BusinessRuleException("O aluguer " + id + " já foi devolvido");
    }
    dataDevolucao = data;
    exemplar.devolver();
  }

  /**
   * Uma devolução está fora do prazo se for feita depois da data prevista. No próprio dia previsto
   * ainda está dentro do prazo. Enquanto o aluguer está ativo não está fora do prazo.
   */
  public boolean isForaDoPrazo() {
    return dataDevolucao != null && dataDevolucao.isAfter(dataPrevistaDevolucao);
  }
}
