package com.induztek.backend.service;

import com.induztek.backend.exception.ApiException;
import com.induztek.backend.model.Empresa;
import com.induztek.backend.model.dto.EmpresaRequest;
import com.induztek.backend.model.dto.EmpresaResponse;
import com.induztek.backend.repository.EmpresaRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * SERVICE del catálogo de empresas/clientes.
 *
 * El nombre es único. Las pruebas guardan el nombre de la empresa, no una
 * FK, por lo que eliminar una empresa no rompe pruebas históricas.
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class EmpresaService {

    private final EmpresaRepository empresaRepository;

    public List<EmpresaResponse> listar() {
        return empresaRepository
            .findAllByOrderByNombreAsc()
            .stream()
            .map(this::aResponse)
            .toList();
    }

    public EmpresaResponse obtener(Integer id) {
        return aResponse(buscarOFallar(id));
    }

    @Transactional
    public EmpresaResponse crear(EmpresaRequest request) {
        String nombre = textoObligatorio(request.getNombre());

        if (empresaRepository.existsByNombreIgnoreCase(nombre)) {
            throw new ApiException(
                HttpStatus.CONFLICT,
                "Ya existe una empresa con el nombre '" + nombre + "'"
            );
        }

        Empresa guardada = empresaRepository.save(
            Empresa.builder().nombre(nombre).build()
        );

        return aResponse(guardada);
    }

    @Transactional
    public EmpresaResponse actualizar(Integer id, EmpresaRequest request) {
        Empresa empresa = buscarOFallar(id);
        String nombre = textoObligatorio(request.getNombre());

        if (empresaRepository.existsByNombreIgnoreCaseAndIdNot(nombre, id)) {
            throw new ApiException(
                HttpStatus.CONFLICT,
                "Ya existe una empresa con el nombre '" + nombre + "'"
            );
        }

        empresa.setNombre(nombre);
        return aResponse(empresaRepository.save(empresa));
    }

    @Transactional
    public void eliminar(Integer id) {
        if (!empresaRepository.existsById(id)) {
            throw new ApiException(HttpStatus.NOT_FOUND, "Empresa " + id + " no existe");
        }
        empresaRepository.deleteById(id);
    }

    private Empresa buscarOFallar(Integer id) {
        return empresaRepository
            .findById(id)
            .orElseThrow(() ->
                new ApiException(HttpStatus.NOT_FOUND, "Empresa " + id + " no existe")
            );
    }

    private String textoObligatorio(String valor) {
        if (valor == null || valor.trim().isBlank()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "nombre es obligatorio");
        }
        return valor.trim();
    }

    private EmpresaResponse aResponse(Empresa empresa) {
        return EmpresaResponse.builder()
            .id(empresa.getId())
            .nombre(empresa.getNombre())
            .build();
    }
}
