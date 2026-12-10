package pt.ul.fc.css.lusoteca.javafx;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;
import pt.ul.fc.css.lusoteca.javafx.api.ApiClient;

/**
 * Aplicação desktop dos funcionários da LusoTeca. Não acede à base de dados: faz tudo pela API REST
 * do backend, através do {@link ApiClient}.
 */
public class LusoTecaApp extends Application {

  /** Endereço da API. Pode mudar-se ao arrancar com {@code -Dlusoteca.url=...}. */
  private static final String URL_POR_OMISSAO = "http://localhost:8080";

  @Override
  public void start(Stage janela) {
    ApiClient api = new ApiClient(System.getProperty("lusoteca.url", URL_POR_OMISSAO));

    // Ecrã provisório: o login (caso de uso A) entra no item seguinte.
    Label mensagem = new Label("LusoTeca · Funcionários\nAPI em " + api.getUrlBase());
    janela.setScene(new Scene(new StackPane(mensagem), 900, 600));
    janela.setTitle("LusoTeca · Funcionários");
    janela.show();
  }

  public static void main(String[] args) {
    launch(args);
  }
}
