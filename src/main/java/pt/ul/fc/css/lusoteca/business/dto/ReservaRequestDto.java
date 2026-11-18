package pt.ul.fc.css.lusoteca.business.dto;

import jakarta.validation.constraints.NotNull;

/** Pedido de reserva de um título num clube. O sócio é quem faz o pedido (cabeçalho X-User). */
public record ReservaRequestDto(@NotNull Long tituloId, @NotNull Long clubeId) {}
