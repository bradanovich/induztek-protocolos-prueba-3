package com.induztek.backend.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

/**
 * MODELO (capa Model de MVC): prueba eléctrica registrada en terreno.
 *
 * Relaciones:
 *   - usuario: autor de la prueba (@ManyToOne -> users.id).
 *
 * Los nombres de columnas replican la entidad Prueba de Room para que los
 * DTO de Retrofit se mapeen sin cambios.
 */
@Entity
@Table(
    name = "pruebas",
    indexes = {
        @Index(name = "idx_prueba_usuario", columnList = "usuarioId"),
        @Index(name = "idx_prueba_codigo_fecha", columnList = "codigoEquipo, fechaHora")
    }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Prueba {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "tipoEquipo", nullable = false, length = 80)
    private String tipoEquipo;

    @Column(name = "codigoEquipo", nullable = false, length = 80)
    private String codigoEquipo;

    @Column(name = "clienteInstalacion", nullable = false, length = 120)
    private String clienteInstalacion;

    @Column(nullable = false)
    private Double medicion1;

    @Column(nullable = false)
    private Double medicion2;

    @Column(nullable = false, length = 2000)
    private String observaciones;

    @Column(name = "fechaHora", nullable = false)
    private Long fechaHora;

    @Column(name = "rutaFoto", length = 500)
    private String rutaFoto;

    private Double latitud;

    private Double longitud;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
        name = "usuarioId",
        nullable = false,
        foreignKey = @ForeignKey(name = "fk_prueba_usuario")
    )
    @OnDelete(action = OnDeleteAction.RESTRICT)
    private Usuario usuario;
}
