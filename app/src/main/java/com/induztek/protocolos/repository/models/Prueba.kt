package com.induztek.protocolos.repository.models

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.ColumnInfo
import java.util.UUID

/** Defino la entidad Prueba. **/

// declaramos esta clase como entidad Room
@Entity(
    tableName = "pruebas",     // nombre de la tabla en SQLite
    foreignKeys = [            // lista de claves foraneas de esta tabla
        ForeignKey(            // define una restriccion de relación entre tablas
            entity = User::class,   // Entidad padra: User (tabla users)
            parentColumns = ["id"],
            childColumns = ["usuarioId"],
            onDelete = ForeignKey.RESTRICT, // impide eliminar un usuario si tiene pruebas
            onUpdate = ForeignKey.CASCADE // actualiza el id del usuario en cascada
        )
    ],
    indices = [Index(value = ["usuarioId"])]   // indice para la FK
)

// clase y sus campos
data class Prueba(   // data class representa cada registro de la tabla "pruebas"
    @PrimaryKey(autoGenerate = true)   // definomos clave primaria y room generara automaticamente un id
    val id: Long = 0L,   // 0 valor inicial por defecto -> tipo de dato en long

    // campos de la tabla "pruebas"
    val tipoEquipo: String,
    val codigoEquipo: String,
    val clienteInstalacion: String,
    val medicion1: Double,
    val medicion2: Double,
    val observaciones: String,
    val fechaHora: Long,

    val rutaFoto: String? = null,   // guarda la ruta o URI de la foto
    val latitud: Double? = null,
    val longitud: Double? = null,

    val usuarioId: Int,   // guarda el id del usuario que realizo la prueba
                         // se relaciona con User.id mediante la FK

    // Se genera al crear la prueba y se guarda junto con ella en Room.
    @ColumnInfo(defaultValue = "''")
    val idOficina: String = UUID.randomUUID().toString()
)
