package com.example.pizzeria.receptores

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.provider.Settings

// Avisa cuando se activa o desactiva el modo avión (ejercicio 5 de la guía del profesor).
// Con modo avión, los pedidos quedan pendientes de sincronizar (ver ConectividadReceiver).
class AvionReceiver(
    private val onCambio: (activado: Boolean) -> Unit
) : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_AIRPLANE_MODE_CHANGED) {
            onCambio(intent.getBooleanExtra("state", false))
        }
    }

    companion object {
        // Estado actual al abrir la pantalla: el broadcast solo llega cuando hay un cambio
        fun estaActivado(context: Context): Boolean =
            Settings.Global.getInt(context.contentResolver, Settings.Global.AIRPLANE_MODE_ON, 0) != 0

        fun filtro(): IntentFilter = IntentFilter(Intent.ACTION_AIRPLANE_MODE_CHANGED)
    }
}
