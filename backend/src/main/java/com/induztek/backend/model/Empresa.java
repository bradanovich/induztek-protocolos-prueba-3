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
 * MODELO (capa Model de MVC): empresa cliente.
 *
 * En la app Android la prueba guarda el NOMBRE de la empresa en
 * clienteInstalacion, no una FK. Aquí se mantiene el mismo criterio.
 */
@Entity
@Table(
    name = "empresas",
    uniqueConstraints = @UniqueConstraint(
        name = "uk_empresa_nombre",
        columnNames = "nombre"
    )
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Empresa {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false, length = 80)
    private String nombre;
}
