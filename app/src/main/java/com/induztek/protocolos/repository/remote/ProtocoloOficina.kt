package com.induztek.protocolos.repository.remote

import com.induztek.protocolos.repository.models.Prueba

// Estos campos tienen los mismos nombres que el record Protocolo de Spring Boot.
// Gson los convertirá a JSON cuando Retrofit haga el envío.
data class ProtocoloOficina(
    val id: String,
    val tipoEquipo: String,
    val codigoEquipo: String,
    val clienteInstalacion: String,
    val medicion1: Double,
    val medicion2: Double,
    val observaciones: String,
    val fechaHora: Long,
    val latitud: Double?,
    val longitud: Double?,
    val usuarioId: Int
)

// Convierte una prueba guardada en Room al formato que espera el servidor.
fun Prueba.aProtocoloOficina(idOficina: String): ProtocoloOficina {
    return ProtocoloOficina(
        id = idOficina,
        tipoEquipo = this.tipoEquipo,
        codigoEquipo = this.codigoEquipo,
        clienteInstalacion = this.clienteInstalacion,
        medicion1 = this.medicion1,
        medicion2 = this.medicion2,
        observaciones = this.observaciones,
        fechaHora = this.fechaHora,
        latitud = this.latitud,
        longitud = this.longitud,
        usuarioId = this.usuarioId
    )
}