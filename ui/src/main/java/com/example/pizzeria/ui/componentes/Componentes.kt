package com.example.pizzeria.ui.componentes

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.pizzeria.ui.FilaPedidoUi

// Ancho máximo del contenido: en tablets el contenido se centra en vez de estirarse
val AnchoMaximoContenido = 600.dp

@Composable
fun CampoTexto(
    etiqueta: String,
    valor: String,
    alCambiar: (String) -> Unit,
    error: String?,
    teclado: KeyboardType = KeyboardType.Text
) {
    OutlinedTextField(
        value = valor,
        onValueChange = alCambiar,
        label = { Text(etiqueta) },
        isError = error != null,
        supportingText = { if (error != null) Text(error) },
        keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = teclado),
        singleLine = true,
        modifier = Modifier.fillMaxWidth().testTag("campo_$etiqueta")
    )
}

// Padding reducido: en teléfonos angostos los rótulos deben caber en una línea
private val BotonCompacto = PaddingValues(horizontal = 8.dp, vertical = 10.dp)

// Tarjeta de un pedido: título (cliente), descripción (estado) y acciones
@Composable
fun FilaPedido(
    fila: FilaPedidoUi,
    alActualizar: () -> Unit,
    alCancelar: () -> Unit,
    alCompartir: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(text = "#${fila.id} · ${fila.titulo}", style = MaterialTheme.typography.titleMedium)
            Text(text = fila.descripcion, style = MaterialTheme.typography.bodyMedium)
            Text(text = "Total ${fila.total}", style = MaterialTheme.typography.bodySmall)
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                Button(onClick = alActualizar, enabled = fila.puedeActualizar, modifier = Modifier.weight(1f), contentPadding = BotonCompacto) {
                    Text("Actualizar", maxLines = 1, softWrap = false)
                }
                OutlinedButton(onClick = alCancelar, enabled = fila.puedeCancelar, modifier = Modifier.weight(1f), contentPadding = BotonCompacto) {
                    Text("Cancelar", maxLines = 1, softWrap = false)
                }
                OutlinedButton(onClick = alCompartir, modifier = Modifier.weight(1f), contentPadding = BotonCompacto) {
                    Text("Compartir", maxLines = 1, softWrap = false)
                }
            }
        }
    }
}

// Columna centrada con ancho máximo, para que la UI se vea bien en teléfono y tablet
@Composable
fun ColumnaAdaptable(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .widthIn(max = AnchoMaximoContenido),
        horizontalAlignment = Alignment.CenterHorizontally,
        content = { content() }
    )
}
