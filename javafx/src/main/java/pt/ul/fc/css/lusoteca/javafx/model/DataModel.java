package pt.ul.fc.css.lusoteca.javafx.model;

import java.util.Map;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import pt.ul.fc.css.lusoteca.javafx.api.ApiClient;

/**
 * O modelo da aplicação (o M do MVC). Guarda o estado partilhado pelos ecrãs, como o funcionário
 * com sessão iniciada, e é o único sítio que fala com a API. Os controllers pedem-lhe os dados e
 * não sabem que há HTTP por trás.
 */
public class DataModel {

  private final ApiClient api;
  private Utilizador funcionario;
  private final ObservableList<Clube> clubes = FXCollections.observableArrayList();
  private final ObservableList<Utilizador> utilizadores = FXCollections.observableArrayList();
  private ClubeDetalhe clubeAtual;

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

  /**
   * A lista de clubes que os ecrãs mostram. É observável: quando muda, as tabelas ligadas a ela
   * atualizam-se sozinhas.
   */
  public ObservableList<Clube> getClubes() {
    return clubes;
  }

  /** Caso de uso C. Pede os clubes à API e substitui o conteúdo da lista. */
  public void carregarClubes() {
    clubes.setAll(api.getLista("/api/clubes", Clube.class));
  }

  /**
   * Caso de uso D. Pede à API os detalhes do clube, com os exemplares, e guarda-o como o clube
   * aberto, para o ecrã de detalhes o mostrar.
   */
  public void abrirClube(Long id) {
    clubeAtual = api.get("/api/clubes/" + id, ClubeDetalhe.class);
  }

  public ClubeDetalhe getClubeAtual() {
    return clubeAtual;
  }

  /**
   * Caso de uso B. Envia o novo clube à API (POST /api/clubes) e devolve o clube criado, já com o
   * id que o backend lhe deu. Se o pedido for inválido, a API responde 400 e o ApiClient lança
   * ApiException.
   */
  public Clube registarClube(
      String nome, String morada, double latitude, double longitude, String horario) {
    Map<String, Object> pedido =
        Map.of(
            "nome", nome,
            "morada", morada,
            "latitude", latitude,
            "longitude", longitude,
            "horario", horario);
    return api.post("/api/clubes", pedido, Clube.class);
  }

  /** A lista de utilizadores (sócios e funcionários) que o ecrã K mostra. */
  public ObservableList<Utilizador> getUtilizadores() {
    return utilizadores;
  }

  /** Caso de uso K. Pede os utilizadores à API e substitui o conteúdo da lista. */
  public void carregarUtilizadores() {
    utilizadores.setAll(api.getLista("/api/utilizadores", Utilizador.class));
  }
}
