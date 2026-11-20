package pt.ul.fc.css.lusoteca.business.dto;

import jakarta.validation.constraints.NotNull;
import pt.ul.fc.css.lusoteca.business.entity.EstadoExemplar;

public record AlterarEstadoRequestDto(@NotNull EstadoExemplar estado) {}
