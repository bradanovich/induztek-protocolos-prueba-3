package com.induztek.protocolos.viewmodels

import android.app.Application
import android.database.sqlite.SQLiteConstraintException
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.induztek.protocolos.repository.data.AppDatabase
import com.induztek.protocolos.repository.models.Empresa
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
EmpresaViewModel funciona como intermediario entre la interfaz y la capa de datos.
Obtiene las empresas desde el DAO y las expone mediante un StateFlow.
También controla la creación de empresas, validando que el nombre no esté vacío ni supere el largo máximo.
Finalmente realiza la inserción mediante una corrutina y controla el error en caso de que la empresa ya exista

- obtiene las empresas desde room
- guarda eel estado que vera la intefaz
- valida y crea las empresas
 **/


// creamos el viewmodel para empresas
// pantalla -> empresaViewModel -> EmpresaDao -> Room
class EmpresaViewModel(application: Application) : AndroidViewModel(application) {

    // instaciamos el dao, con sus funciones y la base de datos
    private val empresaDao = AppDatabase.getDatabase(application).empresaDao()


    // Listar empresas
    // StateFlow -> actualiza automaticamente la lista
    // stateIn -> convierte el flow en un stateFlow (estado que la interfaz puede observar)
    // viewModelScope -> ejecuta la corrutina en el viewModel
    val empresas: StateFlow<List<Empresa>> = empresaDao.getAllEmpresas()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
                                          // mentiene el flijo activo mientras se observa en la interfaz

    // mensaje de error para mostrar en la interfaz
    private val _message = MutableStateFlow<String?>(null)
    val message: StateFlow<String?> = _message.asStateFlow()

    // limpia mensaje de error
    fun clearMessage() {
        _message.value = null
    }


    // crea una empresa
    fun crearEmpresa(nombre: String, onSuccess: () -> Unit) {
        val valor = nombre.trim()   // remueve espacios en blanco

        // valida que el nombre no este vacio
        if (valor.isEmpty()) {
            _message.value = "El nombre de la empresa es obligatorio"
            return
        }

        // valida que el nombre no sea muy largo
        if (valor.length > Empresa.MAX_LARGO) {
            _message.value = "El nombre no puede superar los ${Empresa.MAX_LARGO} caracteres"
            return
        }

        //
        viewModelScope.launch {
            try {
                withContext(Dispatchers.IO) {
                    empresaDao.insertEmpresa(Empresa(nombre = valor))
                }

                _message.value = null
                onSuccess()
            } catch (e: SQLiteConstraintException) {
                _message.value = "La empresa \"$valor\" ya existe"
            }
        }
    }
}
