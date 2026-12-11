package pt.ul.fc.css.lusoteca.javafx.controller;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import pt.ul.fc.css.lusoteca.javafx.Navegacao;
import pt.ul.fc.css.lusoteca.javafx.model.DataModel;
import pt.ul.fc.css.lusoteca.javafx.model.Utilizador;

/**
 * O ecrã depois do login: uma barra em cima com o funcionário e o menu, e no centro o ecrã
 * escolhido.
 */
public class PrincipalController implements Controlador {

  @FXML private BorderPane raiz;
  @FXML private Label sessao;

  private DataModel model;
  private Navegacao navegacao;

  @Override
  public void init(DataModel model, Navegacao navegacao) {
    this.model = model;
    this.navegacao = navegacao;
    navegacao.setAreaPrincipal(raiz);
    Utilizador funcionario = model.getFuncionario();
    sessao.setText(funcionario.nome() + " · " + funcionario.clube());
    abrirClubes();
  }

  @FXML
  private void sair() {
    model.logout();
    navegacao.mostrarLogin();
  }

  @FXML
  private void abrirClubes() {
    navegacao.mostrarNoCentro("Clubes.fxml");
  }

  @FXML
  private void abrirUtilizadores() {
    navegacao.mostrarNoCentro("Utilizadores.fxml");
  }
}
