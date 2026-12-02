package com.induztek.backend.model.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * DTO de entrada para crear o actualizar una prueba eléctrica.
 *
 * fechaHora usa milisegundos desde epoch, igual que Prueba.fechaHora en
 * la app Android.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PruebaRequest {

    @NotBlank(message = "tipoEquipo es obligatorio")
    @Size(max = 80, message = "tipoEquipo no puede superar 80 caracteres")
    private String tipoEquipo;

    @NotBlank(message = "codigoEquipo es obligatorio")
    @Size(max = 80, message = "codigoEquipo no puede superar 80 caracteres")
    private String codigoEquipo;

    @NotBlank(message = "clienteInstalacion es obligatorio")
    @Size(max = 120, message = "clienteInstalacion no puede superar 120 caracteres")
    private String clienteInstalacion;

    @NotNull(message = "medicion1 es obligatoria")
    private Double medicion1;

    @NotNull(message = "medicion2 es obligatoria")
    private Double medicion2;

    @Size(max = 2000, message = "observaciones no puede superar 2000 caracteres")
    private String observaciones;

    @NotNull(message = "fechaHora es obligatoria")
    @Positive(message = "fechaHora debe ser una marca de tiempo positiva en milisegundos")
    private Long fechaHora;

    @Size(max = 500, message = "rutaFoto no puede superar 500 caracteres")
    private String rutaFoto;

    @DecimalMin(value = "-90.0", message = "latitud debe estar entre -90 y 90")
    @DecimalMax(value = "90.0", message = "latitud debe estar entre -90 y 90")
    private Double latitud;

    @DecimalMin(value = "-180.0", message = "longitud debe estar entre -180 y 180")
    @DecimalMax(value = "180.0", message = "longitud debe estar entre -180 y 180")
    private Double longitud;

    @NotNull(message = "usuarioId es obligatorio")
    @Positive(message = "usuarioId debe ser mayor que cero")
    private Integer usuarioId;
}
