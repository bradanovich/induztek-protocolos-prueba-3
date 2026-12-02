package com.induztek.backend.service;

import com.induztek.backend.exception.ApiException;
import com.induztek.backend.model.TipoUsuario;
import com.induztek.backend.model.Usuario;
import com.induztek.backend.model.dto.LoginRequest;
import com.induztek.backend.model.dto.UsuarioRequest;
import com.induztek.backend.model.dto.UsuarioResponse;
import com.induztek.backend.repository.PruebaRepository;
import com.induztek.backend.repository.TipoUsuarioRepository;
import com.induztek.backend.repository.UsuarioRepository;
import java.util.List;
import java.util.Locale;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * SERVICE de usuarios.
 *
 * Reglas:
 *   - email único (sin distinguir mayúsculas) y guardado en minúsculas.
 *   - password mínimo 4 caracteres, igual que la validación de la app.
 *   - No se puede eliminar un usuario que tenga pruebas registradas.
 *   - login valida email + password y responde 401 si no coincide.
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final TipoUsuarioRepository tipoUsuarioRepository;
    private final PruebaRepository pruebaRepository;

    public List<UsuarioResponse> listar() {
        return usuarioRepository
            .findAllByOrderByNameAsc()
            .stream()
            .map(this::aResponse)
            .toList();
    }

    public UsuarioResponse obtener(Integer id) {
        return aResponse(buscarOFallar(id));
    }

    /** Equivale a UserDao.login() de la app Android. */
    public UsuarioResponse login(LoginRequest request) {
        String email = normalizarEmail(request.getEmail());

        return usuarioRepository
            .findByEmailIgnoreCaseAndPassword(email, request.getPassword())
            .map(this::aResponse)
            .orElseThrow(() ->
                new ApiException(HttpStatus.UNAUTHORIZED, "Credenciales inválidas")
            );
    }

    @Transactional
    public UsuarioResponse crear(UsuarioRequest request) {
        String nombre = textoObligatorio(request.getName(), "name");
        String email = normalizarEmail(request.getEmail());
        String password = validarPassword(request.getPassword());

        TipoUsuario tipo = buscarTipo(request.getTipoUsuarioId());

        if (usuarioRepository.existsByEmailIgnoreCase(email)) {
            throw new ApiException(
                HttpStatus.CONFLICT,
                "Ya existe un usuario con el email " + email
            );
        }

        Usuario usuario = Usuario.builder()
            .name(nombre)
            .email(email)
            .password(password)
            .profileImageUri(textoOpcional(request.getProfileImageUri()))
            .tipoUsuario(tipo)
            .build();

        return aResponse(usuarioRepository.save(usuario));
    }

    @Transactional
    public UsuarioResponse actualizar(Integer id, UsuarioRequest request) {
        Usuario usuario = buscarOFallar(id);
        String nombre = textoObligatorio(request.getName(), "name");
        String email = normalizarEmail(request.getEmail());

        TipoUsuario tipo = buscarTipo(request.getTipoUsuarioId());

        if (usuarioRepository.existsByEmailIgnoreCaseAndIdNot(email, id)) {
            throw new ApiException(
                HttpStatus.CONFLICT,
                "Ya existe un usuario con el email " + email
            );
        }

        usuario.setName(nombre);
        usuario.setEmail(email);
        usuario.setProfileImageUri(textoOpcional(request.getProfileImageUri()));
        usuario.setTipoUsuario(tipo);

        // Si no se envía contraseña, se conserva la actual.
        if (request.getPassword() != null && !request.getPassword().isBlank()) {
            usuario.setPassword(validarPassword(request.getPassword()));
        }

        return aResponse(usuarioRepository.save(usuario));
    }

    @Transactional
    public void eliminar(Integer id) {
        if (!usuarioRepository.existsById(id)) {
            throw new ApiException(HttpStatus.NOT_FOUND, "Usuario " + id + " no existe");
        }

        if (pruebaRepository.existsByUsuarioId(id)) {
            throw new ApiException(
                HttpStatus.CONFLICT,
                "No se puede eliminar: el usuario tiene pruebas registradas"
            );
        }

        usuarioRepository.deleteById(id);
    }

    private Usuario buscarOFallar(Integer id) {
        return usuarioRepository
            .findById(id)
            .orElseThrow(() ->
                new ApiException(HttpStatus.NOT_FOUND, "Usuario " + id + " no existe")
            );
    }

    private TipoUsuario buscarTipo(Integer tipoUsuarioId) {
        return tipoUsuarioRepository
            .findById(tipoUsuarioId)
            .orElseThrow(() ->
                new ApiException(
                    HttpStatus.BAD_REQUEST,
                    "El tipo de usuario " + tipoUsuarioId + " no existe"
                )
            );
    }

    private String normalizarEmail(String email) {
        if (email == null || email.trim().isBlank()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "email es obligatorio");
        }
        return email.trim().toLowerCase(Locale.ROOT);
    }

    private String validarPassword(String password) {
        if (password == null || password.isBlank()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "password es obligatorio");
        }
        if (password.length() < 4) {
            throw new ApiException(
                HttpStatus.BAD_REQUEST,
                "password debe tener al menos 4 caracteres"
            );
        }
        return password;
    }

    private String textoObligatorio(String valor, String campo) {
        if (valor == null || valor.trim().isBlank()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, campo + " es obligatorio");
        }
        return valor.trim();
    }

    private String textoOpcional(String valor) {
        if (valor == null || valor.trim().isBlank()) {
            return null;
        }
        return valor.trim();
    }

    private UsuarioResponse aResponse(Usuario usuario) {
        return UsuarioResponse.builder()
            .id(usuario.getId())
            .name(usuario.getName())
            .email(usuario.getEmail())
            .profileImageUri(usuario.getProfileImageUri())
            .tipoUsuarioId(usuario.getTipoUsuario().getId())
            .build();
    }
}
