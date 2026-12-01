package com.induztek.protocolos.repository.remote

import retrofit2.http.GET
import retrofit2.http.Body
import retrofit2.http.POST

data class EstadoOficina(val estado: String)

interface OficinaApi {
    @GET("api/oficina/estado")
    suspend fun consultarEstado(): EstadoOficina

    // Envía el protocolo al controlador de Spring Boot.
    @POST("api/protocolos")
    suspend fun enviarProtocolo(@Body protocolo: ProtocoloOficina): ProtocoloOficina
}



// definimos la consulta a la API