package com.example.pizzeria.receptores

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// Mantiene la hora de la pantalla de inicio al día (ejercicio 3 de la guía del profesor).
// ACTION_TIME_TICK solo llega con registro dinámico, por eso se registra en la Activity.
class HoraReceiver(
    private val onCambio: (hora: String) -> Unit
) : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        when (intent.action) {
            Intent.ACTION_TIME_TICK,
            Intent.ACTION_TIME_CHANGED,
            Intent.ACTION_TIMEZONE_CHANGED -> onCambio(horaActual())
        }
    }

    companion object {
        fun horaActual(): String = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())

        fun filtro(): IntentFilter = IntentFilter().apply {
            addAction(Intent.ACTION_TIME_TICK)
            addAction(Intent.ACTION_TIME_CHANGED)
            addAction(Intent.ACTION_TIMEZONE_CHANGED)
        }
    }
}
