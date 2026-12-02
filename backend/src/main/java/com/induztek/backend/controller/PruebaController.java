package com.induztek.backend.controller;

import com.induztek.backend.model.dto.ContadorResponse;
import com.induztek.backend.model.dto.PruebaRequest;
import com.induztek.backend.model.dto.PruebaResponse;
import com.induztek.backend.service.PruebaService;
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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * CONTROLLER de pruebas eléctricas.
 *
 * GET    /api/pruebas
 * GET    /api/pruebas/contador
 * GET    /api/pruebas/anterior?codigoEquipo=TR-001&fechaHora=1700000000000
 * GET    /api/pruebas/{id}
 * POST   /api/pruebas
 * PUT    /api/pruebas/{id}
 * DELETE /api/pruebas/{id}
 */
@RestController
@RequestMapping("/api/pruebas")
@RequiredArgsConstructor
public class PruebaController {

    private final PruebaService pruebaService;

    @GetMapping
    public List<PruebaResponse> listar() {
        return pruebaService.listar();
    }

    @GetMapping("/contador")
    public ContadorResponse contador() {
        return ContadorResponse.builder().total(pruebaService.contador()).build();
    }

    @GetMapping("/anterior")
    public ResponseEntity<PruebaResponse> anterior(
        @RequestParam String codigoEquipo,
        @RequestParam Long fechaHora
    ) {
        return pruebaService
            .anterior(codigoEquipo, fechaHora)
            .map(ResponseEntity::ok)
            .orElseGet(() -> ResponseEntity.noContent().build());
    }

    @GetMapping("/{id}")
    public PruebaResponse obtener(@PathVariable Long id) {
        return pruebaService.obtener(id);
    }

    @PostMapping
    public ResponseEntity<PruebaResponse> crear(
        @Valid @RequestBody PruebaRequest request
    ) {
        return ResponseEntity
            .status(HttpStatus.CREATED)
            .body(pruebaService.crear(request));
    }

    @PutMapping("/{id}")
    public PruebaResponse actualizar(
        @PathVariable Long id,
        @Valid @RequestBody PruebaRequest request
    ) {
        return pruebaService.actualizar(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        pruebaService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
