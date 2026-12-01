package com.induztek.protocolos.view.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.History
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel as composeViewModel
import com.induztek.protocolos.viewmodels.EstadoConexionOficina
import com.induztek.protocolos.viewmodels.OficinaViewModel
import com.induztek.protocolos.viewmodels.PruebaViewModel

// Pantalla de Inicio de Induztek.
@Composable
fun HomeScreen(
    viewModel: PruebaViewModel,
    onNuevaPrueba: () -> Unit,
    onVerHistorial: () -> Unit,

    // Compose obtiene el ViewModel de Oficina para esta pantalla.
    oficinaViewModel: OficinaViewModel = composeViewModel()
) {
    // El contador viene de Room a través de PruebaViewModel.
    val total by viewModel.totalPruebas.collectAsStateWithLifecycle()

    // La pantalla observa el estado que publica el ViewModel de Oficina.
    // Cuando ese estado cambia, Compose actualiza el mensaje en pantalla.
    val estadoOficina by oficinaViewModel.estado.collectAsStateWithLifecycle()

    // La columna organiza los elementos de arriba hacia abajo.
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Los espacios flexibles de arriba y abajo centran el contenido.
        Spacer(modifier = Modifier.weight(1f))

        // Identificación de la app.
        Text(
            text = "INDUZTEK",
            style = MaterialTheme.typography.displaySmall,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = "Protocolos eléctricos",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.primary
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Registro de pruebas eléctricas en terreno",
            style = MaterialTheme.typography.bodyLarge,
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(40.dp))

        // Ejecuta la acción de navegación que abre el formulario.
        Button(
            onClick = onNuevaPrueba,
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(imageVector = Icons.Filled.Add, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Nueva prueba")
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Ejecuta la acción de navegación que abre el historial.
        OutlinedButton(
            onClick = onVerHistorial,
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(imageVector = Icons.Filled.History, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Ver historial")
        }

        Spacer(modifier = Modifier.height(12.dp))

        // El botón llama al ViewModel. El ViewModel usa el repositorio
        // para consultar a Oficina mediante Retrofit.
        OutlinedButton(
            onClick = { oficinaViewModel.consultar() },

            // Evita que el usuario lance otra consulta mientras espera.
            enabled = estadoOficina != EstadoConexionOficina.CONSULTANDO,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Comprobar conexión con Oficina")
        }

        // Muestra un mensaje según el estado publicado por el ViewModel.
        when (estadoOficina) {
            // Al entrar por primera vez, todavía no hay un mensaje que mostrar.
            EstadoConexionOficina.SIN_CONSULTAR -> Unit
            EstadoConexionOficina.CONSULTANDO -> Text("Consultando a Oficina…")
            EstadoConexionOficina.DISPONIBLE -> Text("Oficina disponible")
            EstadoConexionOficina.ERROR -> Text("No se pudo conectar con Oficina")
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Tarjeta con el total de pruebas guardadas en el dispositivo.
        Card(
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant
            ),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // La fila coloca el ícono y el título uno al lado del otro.
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Filled.Assignment,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Pruebas registradas",
                        style = MaterialTheme.typography.titleSmall
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                // El valor se actualiza cuando Room emite un nuevo total.
                Text(
                    text = "$total",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }

        Spacer(modifier = Modifier.weight(1f))
    }
}