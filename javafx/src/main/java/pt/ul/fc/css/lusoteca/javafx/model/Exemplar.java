package pt.ul.fc.css.lusoteca.javafx.model;

/**
 * Um exemplar tal como a API o devolve (ExemplarResponseDto do backend). O estado é o nome do enum
 * do backend: DISPONIVEL, RESERVADO, ALUGADO, EM_RESTAURO ou PERDIDO.
 */
public record Exemplar(
    Long id, String codigoBarras, String estado, Long tituloId, String tituloNome, Long clubeId) {}
