package com.induztek.backend.repository;

import com.induztek.backend.model.Prueba;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/** REPOSITORY de pruebas eléctricas. */
@Repository
public interface PruebaRepository extends JpaRepository<Prueba, Long> {

    List<Prueba> findAllByOrderByFechaHoraDesc();

    /**
     * Prueba anterior del mismo equipo: la más cercana con fecha menor.
     * Equivale a PruebaDao.getPreviousPrueba de la app Android.
     */
    Optional<Prueba> findFirstByCodigoEquipoAndFechaHoraLessThanOrderByFechaHoraDesc(
        String codigoEquipo,
        Long fechaHora
    );

    boolean existsByUsuarioId(Integer usuarioId);
}
