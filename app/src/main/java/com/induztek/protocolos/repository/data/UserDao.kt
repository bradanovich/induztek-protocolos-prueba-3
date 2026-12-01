package com.induztek.protocolos.repository.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.induztek.protocolos.repository.models.User
import kotlinx.coroutines.flow.Flow

/** DAO de acceso a la tabla "users". */
@Dao
interface UserDao {


    // Lista los usuarios ordenados por nombre.
    @Query("SELECT * FROM users ORDER BY name ASC")
    fun getAllUsers(): Flow<List<User>>


    // Busca un usuario por ID; devuelve null si no existe.
    @Query("SELECT * FROM users WHERE id = :id")
    suspend fun getUserById(id: Int): User?


    // Busca un usuario cuyas credenciales coincidan; devuelve null si no hay coincidencia.
    @Query("SELECT * FROM users WHERE email = :email AND password = :password LIMIT 1")
    suspend fun login(email: String, password: String): User?


    // Inserta un usuario y devuelve el ID generado.
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertUser(user: User): Long


    // Actualiza solo la fila cuyo ID coincide.
    @Update
    suspend fun updateUser(user: User)


    // Elimina la fila correspondiente al usuario recibido.
    @Delete
    suspend fun deleteUser(user: User)
}
