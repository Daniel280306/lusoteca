package pt.ul.fc.css.lusoteca.business.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

/**
 * Pedido de login mock (decisão 19): só o email conta. A palavra-passe faz parte do pedido, como
 * num login real, mas qualquer uma é aceite.
 */
public record LoginRequestDto(@NotBlank @Email String email, String palavraPasse) {}
