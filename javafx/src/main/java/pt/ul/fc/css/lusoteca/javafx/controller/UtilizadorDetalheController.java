package pt.ul.fc.css.lusoteca.javafx.controller;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.function.Function;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.VBox;
import pt.ul.fc.css.lusoteca.javafx.Navegacao;
import pt.ul.fc.css.lusoteca.javafx.model.Aluguer;
import pt.ul.fc.css.lusoteca.javafx.model.DataModel;
import pt.ul.fc.css.lusoteca.javafx.model.Pontos;
import pt.ul.fc.css.lusoteca.javafx.model.Utilizador;

/**
 * Ecrã dos detalhes de um utilizador (caso de uso L): os dados e, nos sócios, o histórico de
 * alugueres, incluindo os já devolvidos.
 */
public class UtilizadorDetalheController implements Controlador {

  private static final DateTimeFormatter DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

  @FXML private Label nome;
  @FXML private Label email;
  @FXML private Label tipo;
  @FXML private Label infoEtiqueta;
  @FXML private Label info;
  @FXML private Label pontosEtiqueta;
  @FXML private Label pontos;
  @FXML private VBox seccaoHistorico;
  @FXML private Label resumo;
  @FXML private TableView<Aluguer> tabela;
  @FXML private TableColumn<Aluguer, String> colunaTitulo;
  @FXML private TableColumn<Aluguer, String> colunaClube;
  @FXML private TableColumn<Aluguer, String> colunaCodigo;
  @FXML private TableColumn<Aluguer, String> colunaLevantamento;
  @FXML private TableColumn<Aluguer, String> colunaPrevista;
  @FXML private TableColumn<Aluguer, String> colunaDevolucao;
  @FXML private TableColumn<Aluguer, String> colunaSituacao;

  private Navegacao navegacao;

  @Override
  public void init(DataModel model, Navegacao navegacao) {
    this.navegacao = navegacao;
    Utilizador u = model.getUtilizadorAtual();
    nome.setText(u.nome());
    email.setText(u.email());
    boolean socio = "SOCIO".equals(u.tipo());
    tipo.setText(socio ? "Sócio" : "Funcionário");
    infoEtiqueta.setText(socio ? "Subscrição" : "Clube");
    info.setText(socio ? u.subscricao() : u.clube());

    // Os funcionários não alugam, por isso não têm histórico: a secção fica escondida e não ocupa
    // espaço (managed = false).
    seccaoHistorico.setVisible(socio);
    seccaoHistorico.setManaged(socio);
    // A linha dos pontos só existe nos sócios.
    pontosEtiqueta.setVisible(socio);
    pontosEtiqueta.setManaged(socio);
    pontos.setVisible(socio);
    pontos.setManaged(socio);
    if (!socio) {
      return;
    }
    // Se o Pontoeiro estiver desligado, a LusoTeca responde na mesma, com disponivel = false.
    Pontos p = model.getPontosAtual();
    pontos.setText(
        p.disponivel() ? p.saldo() + " pontos · escalão " + p.escalao() : "Saldo indisponível");

    resumo.setText("Histórico de alugueres (" + model.getHistoricoAtual().size() + ")");
    coluna(colunaTitulo, a -> model.nomeDoTitulo(a.tituloId()));
    coluna(colunaClube, a -> model.nomeDoClube(a.clubeId()));
    coluna(colunaCodigo, Aluguer::codigoBarras);
    coluna(colunaLevantamento, a -> data(a.dataLevantamento()));
    coluna(colunaPrevista, a -> data(a.dataPrevistaDevolucao()));
    coluna(colunaDevolucao, a -> data(a.dataDevolucao()));
    coluna(colunaSituacao, UtilizadorDetalheController::situacao);
    tabela.setItems(FXCollections.observableArrayList(model.getHistoricoAtual()));
  }

  /** Liga uma coluna a uma função que tira o texto de cada aluguer. */
  private static void coluna(TableColumn<Aluguer, String> coluna, Function<Aluguer, String> valor) {
    coluna.setCellValueFactory(c -> new ReadOnlyStringWrapper(valor.apply(c.getValue())));
  }

  private static String data(LocalDate data) {
    return data == null ? "—" : data.format(DATA);
  }

  /**
   * Resume o estado do aluguer. Um aluguer por devolver cuja data prevista já passou aparece "Em
   * atraso"; os devolvidos dizem se foram dentro ou fora do prazo (o backend é que decide isto, no
   * campo foraDoPrazo).
   */
  private static String situacao(Aluguer a) {
    if (a.isDevolvido()) {
      return a.foraDoPrazo() ? "Devolvido fora do prazo" : "Devolvido no prazo";
    }
    return LocalDate.now().isAfter(a.dataPrevistaDevolucao()) ? "Em atraso" : "A decorrer";
  }

  @FXML
  private void voltar() {
    navegacao.mostrarNoCentro("Utilizadores.fxml");
  }
}
