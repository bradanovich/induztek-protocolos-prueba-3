package com.induztek.backend.repository;

import com.induztek.backend.model.TipoUsuario;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * REPOSITORY (capa de acceso a datos): Spring Data JPA genera la
 * implementación automáticamente. No se escribe SQL para el CRUD básico.
 */
@Repository
public interface TipoUsuarioRepository extends JpaRepository<TipoUsuario, Integer> {

    Optional<TipoUsuario> findByTipoUsuarioIgnoreCase(String tipoUsuario);

    boolean existsByTipoUsuarioIgnoreCase(String tipoUsuario);

    boolean existsByTipoUsuarioIgnoreCaseAndIdNot(String tipoUsuario, Integer id);
}
