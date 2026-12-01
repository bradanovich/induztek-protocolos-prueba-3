package com.induztek.protocolos.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.induztek.protocolos.repository.remote.OficinaRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

enum class EstadoConexionOficina {
    SIN_CONSULTAR,
    CONSULTANDO,
    DISPONIBLE,
    ERROR
}

class OficinaViewModel : ViewModel() {
    private val repositorio = OficinaRepository()

    private val _estado = MutableStateFlow(EstadoConexionOficina.SIN_CONSULTAR)
    val estado = _estado.asStateFlow()

    fun consultar() {
        if (_estado.value == EstadoConexionOficina.CONSULTANDO) return

        _estado.value = EstadoConexionOficina.CONSULTANDO

        viewModelScope.launch {
            _estado.value = try {
                val respuesta = repositorio.consultarEstado()
                if (respuesta.estado == "disponible") {
                    EstadoConexionOficina.DISPONIBLE
                } else {
                    EstadoConexionOficina.ERROR
                }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                EstadoConexionOficina.ERROR
            }
        }
    }
}