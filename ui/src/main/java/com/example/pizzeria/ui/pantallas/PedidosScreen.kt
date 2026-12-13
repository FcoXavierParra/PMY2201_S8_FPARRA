package com.example.pizzeria.ui.pantallas

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.pizzeria.ui.FilaPedidoUi
import com.example.pizzeria.ui.componentes.ColumnaAdaptable
import com.example.pizzeria.ui.componentes.FilaPedido

// Listado de pedidos (LazyColumn). Cada fila tiene Actualizar, Cancelar y Compartir.
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PedidosScreen(
    filas: List<FilaPedidoUi>,
    mensaje: String?,
    alMostrado: () -> Unit,
    alActualizar: (Int) -> Unit,
    alCancelar: (Int) -> Unit,
    alCompartir: (Int) -> Unit,
    alVolver: () -> Unit
) {
    val estadoSnackbar = remember { SnackbarHostState() }
    LaunchedEffect(mensaje) {
        if (mensaje != null) {
            estadoSnackbar.showSnackbar(mensaje)
            alMostrado()
        }
    }
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Pedidos") },
                navigationIcon = { IconButton(onClick = alVolver) { Text("←") } }
            )
        },
        snackbarHost = { SnackbarHost(estadoSnackbar) }
    ) { padding ->
        if (filas.isEmpty()) {
            Column(Modifier.fillMaxSize().padding(padding).padding(24.dp)) {
                Text("Aún no hay pedidos. Crea uno desde Nuevo pedido.", style = MaterialTheme.typography.bodyLarge)
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentPadding = PaddingValues(vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(filas, key = { it.id }) { fila ->
                    ColumnaAdaptable {
                        FilaPedido(
                            fila = fila,
                            alActualizar = { alActualizar(fila.id) },
                            alCancelar = { alCancelar(fila.id) },
                            alCompartir = { alCompartir(fila.id) }
                        )
                    }
                }
            }
        }
    }
}
