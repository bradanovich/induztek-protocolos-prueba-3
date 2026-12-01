package com.induztek.protocolos.repository.models

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Entidad de Room que representa la tabla "tipo_usuarios".
 * Cada fila identifica un tipo de usuario, como Administrador o Técnico.
 */
@Entity(  // notacion que convierte una clase en una tabla room en SQLite
    // Convierte esta clase en la tabla "tipo_usuarios" de SQLite.
    tableName = "tipo_usuarios",

    // Indexa la columna y evita registrar dos veces el mismo tipo.
    indices = [Index(value = ["tipo_usuario"], unique = true)]
)
data class TipoUsuario(
    // Clave primaria; Room genera el ID al guardar un tipo nuevo.
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    // En Kotlin se llama tipoUsuario; en SQLite se guarda como tipo_usuario.
    @ColumnInfo(name = "tipo_usuario")
    val tipoUsuario: String
) {
    companion object {
        // Regla común usada para validar el largo del tipo de usuario.
        const val MAX_LARGO = 30
    }
}
