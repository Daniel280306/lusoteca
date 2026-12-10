package pt.ul.fc.css.lusoteca.javafx.controller;

import pt.ul.fc.css.lusoteca.javafx.Navegacao;
import pt.ul.fc.css.lusoteca.javafx.model.DataModel;

/**
 * O que todos os controllers recebem depois de o FXML ser carregado: o modelo partilhado e a
 * navegação entre ecrãs. O FXMLLoader cria o controller sozinho, por isso estas dependências não
 * podem vir no construtor.
 */
public interface Controlador {

  void init(DataModel model, Navegacao navegacao);
}
