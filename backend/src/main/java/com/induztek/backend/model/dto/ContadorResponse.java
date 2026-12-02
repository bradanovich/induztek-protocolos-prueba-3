package com.induztek.backend.model.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** DTO de salida para el contador de pruebas de la pantalla Inicio. */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ContadorResponse {

    private long total;
}
