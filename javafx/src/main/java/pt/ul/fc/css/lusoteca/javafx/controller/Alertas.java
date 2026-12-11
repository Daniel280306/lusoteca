package pt.ul.fc.css.lusoteca.javafx.controller;

import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;

/** Mostra os erros ao funcionário, por exemplo a mensagem que vem da API. */
public final class Alertas {

  private Alertas() {}

  public static void erro(String mensagem) {
    Alert alerta = new Alert(Alert.AlertType.ERROR, mensagem, ButtonType.OK);
    alerta.setTitle("LusoTeca");
    alerta.setHeaderText(null);
    alerta.showAndWait();
  }

  public static void info(String mensagem) {
    Alert alerta = new Alert(Alert.AlertType.INFORMATION, mensagem, ButtonType.OK);
    alerta.setTitle("LusoTeca");
    alerta.setHeaderText(null);
    alerta.showAndWait();
  }
}
