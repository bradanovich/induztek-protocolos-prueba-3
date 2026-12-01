package com.induztek.oficina.controller;

import com.induztek.oficina.model.Protocolo;
import com.induztek.oficina.service.ProtocoloService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@RestController
@RequestMapping("/api/protocolos")
public class ProtocoloController {

    private final ProtocoloService servicio;

    public ProtocoloController(ProtocoloService servicio) {
        this.servicio = servicio;
    }

    @PostMapping
    public Protocolo recibirProtocolo(@RequestBody Protocolo protocolo) {
        // Primero guardamos la prueba en H2.
        servicio.guardar(protocolo);

        // Devolvemos el protocolo después de que el guardado termina.
        return protocolo;
    }

    @GetMapping("/{id}")
    public ResponseEntity<Protocolo> consultarProtocolo(@PathVariable String id) {
        // Devuelve el protocolo si existe, o HTTP 404 si no se encontró.
        return ResponseEntity.of(servicio.buscarPorId(id));
    }
}