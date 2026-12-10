package pt.ul.fc.css.lusoteca.javafx.model;

/** Um clube tal como a API o devolve na lista (ClubeResponseDto do backend). */
public record Clube(
    Long id, String nome, String morada, double latitude, double longitude, String horario) {}
