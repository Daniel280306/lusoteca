package pt.ul.fc.css.lusoteca.javafx.controller;

import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.fxml.FXML;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import pt.ul.fc.css.lusoteca.javafx.Navegacao;
import pt.ul.fc.css.lusoteca.javafx.api.ApiException;
import pt.ul.fc.css.lusoteca.javafx.model.Clube;
import pt.ul.fc.css.lusoteca.javafx.model.DataModel;

/** Ecrã da lista de clubes (caso de uso C). */
public class ClubesController implements Controlador {

  @FXML private TableView<Clube> tabela;
  @FXML private TableColumn<Clube, String> colunaNome;
  @FXML private TableColumn<Clube, String> colunaMorada;
  @FXML private TableColumn<Clube, String> colunaHorario;

  private DataModel model;

  @Override
  public void init(DataModel model, Navegacao navegacao) {
    this.model = model;
    // Diz a cada coluna que valor tirar de cada clube. O PropertyValueFactory não serve aqui,
    // porque procura getters getNome() e os records têm nome().
    colunaNome.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().nome()));
    colunaMorada.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().morada()));
    colunaHorario.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().horario()));
    // A tabela mostra a lista observável do modelo: quando o modelo a atualiza, a tabela também.
    tabela.setItems(model.getClubes());
    atualizar();
  }

  @FXML
  private void atualizar() {
    try {
      model.carregarClubes();
    } catch (ApiException e) {
      Alertas.erro(e.getMessage());
    }
  }
}
