package com.example.pizzeria.receptores

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter

// Avisa cuando la batería queda baja o se recupera (ejercicio 1 de la guía del profesor).
// Registro dinámico: el repartidor necesita saber si debe conectar el cargador.
class BateriaReceiver(
    private val onCambio: (bateriaBaja: Boolean) -> Unit
) : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        when (intent.action) {
            Intent.ACTION_BATTERY_LOW -> onCambio(true)
            Intent.ACTION_BATTERY_OKAY -> onCambio(false)
        }
    }

    companion object {
        fun filtro(): IntentFilter = IntentFilter().apply {
            addAction(Intent.ACTION_BATTERY_LOW)
            addAction(Intent.ACTION_BATTERY_OKAY)
        }
    }
}
