package com.induztek.oficina.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

// Spring convierte la respuesta de este controlador a JSON.
@RestController
@RequestMapping("/api/oficina")
public class OficinaController {

    // La ruta de la clase y la del método forman GET /api/oficina/estado.
    @GetMapping("/estado")
    public EstadoOficina consultarEstado() {
        return new EstadoOficina("disponible");
    }

    // Define el campo que aparecerá en la respuesta JSON.
    public record EstadoOficina(String estado) {}
}