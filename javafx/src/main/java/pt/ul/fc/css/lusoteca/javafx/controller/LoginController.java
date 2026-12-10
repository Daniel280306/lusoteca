package pt.ul.fc.css.lusoteca.javafx.controller;

import javafx.fxml.FXML;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import pt.ul.fc.css.lusoteca.javafx.Navegacao;
import pt.ul.fc.css.lusoteca.javafx.api.ApiException;
import pt.ul.fc.css.lusoteca.javafx.model.DataModel;

/** Ecrã de login (caso de uso A). */
public class LoginController implements Controlador {

  @FXML private TextField email;
  @FXML private PasswordField palavraPasse;

  private DataModel model;
  private Navegacao navegacao;

  @Override
  public void init(DataModel model, Navegacao navegacao) {
    this.model = model;
    this.navegacao = navegacao;
  }

  @FXML
  private void entrar() {
    if (email.getText().isBlank()) {
      Alertas.erro("Indica o email.");
      return;
    }
    try {
      model.login(email.getText().strip(), palavraPasse.getText());
      navegacao.mostrarPrincipal();
    } catch (ApiException e) {
      Alertas.erro(e.getMessage());
    }
  }
}
