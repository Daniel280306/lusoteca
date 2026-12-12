package pt.ul.fc.css.lusoteca.business.services;

/**
 * Aviso de que um caso de uso gravou um pedido para o Pontoeiro. Quando a transação desse caso de
 * uso termina com sucesso, o {@link EnvioPontoeiroService} tenta logo enviá-lo (decisão 15).
 */
public record PedidoPontoeiroCriado() {}
