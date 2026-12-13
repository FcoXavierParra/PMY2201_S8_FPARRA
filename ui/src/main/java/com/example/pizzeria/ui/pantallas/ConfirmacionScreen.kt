package com.example.pizzeria.ui.pantallas

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.pizzeria.ui.FilaPedidoUi
import com.example.pizzeria.ui.componentes.ColumnaAdaptable

// Se abre desde el enlace pizzeria://pedido/{id} (intent filter de ConfirmacionPedidoActivity)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ConfirmacionScreen(
    titulo: String,
    pedido: FilaPedidoUi?,
    alVolver: () -> Unit
) {
    Scaffold(topBar = { TopAppBar(title = { Text("Confirmación") }) }) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).padding(24.dp)) {
            ColumnaAdaptable {
                Text(titulo, style = MaterialTheme.typography.titleLarge)
                Spacer(Modifier.height(12.dp))
                if (pedido != null) {
                    Text("Cliente: ${pedido.titulo}", style = MaterialTheme.typography.bodyLarge)
                    Text("Estado: ${pedido.descripcion}", style = MaterialTheme.typography.bodyLarge)
                    Text("Total: ${pedido.total}", style = MaterialTheme.typography.bodyLarge)
                }
                Spacer(Modifier.height(24.dp))
                Button(onClick = alVolver, modifier = Modifier.fillMaxWidth()) { Text("Volver al inicio") }
            }
        }
    }
}
