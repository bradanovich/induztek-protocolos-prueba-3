package com.induztek.protocolos.repository.models

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Entidad de Room que representa la tabla "empresas".
 * Cada fila tiene un ID y un nombre.
 */
@Entity(
    // Convierte esta clase en la tabla "empresas" de SQLite.
    tableName = "empresas",

    // Indexa "nombre" y evita que se repitan nombres.
    indices = [Index(value = ["nombre"], unique = true)]
)
data class Empresa(
    // ID único; Room lo genera al guardar una empresa nueva.
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    // Columna que almacena el nombre de la empresa.
    val nombre: String
) {
    companion object {
        // Regla común usada para validar el largo del nombre.
        const val MAX_LARGO = 80
    }
}
