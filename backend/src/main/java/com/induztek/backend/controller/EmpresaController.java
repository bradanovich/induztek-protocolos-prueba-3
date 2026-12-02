package com.induztek.backend.controller;

import com.induztek.backend.model.dto.EmpresaRequest;
import com.induztek.backend.model.dto.EmpresaResponse;
import com.induztek.backend.service.EmpresaService;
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
 * CONTROLLER del catálogo de empresas/clientes.
 *
 * GET    /api/empresas
 * GET    /api/empresas/{id}
 * POST   /api/empresas
 * PUT    /api/empresas/{id}
 * DELETE /api/empresas/{id}
 */
@RestController
@RequestMapping("/api/empresas")
@RequiredArgsConstructor
public class EmpresaController {

    private final EmpresaService empresaService;

    @GetMapping
    public List<EmpresaResponse> listar() {
        return empresaService.listar();
    }

    @GetMapping("/{id}")
    public EmpresaResponse obtener(@PathVariable Integer id) {
        return empresaService.obtener(id);
    }

    @PostMapping
    public ResponseEntity<EmpresaResponse> crear(
        @Valid @RequestBody EmpresaRequest request
    ) {
        return ResponseEntity
            .status(HttpStatus.CREATED)
            .body(empresaService.crear(request));
    }

    @PutMapping("/{id}")
    public EmpresaResponse actualizar(
        @PathVariable Integer id,
        @Valid @RequestBody EmpresaRequest request
    ) {
        return empresaService.actualizar(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Integer id) {
        empresaService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
