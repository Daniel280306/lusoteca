package pt.ul.fc.css.lusoteca.javafx.controller;

import javafx.beans.binding.Bindings;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.input.MouseButton;
import pt.ul.fc.css.lusoteca.javafx.Navegacao;
import pt.ul.fc.css.lusoteca.javafx.api.ApiException;
import pt.ul.fc.css.lusoteca.javafx.model.DataModel;
import pt.ul.fc.css.lusoteca.javafx.model.Utilizador;

/** Ecrã da lista de utilizadores (caso de uso K). */
public class UtilizadoresController implements Controlador {

  private static final String TODOS = "Todos";
  private static final String SOCIOS = "Sócios";
  private static final String FUNCIONARIOS = "Funcionários";

  @FXML private ComboBox<String> filtroTipo;
  @FXML private TextField pesquisa;
  @FXML private Label contagem;
  @FXML private TableView<Utilizador> tabela;
  @FXML private TableColumn<Utilizador, String> colunaNome;
  @FXML private TableColumn<Utilizador, String> colunaEmail;
  @FXML private TableColumn<Utilizador, String> colunaTipo;
  @FXML private TableColumn<Utilizador, String> colunaInfo;
  @FXML private Button verDetalhes;

  private DataModel model;
  private Navegacao navegacao;
  private FilteredList<Utilizador> filtrados;

  @Override
  public void init(DataModel model, Navegacao navegacao) {
    this.model = model;
    this.navegacao = navegacao;
    colunaNome.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().nome()));
    colunaEmail.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().email()));
    colunaTipo.setCellValueFactory(c -> new ReadOnlyStringWrapper(textoDoTipo(c.getValue())));
    colunaInfo.setCellValueFactory(c -> new ReadOnlyStringWrapper(subscricaoOuClube(c.getValue())));

    // A tabela mostra uma vista filtrada da lista do modelo: a lista do modelo fica com todos os
    // utilizadores, e o filtro só decide quais aparecem.
    filtrados = new FilteredList<>(model.getUtilizadores());
    tabela.setItems(filtrados);
    verDetalhes.disableProperty().bind(tabela.getSelectionModel().selectedItemProperty().isNull());
    tabela.setOnMouseClicked(
        e -> {
          if (e.getButton() == MouseButton.PRIMARY && e.getClickCount() == 2) {
            verDetalhes();
          }
        });

    filtroTipo.getItems().setAll(TODOS, SOCIOS, FUNCIONARIOS);
    filtroTipo.setValue(TODOS);
    // Sempre que o tipo ou o texto da pesquisa mudam, o filtro é recalculado.
    filtroTipo.valueProperty().addListener((obs, antes, agora) -> aplicarFiltro());
    pesquisa.textProperty().addListener((obs, antes, agora) -> aplicarFiltro());
    contagem.textProperty().bind(Bindings.size(filtrados).asString("%d utilizador(es)"));

    atualizar();
  }

  @FXML
  private void atualizar() {
    try {
      model.carregarUtilizadores();
    } catch (ApiException e) {
      Alertas.erro(e.getMessage());
    }
  }

  private void aplicarFiltro() {
    String tipo = filtroTipo.getValue();
    String texto = pesquisa.getText().strip().toLowerCase();
    filtrados.setPredicate(
        u ->
            (TODOS.equals(tipo)
                    || (SOCIOS.equals(tipo) && "SOCIO".equals(u.tipo()))
                    || (FUNCIONARIOS.equals(tipo) && "FUNCIONARIO".equals(u.tipo())))
                && (texto.isEmpty()
                    || u.nome().toLowerCase().contains(texto)
                    || u.email().toLowerCase().contains(texto)));
  }

  private static String textoDoTipo(Utilizador u) {
    return "SOCIO".equals(u.tipo()) ? "Sócio" : "Funcionário";
  }

  /** Nos sócios mostra a subscrição; nos funcionários, o clube onde trabalham. */
  private static String subscricaoOuClube(Utilizador u) {
    return "SOCIO".equals(u.tipo()) ? u.subscricao() : u.clube();
  }

  /** Caso de uso L: abre os detalhes do utilizador selecionado. */
  @FXML
  private void verDetalhes() {
    Utilizador selecionado = tabela.getSelectionModel().getSelectedItem();
    if (selecionado == null) {
      return;
    }
    try {
      model.abrirUtilizador(selecionado.id());
      navegacao.mostrarNoCentro("UtilizadorDetalhe.fxml");
    } catch (ApiException e) {
      Alertas.erro(e.getMessage());
    }
  }
}
