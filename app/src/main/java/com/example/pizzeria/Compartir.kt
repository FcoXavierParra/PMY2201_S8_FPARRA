package com.example.pizzeria

import android.content.Context
import android.content.Intent
import com.example.pizzeria.modelo.Pedido
import com.example.pizzeria.utils.formatearPesos

// Intent implícito: envía el resumen de un pedido a cualquier app que sepa recibir texto
fun compartirPedido(context: Context, pedido: Pedido) {
    val envio = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_SUBJECT, "Pedido #${pedido.id} · Pancho's Pizzería")
        putExtra(Intent.EXTRA_TEXT, resumenPedido(pedido))
    }
    context.startActivity(Intent.createChooser(envio, "Compartir pedido"))
}

// Texto del pedido: cliente, productos, total y enlace de confirmación (pizzeria://pedido/{id})
fun resumenPedido(pedido: Pedido): String = buildString {
    appendLine("Pedido #${pedido.id} · ${pedido.estado.etiqueta}")
    appendLine("Cliente: ${pedido.cliente.nombre} (${pedido.cliente.telefono})")
    appendLine("Dirección: ${pedido.cliente.direccion}")
    pedido.productos.groupingBy { it.nombre }.eachCount().forEach { (nombre, cantidad) ->
        appendLine("- $cantidad x $nombre")
    }
    appendLine("Total: ${formatearPesos(pedido.calcularTotal().total)}")
    append("Confirmación: pizzeria://pedido/${pedido.id}")
}
