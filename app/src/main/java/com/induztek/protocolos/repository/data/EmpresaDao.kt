package com.induztek.protocolos.repository.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.induztek.protocolos.repository.models.Empresa  // importamos models
import kotlinx.coroutines.flow.Flow // importamos corrutinas y sus estados Flow

/** DAO de acceso a la tabla "empresas". */
@Dao
interface EmpresaDao {

    // Consulta todas las empresas ordenadas alfabéticamente por nombre.
    // Flow vuelve a emitir la lista cuando la tabla cambia.
    @Query("SELECT * FROM empresas ORDER BY nombre ASC")
    fun getAllEmpresas(): Flow<List<Empresa>>

    // Inserta una empresa y devuelve el ID generado.
    // ABORT cancela la operación si se repite un nombre único.
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertEmpresa(empresa: Empresa): Long
}
