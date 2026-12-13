package com.example.pizzeria.ui.pantallas

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.pizzeria.modelo.Vehiculo
import com.example.pizzeria.ui.FilaClienteUi
import com.example.pizzeria.ui.FilaRepartidorUi
import com.example.pizzeria.ui.componentes.CampoTexto
import com.example.pizzeria.ui.componentes.ColumnaAdaptable
import com.example.pizzeria.ui.FormularioRepartidor

// Clientes (lista), repartidores (lista y alta). Los campos del alta se validan al escribir.
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ClientesScreen(
    clientes: List<FilaClienteUi>,
    repartidores: List<FilaRepartidorUi>,
    mensaje: String?,
    alMostrado: () -> Unit,
    alAgregarRepartidor: (String, String, Vehiculo) -> Unit,
    alVolver: () -> Unit
) {
    var nombre by remember { mutableStateOf("") }
    var telefono by remember { mutableStateOf("") }
    var vehiculo by remember { mutableStateOf(Vehiculo.MOTO) }
    var tocado by remember { mutableStateOf(false) }
    val errorNombre = if (tocado) FormularioRepartidor.errorNombre(nombre) else null
    val errorTelefono = if (tocado) FormularioRepartidor.errorTelefono(telefono) else null

    val estadoSnackbar = remember { SnackbarHostState() }
    LaunchedEffect(mensaje) {
        if (mensaje != null) {
            estadoSnackbar.showSnackbar(mensaje)
            alMostrado()
        }
    }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Clientes y repartidores") }) },
        snackbarHost = { SnackbarHost(estadoSnackbar) }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item {
                ColumnaAdaptable {
                    Text("Nuevo repartidor", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(8.dp))
                    CampoTexto("Nombre", nombre, { nombre = it; tocado = true }, errorNombre)
                    Spacer(Modifier.height(8.dp))
                    CampoTexto("Teléfono", telefono, { telefono = it; tocado = true }, errorTelefono, KeyboardType.Phone)
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Vehiculo.entries.forEach { v ->
                            FilterChip(selected = vehiculo == v, onClick = { vehiculo = v }, label = { Text(v.etiqueta) })
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Button(
                        onClick = { alAgregarRepartidor(nombre, telefono, vehiculo); tocado = true },
                        enabled = errorNombre == null && errorTelefono == null && nombre.isNotBlank(),
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("Agregar repartidor") }
                }
            }
            item {
                ColumnaAdaptable { Text("Repartidores", style = MaterialTheme.typography.titleMedium) }
            }
            items(repartidores, key = { it.nombre }) { fila ->
                ColumnaAdaptable {
                    Card(Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(12.dp)) {
                            Text("${fila.nombre} · ${fila.estado}", style = MaterialTheme.typography.bodyLarge)
                            Text(fila.detalle, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
            item {
                ColumnaAdaptable { Text("Clientes", style = MaterialTheme.typography.titleMedium) }
            }
            items(clientes, key = { it.nombre + it.detalle }) { fila ->
                ColumnaAdaptable {
                    Card(Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(12.dp)) {
                            Text(fila.nombre, style = MaterialTheme.typography.bodyLarge)
                            Text(fila.detalle, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
            item {
                ColumnaAdaptable {
                    TextButton(onClick = alVolver, modifier = Modifier.fillMaxWidth()) { Text("Volver al inicio") }
                }
            }
        }
    }
}
