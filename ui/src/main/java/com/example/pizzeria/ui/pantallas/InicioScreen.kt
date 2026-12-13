package com.example.pizzeria.ui.pantallas

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.pizzeria.ui.EstadoSistemaUi
import com.example.pizzeria.ui.R
import com.example.pizzeria.ui.ResumenUi
import com.example.pizzeria.ui.componentes.ColumnaAdaptable

// Pantalla principal: logotipo, resumen breve y botones de navegación (intents explícitos en la Activity)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InicioScreen(
    resumen: ResumenUi?,
    sistema: EstadoSistemaUi,
    alPedidos: () -> Unit,
    alNuevoPedido: () -> Unit,
    alClientes: () -> Unit
) {
    Scaffold(topBar = { TopAppBar(title = { Text("Pancho's Pizzería") }) }) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).padding(vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            ColumnaAdaptable {
                Image(
                    painter = painterResource(R.drawable.logo_pizzeria),
                    contentDescription = "Logotipo de la pizzería",
                    modifier = Modifier.size(120.dp)
                )
                Spacer(Modifier.height(12.dp))
                Text(
                    text = "Pedidos a domicilio: registra clientes, arma pedidos y sigue a tus repartidores.",
                    style = MaterialTheme.typography.bodyLarge,
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                )
                Spacer(Modifier.height(12.dp))
                Text(
                    text = if (resumen == null) "Cargando resumen..." else
                        "Pendientes: ${resumen.pendientes} · En camino: ${resumen.enCamino} · " +
                            "Entregados: ${resumen.entregados} · Repartidores libres: ${resumen.repartidoresLibres}",
                    style = MaterialTheme.typography.bodyMedium
                )
                Spacer(Modifier.height(8.dp))
                // Estado del equipo (Broadcast Receivers): batería, modo avión y hora actual
                Text(text = "Hora: ${sistema.hora}", style = MaterialTheme.typography.bodySmall)
                if (sistema.bateriaBaja) {
                    Text(
                        text = "Batería baja: conecta el cargador antes de salir a repartir.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
                if (sistema.modoAvion) {
                    Text(
                        text = "Modo avión activo: los pedidos se guardan y se sincronizan al volver a la red.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
                Spacer(Modifier.height(24.dp))
                Column(verticalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                    Button(onClick = alPedidos, modifier = Modifier.fillMaxWidth()) { Text("Pedidos") }
                    Button(onClick = alNuevoPedido, modifier = Modifier.fillMaxWidth()) { Text("Nuevo pedido") }
                    Button(onClick = alClientes, modifier = Modifier.fillMaxWidth()) { Text("Clientes y repartidores") }
                }
            }
        }
    }
}
