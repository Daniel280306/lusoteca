package pt.ul.fc.css.lusoteca.javafx;

import java.io.IOException;
import java.io.UncheckedIOException;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.layout.BorderPane;
import javafx.stage.Stage;
import pt.ul.fc.css.lusoteca.javafx.controller.Controlador;
import pt.ul.fc.css.lusoteca.javafx.model.DataModel;

/** Carrega os ecrãs (ficheiros FXML) e troca o que está na janela. */
public class Navegacao {

  private final Stage janela;
  private final DataModel model;

  /** O BorderPane do ecrã principal; os ecrãs do menu aparecem no seu centro. */
  private BorderPane areaPrincipal;

  public Navegacao(Stage janela, DataModel model) {
    this.janela = janela;
    this.model = model;
  }

  public void mostrarLogin() {
    janela.getScene().setRoot(carregar("Login.fxml"));
  }

  public void mostrarPrincipal() {
    janela.getScene().setRoot(carregar("Principal.fxml"));
  }

  /** Chamado pelo ecrã principal, para os outros ecrãs saberem onde aparecer. */
  public void setAreaPrincipal(BorderPane areaPrincipal) {
    this.areaPrincipal = areaPrincipal;
  }

  /** Mostra um ecrã no centro do ecrã principal, por baixo da barra do menu. */
  public void mostrarNoCentro(String fxml) {
    areaPrincipal.setCenter(carregar(fxml));
  }

  /**
   * Carrega um FXML da pasta view e entrega ao seu controller o modelo e a navegação. Devolve a
   * raiz do ecrã, que se pode pôr na janela ou dentro de outro ecrã.
   */
  public Parent carregar(String fxml) {
    FXMLLoader loader = new FXMLLoader(Navegacao.class.getResource("view/" + fxml));
    Parent raiz;
    try {
      raiz = loader.load();
    } catch (IOException e) {
      throw new UncheckedIOException("Não foi possível abrir o ecrã " + fxml, e);
    }
    Controlador controller = loader.getController();
    controller.init(model, this);
    return raiz;
  }
}
