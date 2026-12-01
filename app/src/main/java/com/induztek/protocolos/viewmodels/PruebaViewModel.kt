package com.induztek.protocolos.viewmodels

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.induztek.protocolos.repository.data.AppDatabase
import com.induztek.protocolos.repository.models.Prueba
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** punto de comunicación de las pantallas con el DAO,
 expone historial y contador ccomo estados visibles y
 tiene funciones para cargar, guardar y eliminar pruebas **/


// herencia y acceso al DAO
class PruebaViewModel(application: Application) : AndroidViewModel(application) {
    private val pruebaDao = AppDatabase.getDatabase(application).pruebaDao()
    // Con AppDatabase obtenemos el DAO que usaremos para trabajar con pruebas.

    // historial
    // Expone una lista actualizada; llama a getAllPruebas() del pruebaDao.
    val pruebas: StateFlow<List<Prueba>> = pruebaDao.getAllPruebas()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // contador
    // Expone la cantidad total actualizada; llama a countPruebas() del pruebaDao.
    val totalPruebas: StateFlow<Int> = pruebaDao.countPruebas()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    // Busca una prueba por ID para mostrarla o editarla.
    suspend fun getPrueba(id: Long): Prueba? = withContext(Dispatchers.IO) {
        pruebaDao.getPruebaById(id)
    }

    // Busca la prueba anterior del mismo equipo.
    suspend fun getPreviousPrueba(codigoEquipo: String, fechaHora: Long): Prueba? =
        withContext(Dispatchers.IO) { // ejecutamos en un hilo separado
            pruebaDao.getPreviousPrueba(codigoEquipo, fechaHora) // llamamos al dao
        }

    // Guarda o actualiza Prueba
    fun savePrueba(   // resive parametros de entrada
        id: Long,
        tipoEquipo: String,
        codigoEquipo: String,
        clienteInstalacion: String,
        medicion1: Double,
        medicion2: Double,
        observaciones: String,
        fechaHora: Long,
        rutaFoto: String?,
        latitud: Double?,
        longitud: Double?,
        usuarioId: Int
    ) {
        // Ejecuta la operación de base de datos sin bloquear la interfaz.
        viewModelScope.launch(Dispatchers.IO) {
            // Construye el objeto con los datos recibidos del formulario.
            val prueba = Prueba(
                id = id,
                tipoEquipo = tipoEquipo,
                codigoEquipo = codigoEquipo,
                clienteInstalacion = clienteInstalacion,
                medicion1 = medicion1,
                medicion2 = medicion2,
                observaciones = observaciones,
                fechaHora = fechaHora,
                rutaFoto = rutaFoto,
                latitud = latitud,
                longitud = longitud,
                usuarioId = usuarioId
            )
            if (id == 0L) {
                // La prueba nueva se guarda con el idOficina que generó Prueba.
                pruebaDao.insertPrueba(prueba)
            } else {
                // Recuperamos la prueba guardada para conservar su idOficina.
                val existente = pruebaDao.getPruebaById(id) ?: return@launch

                // Guardamos los campos editados con el mismo identificador de Oficina.
                pruebaDao.updatePrueba(prueba.copy(idOficina = existente.idOficina))
            }
        }
    }

    // Elimina la prueba recibida.
    fun deletePrueba(prueba: Prueba) {
        viewModelScope.launch(Dispatchers.IO) {
            pruebaDao.deletePrueba(prueba)
        }
    }
}
