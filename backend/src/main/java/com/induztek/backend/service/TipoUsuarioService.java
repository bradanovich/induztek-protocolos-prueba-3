package com.induztek.backend.service;

import com.induztek.backend.exception.ApiException;
import com.induztek.backend.model.TipoUsuario;
import com.induztek.backend.model.dto.TipoUsuarioRequest;
import com.induztek.backend.model.dto.TipoUsuarioResponse;
import com.induztek.backend.repository.TipoUsuarioRepository;
import com.induztek.backend.repository.UsuarioRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * SERVICE (capa de negocio) de tipos de usuario.
 *
 * Reglas:
 *   - El nombre no se puede repetir (sin distinguir mayúsculas).
 *   - No se puede eliminar un tipo que esté asignado a usuarios.
 *
 * @Transactional(readOnly = true) por defecto; los métodos de escritura
 * sobreescriben con @Transactional normal.
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class TipoUsuarioService {

    private final TipoUsuarioRepository tipoUsuarioRepository;
    private final UsuarioRepository usuarioRepository;

    public List<TipoUsuarioResponse> listar() {
        return tipoUsuarioRepository
            .findAll(Sort.by(Sort.Direction.ASC, "id"))
            .stream()
            .map(this::aResponse)
            .toList();
    }

    public TipoUsuarioResponse obtener(Integer id) {
        return aResponse(buscarOFallar(id));
    }

    @Transactional
    public TipoUsuarioResponse crear(TipoUsuarioRequest request) {
        String nombre = textoObligatorio(request.getTipoUsuario(), "tipoUsuario");

        if (tipoUsuarioRepository.existsByTipoUsuarioIgnoreCase(nombre)) {
            throw new ApiException(
                HttpStatus.CONFLICT,
                "Ya existe el tipo de usuario '" + nombre + "'"
            );
        }

        TipoUsuario guardado = tipoUsuarioRepository.save(
            TipoUsuario.builder().tipoUsuario(nombre).build()
        );

        return aResponse(guardado);
    }

    @Transactional
    public TipoUsuarioResponse actualizar(Integer id, TipoUsuarioRequest request) {
        TipoUsuario tipo = buscarOFallar(id);
        String nombre = textoObligatorio(request.getTipoUsuario(), "tipoUsuario");

        if (tipoUsuarioRepository.existsByTipoUsuarioIgnoreCaseAndIdNot(nombre, id)) {
            throw new ApiException(
                HttpStatus.CONFLICT,
                "Ya existe el tipo de usuario '" + nombre + "'"
            );
        }

        tipo.setTipoUsuario(nombre);
        return aResponse(tipoUsuarioRepository.save(tipo));
    }

    @Transactional
    public void eliminar(Integer id) {
        if (!tipoUsuarioRepository.existsById(id)) {
            throw new ApiException(
                HttpStatus.NOT_FOUND,
                "Tipo de usuario " + id + " no existe"
            );
        }

        if (usuarioRepository.existsByTipoUsuarioId(id)) {
            throw new ApiException(
                HttpStatus.CONFLICT,
                "No se puede eliminar: hay usuarios con este tipo"
            );
        }

        tipoUsuarioRepository.deleteById(id);
    }

    private TipoUsuario buscarOFallar(Integer id) {
        return tipoUsuarioRepository
            .findById(id)
            .orElseThrow(() ->
                new ApiException(
                    HttpStatus.NOT_FOUND,
                    "Tipo de usuario " + id + " no existe"
                )
            );
    }

    private String textoObligatorio(String valor, String campo) {
        if (valor == null || valor.trim().isBlank()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, campo + " es obligatorio");
        }
        return valor.trim();
    }

    private TipoUsuarioResponse aResponse(TipoUsuario tipo) {
        return TipoUsuarioResponse.builder()
            .id(tipo.getId())
            .tipoUsuario(tipo.getTipoUsuario())
            .build();
    }
}
