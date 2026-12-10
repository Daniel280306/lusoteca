package pt.ul.fc.css.pontoeiro.presentation.dto;

import java.time.LocalDate;

/** Uma atribuição de pontos a um membro, tal como foi pedida. */
public record AtribuicaoResponse(
    String email, int pontos, LocalDate dataValidade, String motivo, String referenciaExterna) {}
