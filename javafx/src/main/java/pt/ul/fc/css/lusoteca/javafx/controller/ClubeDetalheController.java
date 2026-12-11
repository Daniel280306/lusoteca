package pt.ul.fc.css.lusoteca.javafx.controller;

import java.util.Locale;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import pt.ul.fc.css.lusoteca.javafx.Navegacao;
import pt.ul.fc.css.lusoteca.javafx.model.ClubeDetalhe;
import pt.ul.fc.css.lusoteca.javafx.model.DataModel;
import pt.ul.fc.css.lusoteca.javafx.model.Exemplar;

/** Ecrã dos detalhes de um clube (caso de uso D): os dados e os exemplares com o seu estado. */
public class ClubeDetalheController implements Controlador {

  @FXML private Label nome;
  @FXML private Label morada;
  @FXML private Label horario;
  @FXML private Label localizacao;
  @FXML private Label resumo;
  @FXML private TableView<Exemplar> tabela;
  @FXML private TableColumn<Exemplar, String> colunaCodigo;
  @FXML private TableColumn<Exemplar, String> colunaTitulo;
  @FXML private TableColumn<Exemplar, String> colunaEstado;

  private Navegacao navegacao;

  @Override
  public void init(DataModel model, Navegacao navegacao) {
    this.navegacao = navegacao;
    // O clube já foi pedido à API pelo ecrã da lista; aqui só se mostra.
    ClubeDetalhe clube = model.getClubeAtual();
    nome.setText(clube.nome());
    morada.setText(clube.morada());
    horario.setText(clube.horario());
    localizacao.setText(
        String.format(Locale.ROOT, "%.5f, %.5f", clube.latitude(), clube.longitude()));
    resumo.setText("Exemplares (" + clube.exemplares().size() + ")");

    colunaCodigo.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().codigoBarras()));
    colunaTitulo.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().tituloNome()));
    colunaEstado.setCellValueFactory(
        c -> new ReadOnlyStringWrapper(textoDoEstado(c.getValue().estado())));
    tabela.setItems(FXCollections.observableArrayList(clube.exemplares()));
  }

  /** Mostra o estado como texto legível em vez do nome do enum (EM_RESTAURO → Em restauro). */
  private static String textoDoEstado(String estado) {
    return switch (estado) {
      case "DISPONIVEL" -> "Disponível";
      case "RESERVADO" -> "Reservado";
      case "ALUGADO" -> "Alugado";
      case "EM_RESTAURO" -> "Em restauro";
      case "PERDIDO" -> "Perdido";
      default -> estado;
    };
  }

  @FXML
  private void voltar() {
    navegacao.mostrarNoCentro("Clubes.fxml");
  }
}
