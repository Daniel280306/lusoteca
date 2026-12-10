package pt.ul.fc.css.pontoeiro.presentation.dto;

import java.time.LocalDate;

/** O saldo de um membro numa data, com o escalão e os pontos que expiram nos 30 dias seguintes. */
public record SaldoResponse(
    String email, LocalDate data, int saldo, String escalao, int pontosAExpirar) {}
