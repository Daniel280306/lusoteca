package pt.ul.fc.css.lusoteca.business.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import java.time.LocalDate;

/**
 * Um pedido ao Pontoeiro que ainda tem de ser enviado (padrão outbox, decisão 15). É gravado na
 * mesma transação do caso de uso que o origina (a devolução ou o registo do sócio), por isso nunca
 * se perde, mesmo que o Pontoeiro esteja desligado. Guarda tudo o que o pedido precisa, para poder
 * ser enviado mais tarde sem voltar a ler outras tabelas.
 */
@Entity
public class PedidoPontoeiro {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Enumerated(EnumType.STRING)
  private TipoPedidoPontoeiro tipo;

  private String email;

  /** Só no registo de um membro. */
  private String nome;

  /** Os campos seguintes só na atribuição de pontos. */
  private Integer pontos;

  private LocalDate dataValidade;

  private String motivo;

  /** A referência externa, que torna a atribuição idempotente no Pontoeiro (decisão 14). */
  private String referencia;

  private boolean enviado;

  /** O JPA precisa de um construtor sem argumentos. */
  protected PedidoPontoeiro() {}

  /** Pedido para registar o sócio como membro do Pontoeiro (decisão 16). */
  public static PedidoPontoeiro registarMembro(String email, String nome) {
    PedidoPontoeiro pedido = new PedidoPontoeiro();
    pedido.tipo = TipoPedidoPontoeiro.REGISTAR_MEMBRO;
    pedido.email = email;
    pedido.nome = nome;
    return pedido;
  }

  /**
   * Pedido para atribuir os pontos de um evento. Os pontos e a validade vêm da regra do evento: a
   * LusoTeca só os copia e não os calcula (decisão 17). A validade conta a partir do dia do evento.
   */
  public static PedidoPontoeiro atribuirPontos(
      String email, RegraPontos regra, LocalDate dia, String referencia) {
    PedidoPontoeiro pedido = new PedidoPontoeiro();
    pedido.tipo = TipoPedidoPontoeiro.ATRIBUIR_PONTOS;
    pedido.email = email;
    pedido.pontos = regra.getPontos();
    pedido.dataValidade = dia.plusMonths(regra.getMesesValidade());
    pedido.motivo = regra.getEvento();
    pedido.referencia = referencia;
    return pedido;
  }

  /** O Pontoeiro confirmou o pedido: não volta a ser enviado. */
  public void marcarEnviado() {
    enviado = true;
  }

  public Long getId() {
    return id;
  }

  public TipoPedidoPontoeiro getTipo() {
    return tipo;
  }

  public String getEmail() {
    return email;
  }

  public String getNome() {
    return nome;
  }

  public Integer getPontos() {
    return pontos;
  }

  public LocalDate getDataValidade() {
    return dataValidade;
  }

  public String getMotivo() {
    return motivo;
  }

  public String getReferencia() {
    return referencia;
  }

  public boolean isEnviado() {
    return enviado;
  }
}
