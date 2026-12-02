package com.induztek.oficina.model;

// Representa los datos de una prueba que Android enviará como JSON.
public record Protocolo(
        // Identificador que usaremos para reconocer la misma prueba al reenviarla.
        String id,

        // Datos del equipo y de la instalación.
        String tipoEquipo,
        String codigoEquipo,
        String clienteInstalacion,

        // Resultados de la prueba.
        double medicion1,
        double medicion2,
        String observaciones,
        long fechaHora,

        // La ubicación es opcional, por eso usamos Double, que admite null.
        Double latitud,
        Double longitud,

        int usuarioId
) {}