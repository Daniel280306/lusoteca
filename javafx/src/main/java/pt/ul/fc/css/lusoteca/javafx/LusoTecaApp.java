package pt.ul.fc.css.lusoteca.javafx;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;
import pt.ul.fc.css.lusoteca.javafx.api.ApiClient;
import pt.ul.fc.css.lusoteca.javafx.model.DataModel;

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
    DataModel model = new DataModel(api);
    Navegacao navegacao = new Navegacao(janela, model);

    // Uma só Scene; a Navegacao vai trocando a raiz conforme o ecrã.
    janela.setScene(new Scene(new StackPane(), 900, 600));
    janela.setTitle("LusoTeca · Funcionários");
    navegacao.mostrarLogin();
    janela.show();
  }

  public static void main(String[] args) {
    launch(args);
  }
}
