package com.induztek.backend.model.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** DTO de salida de una prueba eléctrica. */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PruebaResponse {

    private Long id;
    private String tipoEquipo;
    private String codigoEquipo;
    private String clienteInstalacion;
    private Double medicion1;
    private Double medicion2;
    private String observaciones;
    private Long fechaHora;
    private String rutaFoto;
    private Double latitud;
    private Double longitud;
    private Integer usuarioId;
}
