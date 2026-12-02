package com.induztek.backend.repository;

import com.induztek.backend.model.Usuario;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * REPOSITORY de usuarios.
 *
 * Los nombres de los métodos se traducen a consultas por Spring Data:
 *   findByEmailIgnoreCaseAndPassword -> SELECT ... WHERE email = ? AND password = ?
 */
@Repository
public interface UsuarioRepository extends JpaRepository<Usuario, Integer> {

    List<Usuario> findAllByOrderByNameAsc();

    Optional<Usuario> findByEmailIgnoreCaseAndPassword(String email, String password);

    boolean existsByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCaseAndIdNot(String email, Integer id);

    boolean existsByTipoUsuarioId(Integer tipoUsuarioId);
}
