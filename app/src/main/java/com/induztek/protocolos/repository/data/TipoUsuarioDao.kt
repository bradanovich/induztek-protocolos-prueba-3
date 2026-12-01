package com.induztek.protocolos.repository.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.induztek.protocolos.repository.models.TipoUsuario
import kotlinx.coroutines.flow.Flow

/** DAO de acceso a la tabla "tipo_usuarios". */
@Dao
interface TipoUsuarioDao {


    // Lista los tipos ordenados por ID; Flow reacciona a cambios en la tabla.
    @Query("SELECT * FROM tipo_usuarios ORDER BY id ASC")
    fun getAll(): Flow<List<TipoUsuario>>

    // Busca un tipo por ID; devuelve null si no existe.
    @Query("SELECT * FROM tipo_usuarios WHERE id = :id")
    suspend fun getById(id: Int): TipoUsuario?


    // Inserta un tipo y devuelve el ID generado; ABORT evita conflictos.
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(tipo: TipoUsuario): Long


    // Actualiza la fila cuyo ID coincide con el objeto recibido.
    @Update
    suspend fun update(tipo: TipoUsuario)

    // Elimina la fila correspondiente al objeto recibido.
    @Delete
    suspend fun delete(tipo: TipoUsuario)
}
