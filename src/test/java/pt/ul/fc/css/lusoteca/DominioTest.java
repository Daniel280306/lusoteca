package pt.ul.fc.css.lusoteca;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import pt.ul.fc.css.lusoteca.business.entity.Aluguer;
import pt.ul.fc.css.lusoteca.business.entity.Clube;
import pt.ul.fc.css.lusoteca.business.entity.EstadoExemplar;
import pt.ul.fc.css.lusoteca.business.entity.EstadoReserva;
import pt.ul.fc.css.lusoteca.business.entity.Exemplar;
import pt.ul.fc.css.lusoteca.business.entity.Livro;
import pt.ul.fc.css.lusoteca.business.entity.Reserva;
import pt.ul.fc.css.lusoteca.business.entity.Socio;
import pt.ul.fc.css.lusoteca.business.entity.Subscricao;
import pt.ul.fc.css.lusoteca.business.exception.BusinessRuleException;

/**
 * Testes unitários do modelo de domínio: as regras que estão nas próprias entidades, sem Spring nem
 * base de dados. Os testes de integração (os outros ficheiros) verificam os mesmos casos através da
 * API.
 */
class DominioTest {

  private final Clube clube = new Clube("Clube", "Rua A", 38.7, -9.1, "10h-20h");
  private final Livro livro = new Livro("Os Maias", "Porto Editora", 1888, "isbn", "Eça");
  private final Socio socio = new Socio("Sócio", "socio@exemplo.pt", new Subscricao("BASE", 2, 14));

  private Exemplar novoExemplar() {
    return new Exemplar("X1", livro, clube);
  }

  // ---------- Exemplar ----------

  @Test
  void exemplarNovoEstaDisponivel() {
    assertEquals(EstadoExemplar.DISPONIVEL, novoExemplar().getEstado());
  }

  @Test
  void exemplarEmRestauroNaoPodeSerReservadoNemAlugado() {
    Exemplar exemplar = novoExemplar();
    exemplar.entrarEmRestauro();

    assertThrows(BusinessRuleException.class, exemplar::reservar);
    assertThrows(BusinessRuleException.class, exemplar::alugar);
    assertEquals(EstadoExemplar.EM_RESTAURO, exemplar.getEstado());
  }

  @Test
  void soUmExemplarDisponivelEntraEmRestauro() {
    Exemplar exemplar = novoExemplar();
    exemplar.alugar();

    assertThrows(BusinessRuleException.class, exemplar::entrarEmRestauro);
    assertEquals(EstadoExemplar.ALUGADO, exemplar.getEstado());
  }

  @Test
  void exemplarReservadoNaoSeAlugaPeloCodigoDeBarrasSoPelaReserva() {
    Exemplar exemplar = novoExemplar();
    exemplar.reservar();

    assertThrows(BusinessRuleException.class, exemplar::alugar);
    exemplar.alugarReservado();
    assertEquals(EstadoExemplar.ALUGADO, exemplar.getEstado());
  }

  @Test
  void exemplarDisponivelNaoSeAlugaComoSeEstivesseReservado() {
    Exemplar exemplar = novoExemplar();

    assertThrows(BusinessRuleException.class, exemplar::alugarReservado);
    assertEquals(EstadoExemplar.DISPONIVEL, exemplar.getEstado());
  }

  @Test
  void mudancasDeEstadoAMaoSoAsPermitidas() {
    Exemplar exemplar = novoExemplar();
    // os estados dos outros casos de uso não se põem à mão
    assertThrows(BusinessRuleException.class, () -> exemplar.alterarEstado(EstadoExemplar.ALUGADO));
    assertThrows(
        BusinessRuleException.class, () -> exemplar.alterarEstado(EstadoExemplar.RESERVADO));
    assertThrows(
        BusinessRuleException.class, () -> exemplar.alterarEstado(EstadoExemplar.EM_RESTAURO));

    // disponível -> perdido -> encontrado
    exemplar.alterarEstado(EstadoExemplar.PERDIDO);
    assertEquals(EstadoExemplar.PERDIDO, exemplar.getEstado());
    exemplar.alterarEstado(EstadoExemplar.DISPONIVEL);
    assertEquals(EstadoExemplar.DISPONIVEL, exemplar.getEstado());

    // um exemplar alugado não se dá como perdido à mão
    exemplar.alugar();
    assertThrows(BusinessRuleException.class, () -> exemplar.alterarEstado(EstadoExemplar.PERDIDO));
    assertEquals(EstadoExemplar.ALUGADO, exemplar.getEstado());
  }

  @Test
  void sairDoRestauroVoltaADisponivel() {
    Exemplar exemplar = novoExemplar();
    exemplar.entrarEmRestauro();

    exemplar.alterarEstado(EstadoExemplar.DISPONIVEL);

    assertEquals(EstadoExemplar.DISPONIVEL, exemplar.getEstado());
  }

  // ---------- Reserva ----------

  @Test
  void cancelarReservaLibertaOExemplarESoUmaVez() {
    Exemplar exemplar = novoExemplar();
    exemplar.reservar();
    Reserva reserva = new Reserva(socio, exemplar);

    reserva.cancelar();

    assertEquals(EstadoReserva.CANCELADA, reserva.getEstado());
    assertEquals(EstadoExemplar.DISPONIVEL, exemplar.getEstado());
    assertThrows(BusinessRuleException.class, reserva::cancelar);
    assertThrows(BusinessRuleException.class, reserva::concluir);
  }

  @Test
  void concluirReservaPassaOExemplarRetidoAAlugado() {
    Exemplar exemplar = novoExemplar();
    exemplar.reservar();
    Reserva reserva = new Reserva(socio, exemplar);

    reserva.concluir();

    assertEquals(EstadoReserva.CONCLUIDA, reserva.getEstado());
    assertEquals(EstadoExemplar.ALUGADO, exemplar.getEstado());
    assertThrows(BusinessRuleException.class, reserva::cancelar);
  }

  // ---------- Aluguer ----------

  @Test
  void dataPrevistaEADoLevantamentoMaisOPrazoDaSubscricao() {
    LocalDate dia = LocalDate.of(2026, 11, 1);
    Socio plus = new Socio("Plus", "plus@exemplo.pt", new Subscricao("PLUS", 5, 21));

    assertEquals(
        dia.plusDays(14), Aluguer.levantar(socio, novoExemplar(), dia).getDataPrevistaDevolucao());
    assertEquals(
        dia.plusDays(21), Aluguer.levantar(plus, novoExemplar(), dia).getDataPrevistaDevolucao());
  }

  @Test
  void devolverLibertaOExemplarESoUmaVez() {
    Exemplar exemplar = novoExemplar();
    exemplar.alugar();
    Aluguer aluguer = Aluguer.levantar(socio, exemplar, LocalDate.of(2026, 11, 1));
    assertTrue(aluguer.isAtivo());

    aluguer.devolver(LocalDate.of(2026, 11, 5));

    assertFalse(aluguer.isAtivo());
    assertEquals(LocalDate.of(2026, 11, 5), aluguer.getDataDevolucao());
    assertEquals(EstadoExemplar.DISPONIVEL, exemplar.getEstado());
    assertThrows(BusinessRuleException.class, () -> aluguer.devolver(LocalDate.of(2026, 11, 6)));
  }

  @Test
  void noDiaPrevistoAindaEstaDentroDoPrazoNoDiaSeguinteJaNao() {
    LocalDate dia = LocalDate.of(2026, 11, 1); // prevista: 15/11
    Exemplar noPrazo = novoExemplar();
    noPrazo.alugar();
    Aluguer dentro = Aluguer.levantar(socio, noPrazo, dia);
    Exemplar atrasado = novoExemplar();
    atrasado.alugar();
    Aluguer fora = Aluguer.levantar(socio, atrasado, dia);

    assertFalse(dentro.isForaDoPrazo()); // enquanto está ativo não está fora do prazo
    dentro.devolver(LocalDate.of(2026, 11, 15));
    fora.devolver(LocalDate.of(2026, 11, 16));

    assertFalse(dentro.isForaDoPrazo());
    assertTrue(fora.isForaDoPrazo());
  }
}
