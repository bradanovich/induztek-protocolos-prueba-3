package com.induztek.protocolos.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.induztek.protocolos.repository.models.Prueba
import com.induztek.protocolos.repository.remote.OficinaRepository
import com.induztek.protocolos.repository.remote.aProtocoloOficina
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

enum class EstadoEnvioOficina {
    PENDIENTE,
    ENVIANDO,
    ENVIADO,
    ERROR
}

class EnvioOficinaViewModel : ViewModel() {

    private val repositorio = OficinaRepository()

    private val _estado = MutableStateFlow(EstadoEnvioOficina.PENDIENTE)
    val estado = _estado.asStateFlow()

    fun enviar(prueba: Prueba) {
        // Evita que un segundo toque inicie otro envío mientras hay uno en curso.
        if (_estado.value == EstadoEnvioOficina.ENVIANDO) return

        _estado.value = EstadoEnvioOficina.ENVIANDO

        viewModelScope.launch {
            _estado.value = try {
                // Convertimos la prueba de Room usando el ID que ya tiene guardado.
                val protocolo = prueba.aProtocoloOficina(prueba.idOficina)

                // Esperamos la respuesta de Spring Boot antes de confirmar el envío.
                repositorio.enviarProtocolo(protocolo)
                EstadoEnvioOficina.ENVIADO
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                // La prueba sigue en Room y se puede volver a enviar.
                EstadoEnvioOficina.ERROR
            }
        }
    }
}