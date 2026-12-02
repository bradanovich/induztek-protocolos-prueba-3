package com.induztek.backend.model.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * DTO de entrada para POST /api/auth/login.
 *
 * Las anotaciones de jakarta.validation se ejecutan automáticamente
 * gracias a @Valid en el controller.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LoginRequest {

    @NotBlank(message = "email es obligatorio")
    @Email(message = "email no tiene un formato válido")
    private String email;

    @NotBlank(message = "password es obligatorio")
    private String password;
}
