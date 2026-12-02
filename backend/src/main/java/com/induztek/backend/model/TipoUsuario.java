package com.induztek.backend.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * MODELO (capa Model de MVC): tipo de usuario o rol.
 *
 * Equivale a la entidad TipoUsuario de Room en la app Android.
 * Roles iniciales: Administrador y Técnico.
 */
@Entity
@Table(
    name = "tipo_usuarios",
    uniqueConstraints = @UniqueConstraint(
        name = "uk_tipo_usuario",
        columnNames = "tipo_usuario"
    )
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TipoUsuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "tipo_usuario", nullable = false, length = 30)
    private String tipoUsuario;
}
