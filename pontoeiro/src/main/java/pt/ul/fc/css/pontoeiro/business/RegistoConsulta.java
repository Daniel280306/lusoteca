package pt.ul.fc.css.pontoeiro.business;

import java.time.LocalDateTime;

/** Um registo do histórico de auditoria: quem consultou, que membro e quando. */
public record RegistoConsulta(String autor, String emailMembro, LocalDateTime instante) {}
