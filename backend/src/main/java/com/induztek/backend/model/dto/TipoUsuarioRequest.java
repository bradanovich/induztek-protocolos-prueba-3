package com.induztek.backend.model.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** DTO de entrada para crear o actualizar un tipo de usuario. */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TipoUsuarioRequest {

    @NotBlank(message = "tipoUsuario es obligatorio")
    @Size(max = 30, message = "tipoUsuario no puede superar 30 caracteres")
    private String tipoUsuario;
}
