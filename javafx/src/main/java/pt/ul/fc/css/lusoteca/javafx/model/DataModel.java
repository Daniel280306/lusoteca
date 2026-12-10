package pt.ul.fc.css.lusoteca.javafx.model;

import java.util.Map;
import pt.ul.fc.css.lusoteca.javafx.api.ApiClient;

/**
 * O modelo da aplicação (o M do MVC). Guarda o estado partilhado pelos ecrãs, como o funcionário
 * com sessão iniciada, e é o único sítio que fala com a API. Os controllers pedem-lhe os dados e
 * não sabem que há HTTP por trás.
 */
public class DataModel {

  private final ApiClient api;
  private Utilizador funcionario;

  public DataModel(ApiClient api) {
    this.api = api;
  }

  /**
   * Caso de uso A. Se o email for de um funcionário, guarda-o e passa a enviar o seu id no
   * cabeçalho X-User. Se não for, a API responde 404 e o ApiClient lança ApiException.
   */
  public void login(String email, String palavraPasse) {
    Utilizador utilizador =
        api.post(
            "/api/sessoes/funcionarios",
            Map.of("email", email, "palavraPasse", palavraPasse),
            Utilizador.class);
    funcionario = utilizador;
    api.setUtilizadorId(utilizador.id());
  }

  public void logout() {
    funcionario = null;
    api.setUtilizadorId(null);
  }

  public Utilizador getFuncionario() {
    return funcionario;
  }
}
