package com.induztek.backend.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

/**
 * MODELO (capa Model de MVC): usuario de la aplicación.
 *
 * La relación con TipoUsuario es @ManyToOne y se traduce en la columna
 * tipoUsuarioId, igual que la FK de Room en la app Android.
 *
 * La contraseña se guarda en texto plano por ser un proyecto académico.
 * En un entorno real debe usarse BCrypt.
 */
@Entity
@Table(
    name = "users",
    uniqueConstraints = @UniqueConstraint(
        name = "uk_usuario_email",
        columnNames = "email"
    )
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false, length = 120)
    private String name;

    @Column(nullable = false, length = 160)
    private String email;

    @Column(nullable = false, length = 120)
    private String password;

    @Column(name = "profileImageUri", length = 500)
    private String profileImageUri;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
        name = "tipoUsuarioId",
        nullable = false,
        foreignKey = @ForeignKey(name = "fk_usuario_tipo")
    )
    @OnDelete(action = OnDeleteAction.RESTRICT)
    private TipoUsuario tipoUsuario;
}
