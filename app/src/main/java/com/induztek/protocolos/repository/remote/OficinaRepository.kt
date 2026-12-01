package com.induztek.protocolos.repository.remote

class OficinaRepository(
    private val api: OficinaApi = RetrofitClient.oficinaApi
) {
    suspend fun consultarEstado(): EstadoOficina {
        return api.consultarEstado()
    }

    // El repositorio delega el envío a la interfaz de Retrofit.
    suspend fun enviarProtocolo(protocolo: ProtocoloOficina): ProtocoloOficina {
        return api.enviarProtocolo(protocolo)
    }
}