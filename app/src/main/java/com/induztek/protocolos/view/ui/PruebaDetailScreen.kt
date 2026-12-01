package com.induztek.protocolos.view.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel as composeViewModel
import coil.compose.AsyncImage
import com.induztek.protocolos.repository.models.Prueba
import com.induztek.protocolos.view.utils.EstadoRecurso
import com.induztek.protocolos.view.utils.formatearFechaHora
import com.induztek.protocolos.view.utils.formatearMedicion
import com.induztek.protocolos.viewmodels.EnvioOficinaViewModel
import com.induztek.protocolos.viewmodels.EstadoEnvioOficina
import com.induztek.protocolos.viewmodels.PruebaViewModel
import com.induztek.protocolos.viewmodels.UserViewModel

@Composable
fun PruebaDetailScreen(
    viewModel: PruebaViewModel,
    userViewModel: UserViewModel,
    idPrueba: Long,
    onComparar: () -> Unit,
    envioOficina: EnvioOficinaViewModel = composeViewModel()
) {
    var prueba by remember { mutableStateOf<Prueba?>(null) }
    var cargando by remember { mutableStateOf(true) }

    val usuarios by userViewModel.users.collectAsStateWithLifecycle()

    // Observamos el resultado del envío para actualizar el botón y el mensaje.
    val estadoEnvio by envioOficina.estado.collectAsStateWithLifecycle()

    // Relacionamos el ID del usuario con su nombre para mostrar el autor.
    val nombreUsuario = usuarios.associate { it.id to it.name }

    // Cargamos desde Room la prueba seleccionada en el historial.
    LaunchedEffect(idPrueba) {
        cargando = true
        prueba = viewModel.getPrueba(idPrueba)
        cargando = false
    }

    val datos = prueba

    if (cargando) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator()
        }
        return
    }

    if (datos == null) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Text("No se encontró la prueba.")
        }
        return
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        // Encabezado con el código y el tipo de equipo.
        Text(
            text = datos.codigoEquipo,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = datos.tipoEquipo,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.primary
        )

        Spacer(Modifier.height(16.dp))

        // Datos técnicos que quedaron guardados en Room.
        FilaDato("Empresa", datos.clienteInstalacion)
        FilaDato("Fecha y hora", formatearFechaHora(datos.fechaHora))
        FilaDato("Medición 1", formatearMedicion(datos.medicion1))
        FilaDato("Medición 2", formatearMedicion(datos.medicion2))
        FilaDato("Observaciones", datos.observaciones.ifBlank { "Sin observaciones" })
        FilaDato(
            "Registrada por",
            nombreUsuario[datos.usuarioId] ?: "Usuario #${datos.usuarioId}"
        )

        Spacer(Modifier.height(16.dp))
        HorizontalDivider()
        Spacer(Modifier.height(16.dp))

        // Mostramos la foto local cuando la prueba tiene una registrada.
        if (datos.rutaFoto != null) {
            AsyncImage(
                model = datos.rutaFoto,
                contentDescription = "Foto de la prueba",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.dp)
                    .clip(RoundedCornerShape(12.dp))
            )
            Spacer(Modifier.height(8.dp))
            EstadoRecurso(
                icono = Icons.Filled.CheckCircle,
                texto = "Foto registrada",
                capturado = true
            )
        } else {
            EstadoRecurso(
                icono = Icons.Filled.CameraAlt,
                texto = "Sin foto registrada",
                capturado = false
            )
        }

        Spacer(Modifier.height(12.dp))

        // La ubicación se muestra cuando tenemos ambas coordenadas.
        val lat = datos.latitud
        val lng = datos.longitud

        if (lat != null && lng != null) {
            EstadoRecurso(
                icono = Icons.Filled.CheckCircle,
                texto = "Ubicación registrada (${"%.5f".format(lat)}, ${"%.5f".format(lng)})",
                capturado = true
            )
        } else {
            EstadoRecurso(
                icono = Icons.Filled.LocationOn,
                texto = "Sin ubicación registrada",
                capturado = false
            )
        }

        Spacer(Modifier.height(24.dp))

        Button(
            onClick = onComparar,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Comparar anterior", fontWeight = FontWeight.Bold)
        }

        Spacer(Modifier.height(8.dp))

        // El ViewModel convierte esta prueba y la envía con Retrofit.
        Button(
            onClick = { envioOficina.enviar(datos) },
            enabled = estadoEnvio != EstadoEnvioOficina.ENVIANDO,
            modifier = Modifier.fillMaxWidth()
        ) {
            val textoBoton = if (estadoEnvio == EstadoEnvioOficina.ERROR) {
                "Reintentar envío"
            } else {
                "Enviar a Oficina"
            }
            Text(textoBoton)
        }

        // Mostramos el resultado de la petición a Spring Boot.
        when (estadoEnvio) {
            EstadoEnvioOficina.PENDIENTE -> Unit
            EstadoEnvioOficina.ENVIANDO -> Text("Enviando protocolo…")
            EstadoEnvioOficina.ENVIADO -> {
                Text("Protocolo recibido en Oficina")
                // Con este ID podemos consultar la misma prueba en el servidor.
                Text("ID de Oficina: ${datos.idOficina}")
            }
            EstadoEnvioOficina.ERROR -> {
                Text("El envío falló. La prueba sigue guardada en este dispositivo.")
            }
        }
    }
}

// Reutilizamos la presentación de cada etiqueta y su valor.
@Composable
private fun FilaDato(etiqueta: String, valor: String) {
    Column(modifier = Modifier.padding(bottom = 8.dp)) {
        Text(
            text = etiqueta,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = valor,
            style = MaterialTheme.typography.bodyLarge
        )
    }
}