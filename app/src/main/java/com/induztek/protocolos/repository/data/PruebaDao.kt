package com.induztek.protocolos.repository.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.induztek.protocolos.repository.models.Prueba
import kotlinx.coroutines.flow.Flow

/** operaciones CRUD y consultas **/

@Dao  // indica que esta interfaz es un DAO (Data Access Object)
interface PruebaDao {

    // Inserta una prueba nueva
    @Insert(onConflict = OnConflictStrategy.ABORT) // si hay conflicto aborta
    suspend fun insertPrueba(prueba: Prueba): Long  //fun suspedida no bloquea el hilo principal

    // Lista las pruebas más recientes primero
    @Query("SELECT * FROM pruebas ORDER BY fechaHora DESC")
    fun getAllPruebas(): Flow<List<Prueba>>  // Flow obseva cambios en la base de datos

    // Cuenta las pruebas y actualiza el contador cuando cambia la tabla.
    @Query("SELECT COUNT(*) FROM pruebas")
    fun countPruebas(): Flow<Int>

    // Busca una prueba por ID; devuelve null si no existe.
    @Query("SELECT * FROM pruebas WHERE id = :id LIMIT 1")
    suspend fun getPruebaById(id: Long): Prueba?

    // Busca la prueba anterior del mismo equipo y la más cercana en el tiempo.
    @Query(
        "SELECT * FROM pruebas " +
            "WHERE codigoEquipo = :codigoEquipo AND fechaHora < :fechaHora " +
            "ORDER BY fechaHora DESC LIMIT 1")
    suspend fun getPreviousPrueba(codigoEquipo: String, fechaHora: Long): Prueba?

    // Actualiza solo la fila cuyo ID coincide con el objeto recibido.
    @Update
    suspend fun updatePrueba(prueba: Prueba) // funcion sujeta a uan corrutina

    // Elimina la fila correspondiente al objeto recibido.
    @Delete
    suspend fun deletePrueba(prueba: Prueba)
}
