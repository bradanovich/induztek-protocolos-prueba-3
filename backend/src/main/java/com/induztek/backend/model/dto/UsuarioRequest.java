package com.induztek.backend.model.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * DTO de entrada para crear o actualizar un usuario.
 *
 * password es opcional en la edición: si viene null o vacío, el service
 * conserva la contraseña actual. Al crear, el service exige contraseña.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UsuarioRequest {

    @NotBlank(message = "name es obligatorio")
    @Size(max = 120, message = "name no puede superar 120 caracteres")
    @Pattern(
        regexp = "^[A-Za-zÁÉÍÓÚáéíóúÜüÑñ]+( [A-Za-zÁÉÍÓÚáéíóúÜüÑñ]+)*$",
        message = "name solo puede contener letras y un espacio entre palabras"
    )
    private String name;

    @NotBlank(message = "email es obligatorio")
    @Email(message = "email no tiene un formato válido")
    @Size(max = 160, message = "email no puede superar 160 caracteres")
    private String email;

    @Size(max = 120, message = "password no puede superar 120 caracteres")
    private String password;

    @Size(max = 500, message = "profileImageUri no puede superar 500 caracteres")
    private String profileImageUri;

    @NotNull(message = "tipoUsuarioId es obligatorio")
    @Positive(message = "tipoUsuarioId debe ser mayor que cero")
    private Integer tipoUsuarioId;
}
