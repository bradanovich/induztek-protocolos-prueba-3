package com.induztek.backend.controller;

import com.induztek.backend.model.dto.TipoUsuarioRequest;
import com.induztek.backend.model.dto.TipoUsuarioResponse;
import com.induztek.backend.service.TipoUsuarioService;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * CONTROLLER de tipos de usuario.
 *
 * GET    /api/tipos-usuario
 * GET    /api/tipos-usuario/{id}
 * POST   /api/tipos-usuario
 * PUT    /api/tipos-usuario/{id}
 * DELETE /api/tipos-usuario/{id}
 *
 * El controller solo traduce HTTP <-> service. No contiene reglas de negocio.
 */
@RestController
@RequestMapping("/api/tipos-usuario")
@RequiredArgsConstructor
public class TipoUsuarioController {

    private final TipoUsuarioService tipoUsuarioService;

    @GetMapping
    public List<TipoUsuarioResponse> listar() {
        return tipoUsuarioService.listar();
    }

    @GetMapping("/{id}")
    public TipoUsuarioResponse obtener(@PathVariable Integer id) {
        return tipoUsuarioService.obtener(id);
    }

    @PostMapping
    public ResponseEntity<TipoUsuarioResponse> crear(
        @Valid @RequestBody TipoUsuarioRequest request
    ) {
        return ResponseEntity
            .status(HttpStatus.CREATED)
            .body(tipoUsuarioService.crear(request));
    }

    @PutMapping("/{id}")
    public TipoUsuarioResponse actualizar(
        @PathVariable Integer id,
        @Valid @RequestBody TipoUsuarioRequest request
    ) {
        return tipoUsuarioService.actualizar(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Integer id) {
        tipoUsuarioService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
