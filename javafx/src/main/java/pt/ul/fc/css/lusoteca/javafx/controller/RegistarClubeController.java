package pt.ul.fc.css.lusoteca.javafx.controller;

import java.util.ArrayList;
import java.util.List;
import javafx.fxml.FXML;
import javafx.scene.control.TextField;
import pt.ul.fc.css.lusoteca.javafx.Navegacao;
import pt.ul.fc.css.lusoteca.javafx.api.ApiException;
import pt.ul.fc.css.lusoteca.javafx.model.Clube;
import pt.ul.fc.css.lusoteca.javafx.model.DataModel;

/**
 * Formulário de registo de um clube (caso de uso B). Valida os campos antes de enviar, para dar
 * mensagens claras ao funcionário; o backend volta a validar (@Valid no ClubeRequestDto), porque é
 * ele que garante as regras.
 */
public class RegistarClubeController implements Controlador {

  @FXML private TextField nome;
  @FXML private TextField morada;
  @FXML private TextField latitude;
  @FXML private TextField longitude;
  @FXML private TextField horario;

  private DataModel model;
  private Navegacao navegacao;

  @Override
  public void init(DataModel model, Navegacao navegacao) {
    this.model = model;
    this.navegacao = navegacao;
  }

  @FXML
  private void registar() {
    List<String> erros = new ArrayList<>();
    obrigatorio(nome, "o nome", erros);
    obrigatorio(morada, "a morada", erros);
    obrigatorio(horario, "o horário", erros);
    Double lat = numero(latitude, "A latitude", -90, 90, erros);
    Double lon = numero(longitude, "A longitude", -180, 180, erros);
    if (!erros.isEmpty()) {
      Alertas.erro(String.join("\n", erros));
      return;
    }
    try {
      Clube criado =
          model.registarClube(
              nome.getText().strip(),
              morada.getText().strip(),
              lat,
              lon,
              horario.getText().strip());
      Alertas.info("Clube \"" + criado.nome() + "\" registado.");
      navegacao.mostrarNoCentro("Clubes.fxml");
    } catch (ApiException e) {
      Alertas.erro(e.getMessage());
    }
  }

  @FXML
  private void cancelar() {
    navegacao.mostrarNoCentro("Clubes.fxml");
  }

  private static void obrigatorio(TextField campo, String nomeCampo, List<String> erros) {
    if (campo.getText().isBlank()) {
      erros.add("Indica " + nomeCampo + ".");
    }
  }

  /**
   * Lê um número decimal entre mínimo e máximo. Aceita vírgula ou ponto, porque em português se
   * escreve 38,7 e o Java só entende 38.7. Devolve null e junta um erro se o valor não servir.
   */
  private static Double numero(
      TextField campo, String nomeCampo, double minimo, double maximo, List<String> erros) {
    String texto = campo.getText().strip().replace(',', '.');
    if (texto.isEmpty()) {
      erros.add(nomeCampo + " é obrigatória.");
      return null;
    }
    double valor;
    try {
      valor = Double.parseDouble(texto);
    } catch (NumberFormatException e) {
      erros.add(nomeCampo + " tem de ser um número, por exemplo 38.7101.");
      return null;
    }
    if (valor < minimo || valor > maximo) {
      erros.add(nomeCampo + " tem de estar entre " + (int) minimo + " e " + (int) maximo + ".");
      return null;
    }
    return valor;
  }
}
