package com.induztek.backend.model.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** DTO de salida de un usuario (nunca incluye la contraseña). */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UsuarioResponse {

    private Integer id;
    private String name;
    private String email;
    private String profileImageUri;
    private Integer tipoUsuarioId;
}
