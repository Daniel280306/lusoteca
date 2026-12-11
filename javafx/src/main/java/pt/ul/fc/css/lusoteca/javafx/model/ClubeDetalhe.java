package pt.ul.fc.css.lusoteca.javafx.model;

import java.util.List;

/** Os detalhes de um clube (ClubeDetalheResponseDto do backend): os dados e os seus exemplares. */
public record ClubeDetalhe(
    Long id,
    String nome,
    String morada,
    double latitude,
    double longitude,
    String horario,
    List<Exemplar> exemplares) {}
