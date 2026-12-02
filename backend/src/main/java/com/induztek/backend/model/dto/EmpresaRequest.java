package com.induztek.backend.model.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** DTO de entrada para crear o actualizar una empresa cliente. */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EmpresaRequest {

    @NotBlank(message = "nombre es obligatorio")
    @Size(max = 80, message = "nombre no puede superar 80 caracteres")
    private String nombre;
}
