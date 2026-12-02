package com.induztek.backend.controller;

import com.induztek.backend.model.dto.LoginRequest;
import com.induztek.backend.model.dto.UsuarioResponse;
import com.induztek.backend.service.UsuarioService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * CONTROLLER (capa de entrada HTTP): autenticación.
 *
 * POST /api/auth/login
 *   Body: { "email": "admin@duoc.cl", "password": "admin123" }
 *   200: usuario encontrado (sin contraseña)
 *   401: credenciales inválidas
 *
 * @RestController = @Controller + @ResponseBody (devuelve JSON).
 * @Valid dispara las validaciones del DTO antes de entrar al service.
 */
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final UsuarioService usuarioService;

    @PostMapping("/login")
    public UsuarioResponse login(@Valid @RequestBody LoginRequest request) {
        return usuarioService.login(request);
    }
}
