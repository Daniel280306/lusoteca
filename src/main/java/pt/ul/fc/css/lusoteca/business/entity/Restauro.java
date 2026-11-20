package pt.ul.fc.css.lusoteca.business.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import java.math.BigDecimal;
import java.time.LocalDate;
import pt.ul.fc.css.lusoteca.business.exception.BusinessRuleException;

/**
 * Uma operação de restauro sobre um exemplar, registada por um funcionário. A data de fim fica
 * vazia até o exemplar sair do restauro.
 */
@Entity
public class Restauro {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @ManyToOne(optional = false)
  private Exemplar exemplar;

  @ManyToOne(optional = false)
  private Funcionario funcionario;

  private LocalDate dataInicio;

  private LocalDate dataFim;

  private String descricao;

  private BigDecimal custo;

  /** O JPA precisa de um construtor sem argumentos. */
  protected Restauro() {}

  /** Um restauro novo começa na data indicada e ainda não tem data de fim. */
  public Restauro(
      Exemplar exemplar,
      Funcionario funcionario,
      LocalDate dataInicio,
      String descricao,
      BigDecimal custo) {
    this.exemplar = exemplar;
    this.funcionario = funcionario;
    this.dataInicio = dataInicio;
    this.descricao = descricao;
    this.custo = custo;
  }

  public Long getId() {
    return id;
  }

  public Exemplar getExemplar() {
    return exemplar;
  }

  public Funcionario getFuncionario() {
    return funcionario;
  }

  public LocalDate getDataInicio() {
    return dataInicio;
  }

  public LocalDate getDataFim() {
    return dataFim;
  }

  public String getDescricao() {
    return descricao;
  }

  public BigDecimal getCusto() {
    return custo;
  }

  public boolean isTerminado() {
    return dataFim != null;
  }

  /** Termina o restauro na data indicada, quando o exemplar sai do restauro. */
  public void terminar(LocalDate data) {
    if (isTerminado()) {
      throw new BusinessRuleException("O restauro " + id + " já terminou em " + dataFim);
    }
    dataFim = data;
  }
}
