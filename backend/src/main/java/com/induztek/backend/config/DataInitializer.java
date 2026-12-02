package com.induztek.backend.config;

import com.induztek.backend.model.TipoUsuario;
import com.induztek.backend.model.Usuario;
import com.induztek.backend.repository.TipoUsuarioRepository;
import com.induztek.backend.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Datos iniciales equivalentes al seed de AppDatabase.kt de la app Android.
 *
 *   - Tipos: Administrador y Técnico.
 *   - Usuario: admin@duoc.cl / admin123
 *
 * CommandLineRunner se ejecuta una vez al arrancar la aplicación.
 * Es idempotente: no duplica datos si ya existen.
 */
@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final TipoUsuarioRepository tipoUsuarioRepository;
    private final UsuarioRepository usuarioRepository;

    @Override
    @Transactional
    public void run(String... args) {
        TipoUsuario administrador = tipoUsuarioRepository
            .findByTipoUsuarioIgnoreCase("Administrador")
            .orElseGet(() ->
                tipoUsuarioRepository.save(
                    TipoUsuario.builder().tipoUsuario("Administrador").build()
                )
            );

        tipoUsuarioRepository
            .findByTipoUsuarioIgnoreCase("Técnico")
            .orElseGet(() ->
                tipoUsuarioRepository.save(
                    TipoUsuario.builder().tipoUsuario("Técnico").build()
                )
            );

        if (!usuarioRepository.existsByEmailIgnoreCase("admin@duoc.cl")) {
            usuarioRepository.save(
                Usuario.builder()
                    .name("Administrador")
                    .email("admin@duoc.cl")
                    .password("admin123")
                    .profileImageUri(null)
                    .tipoUsuario(administrador)
                    .build()
            );
        }
    }
}
