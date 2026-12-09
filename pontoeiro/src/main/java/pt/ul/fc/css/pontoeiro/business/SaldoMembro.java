package pt.ul.fc.css.pontoeiro.business;

/** Resultado da consulta de saldo: o saldo disponível, o escalão e os pontos a expirar. */
public record SaldoMembro(int saldo, String escalao, int pontosAExpirar) {}
