package com.example.pizzeria.ui.pantallas

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.pizzeria.modelo.Producto
import com.example.pizzeria.ui.Campo
import com.example.pizzeria.ui.EstadoFormulario
import com.example.pizzeria.ui.componentes.CampoTexto
import com.example.pizzeria.ui.componentes.ColumnaAdaptable

// Formulario de pedido: campos con validación en tiempo real. La pantalla solo muestra el estado que recibe.
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NuevoPedidoScreen(
    estado: EstadoFormulario?,
    catalogo: List<Producto>,
    mensaje: String?,
    alCambiar: (Campo, String) -> Unit,
    alElegirProducto: (Producto) -> Unit,
    alConfirmar: () -> Unit,
    puedeCompartir: Boolean,
    alCompartir: () -> Unit,
    alMostrado: () -> Unit,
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
        topBar = { TopAppBar(title = { Text("Nuevo pedido") }) },
        snackbarHost = { SnackbarHost(estadoSnackbar) }
    ) { padding ->
        if (estado == null) return@Scaffold
        val datos = estado.datos
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(vertical = 16.dp),
            horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally
        ) {
            ColumnaAdaptable {
                CampoTexto("Nombre", datos.nombre, { alCambiar(Campo.NOMBRE, it) }, estado.errorDe(Campo.NOMBRE))
                Spacer(Modifier.height(8.dp))
                CampoTexto("Teléfono", datos.telefono, { alCambiar(Campo.TELEFONO, it) }, estado.errorDe(Campo.TELEFONO), KeyboardType.Phone)
                Spacer(Modifier.height(8.dp))
                CampoTexto("Correo", datos.correo, { alCambiar(Campo.CORREO, it) }, estado.errorDe(Campo.CORREO), KeyboardType.Email)
                Spacer(Modifier.height(8.dp))
                CampoTexto("Dirección de entrega", datos.direccion, { alCambiar(Campo.DIRECCION, it) }, estado.errorDe(Campo.DIRECCION))
                Spacer(Modifier.height(16.dp))

                Text("Producto", style = MaterialTheme.typography.titleSmall)
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState())
                ) {
                    catalogo.forEach { producto ->
                        FilterChip(
                            selected = datos.producto == producto,
                            onClick = { alElegirProducto(producto) },
                            label = { Text(producto.nombre) }
                        )
                    }
                }
                estado.errorDe(Campo.PRODUCTO)?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                Spacer(Modifier.height(8.dp))
                CampoTexto("Cantidad", datos.cantidad, { alCambiar(Campo.CANTIDAD, it) }, estado.errorDe(Campo.CANTIDAD), KeyboardType.Number)
                Spacer(Modifier.height(24.dp))

                Button(
                    onClick = alConfirmar,
                    enabled = !estado.errores.hayErrores,
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Confirmar pedido") }
                if (puedeCompartir) {
                    Spacer(Modifier.height(8.dp))
                    OutlinedButton(onClick = alCompartir, modifier = Modifier.fillMaxWidth()) {
                        Text("Compartir último pedido")
                    }
                }
                Spacer(Modifier.height(8.dp))
                TextButton(onClick = alVolver, modifier = Modifier.fillMaxWidth()) { Text("Volver al inicio") }
            }
        }
    }
}
