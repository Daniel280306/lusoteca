package pt.ul.fc.css.lusoteca.javafx.model;

/**
 * Um título do catálogo, só com o que a app precisa: o id e o nome. O JSON traz mais campos (tipo,
 * editora, ...), que o Jackson ignora.
 */
public record Titulo(Long id, String nome) {}
