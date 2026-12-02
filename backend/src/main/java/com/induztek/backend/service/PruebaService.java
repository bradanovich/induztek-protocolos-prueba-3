package com.induztek.backend.service;

import com.induztek.backend.exception.ApiException;
import com.induztek.backend.model.Prueba;
import com.induztek.backend.model.Usuario;
import com.induztek.backend.model.dto.PruebaRequest;
import com.induztek.backend.model.dto.PruebaResponse;
import com.induztek.backend.repository.PruebaRepository;
import com.induztek.backend.repository.UsuarioRepository;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * SERVICE de pruebas eléctricas.
 *
 * Equivale a PruebaDao + PruebaViewModel de la app Android:
 *   - historial ordenado por fechaHora DESC
 *   - contador para Inicio
 *   - detalle
 *   - prueba anterior del mismo equipo para CompararScreen
 *   - crear, actualizar y eliminar
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PruebaService {

    private final PruebaRepository pruebaRepository;
    private final UsuarioRepository usuarioRepository;

    public List<PruebaResponse> listar() {
        return pruebaRepository
            .findAllByOrderByFechaHoraDesc()
            .stream()
            .map(this::aResponse)
            .toList();
    }

    public long contador() {
        return pruebaRepository.count();
    }

    public PruebaResponse obtener(Long id) {
        return aResponse(buscarOFallar(id));
    }

    /**
     * Devuelve la prueba previa del mismo equipo o Optional.empty()
     * si es la primera medición de ese código.
     */
    public Optional<PruebaResponse> anterior(String codigoEquipo, Long fechaHora) {
        if (codigoEquipo == null || codigoEquipo.trim().isBlank()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "codigoEquipo es obligatorio");
        }
        if (fechaHora == null || fechaHora <= 0) {
            throw new ApiException(
                HttpStatus.BAD_REQUEST,
                "fechaHora debe ser un número entero en milisegundos"
            );
        }

        return pruebaRepository
            .findFirstByCodigoEquipoAndFechaHoraLessThanOrderByFechaHoraDesc(
                codigoEquipo.trim(),
                fechaHora
            )
            .map(this::aResponse);
    }

    @Transactional
    public PruebaResponse crear(PruebaRequest request) {
        Usuario usuario = buscarUsuario(request.getUsuarioId());

        Prueba prueba = Prueba.builder()
            .tipoEquipo(request.getTipoEquipo().trim())
            .codigoEquipo(request.getCodigoEquipo().trim())
            .clienteInstalacion(request.getClienteInstalacion().trim())
            .medicion1(request.getMedicion1())
            .medicion2(request.getMedicion2())
            .observaciones(textoObservaciones(request.getObservaciones()))
            .fechaHora(request.getFechaHora())
            .rutaFoto(textoOpcional(request.getRutaFoto()))
            .latitud(request.getLatitud())
            .longitud(request.getLongitud())
            .usuario(usuario)
            .build();

        return aResponse(pruebaRepository.save(prueba));
    }

    @Transactional
    public PruebaResponse actualizar(Long id, PruebaRequest request) {
        Prueba prueba = buscarOFallar(id);
        Usuario usuario = buscarUsuario(request.getUsuarioId());

        prueba.setTipoEquipo(request.getTipoEquipo().trim());
        prueba.setCodigoEquipo(request.getCodigoEquipo().trim());
        prueba.setClienteInstalacion(request.getClienteInstalacion().trim());
        prueba.setMedicion1(request.getMedicion1());
        prueba.setMedicion2(request.getMedicion2());
        prueba.setObservaciones(textoObservaciones(request.getObservaciones()));
        prueba.setFechaHora(request.getFechaHora());
        prueba.setRutaFoto(textoOpcional(request.getRutaFoto()));
        prueba.setLatitud(request.getLatitud());
        prueba.setLongitud(request.getLongitud());
        prueba.setUsuario(usuario);

        return aResponse(pruebaRepository.save(prueba));
    }

    @Transactional
    public void eliminar(Long id) {
        if (!pruebaRepository.existsById(id)) {
            throw new ApiException(HttpStatus.NOT_FOUND, "Prueba " + id + " no existe");
        }
        pruebaRepository.deleteById(id);
    }

    private Prueba buscarOFallar(Long id) {
        return pruebaRepository
            .findById(id)
            .orElseThrow(() ->
                new ApiException(HttpStatus.NOT_FOUND, "Prueba " + id + " no existe")
            );
    }

    private Usuario buscarUsuario(Integer usuarioId) {
        return usuarioRepository
            .findById(usuarioId)
            .orElseThrow(() ->
                new ApiException(
                    HttpStatus.BAD_REQUEST,
                    "El usuario " + usuarioId + " no existe"
                )
            );
    }

    private String textoObservaciones(String valor) {
        if (valor == null) {
            return "";
        }
        return valor.trim();
    }

    private String textoOpcional(String valor) {
        if (valor == null || valor.trim().isBlank()) {
            return null;
        }
        return valor.trim();
    }

    private PruebaResponse aResponse(Prueba prueba) {
        return PruebaResponse.builder()
            .id(prueba.getId())
            .tipoEquipo(prueba.getTipoEquipo())
            .codigoEquipo(prueba.getCodigoEquipo())
            .clienteInstalacion(prueba.getClienteInstalacion())
            .medicion1(prueba.getMedicion1())
            .medicion2(prueba.getMedicion2())
            .observaciones(prueba.getObservaciones())
            .fechaHora(prueba.getFechaHora())
            .rutaFoto(prueba.getRutaFoto())
            .latitud(prueba.getLatitud())
            .longitud(prueba.getLongitud())
            .usuarioId(prueba.getUsuario().getId())
            .build();
    }
}
