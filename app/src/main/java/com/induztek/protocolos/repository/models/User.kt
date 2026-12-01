package com.induztek.protocolos.repository.models

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Entidad de Room que representa la tabla "users".
 * Cada usuario tiene un tipo relacionado mediante tipoUsuarioId.
 */
@Entity(
    // Convierte esta clase en la tabla "users" de SQLite.
    tableName = "users",

    // Define la relación entre User y TipoUsuario.
    foreignKeys = [
        ForeignKey(
            // La tabla padre de la relación es TipoUsuario.
            entity = TipoUsuario::class,
            // Columna principal referenciada: TipoUsuario.id.
            parentColumns = ["id"],
            // Columna de User que guarda esa referencia.
            childColumns = ["tipoUsuarioId"],
            // Impide borrar un tipo que todavía usa algún usuario.
            onDelete = ForeignKey.RESTRICT,
            // Si cambia el ID padre, actualiza la referencia relacionada.
            onUpdate = ForeignKey.CASCADE
        )
    ],

    // El email no se puede repetir y tipoUsuarioId queda indexado para búsquedas.
    indices = [
        Index(value = ["email"], unique = true),
        Index(value = ["tipoUsuarioId"])
    ]
)

// Cada objeto User representa una fila de la tabla "users".
data class User(
    // Room genera el ID al guardar un usuario nuevo.
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    // Nombre visible del usuario.
    val name: String,
    // Correo único usado para identificar o iniciar sesión.
    val email: String,
    // Contraseña asociada al usuario.
    val password: String,
    // URI opcional de la imagen de perfil.
    val profileImageUri: String? = null,
    // Clave foránea que apunta a TipoUsuario.id.
    val tipoUsuarioId: Int
)
