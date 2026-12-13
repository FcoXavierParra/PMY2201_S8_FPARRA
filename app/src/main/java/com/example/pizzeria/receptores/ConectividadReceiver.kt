@file:Suppress("DEPRECATION")

package com.example.pizzeria.receptores

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.NetworkInfo
import android.net.wifi.WifiManager
import android.util.Log
import android.widget.Toast
import com.example.pizzeria.datos.ContenedorCompartido
import com.example.pizzeria.modelo.EstadoPedido

// Broadcast Receiver registrado en tiempo de ejecución (MainActivity). Cuando el dispositivo
// se conecta a una red Wi-Fi, avisa que hay pedidos por sincronizar.
class ConectividadReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != ACCION) return
        val conectada = wifiConectada(context, intent)
        // Solo avisa en la transición a "conectada", no en cada cambio de estado
        if (conectada && !wifiActiva) {
            val pendientes = ContenedorCompartido.instancia.pedidos.pedidos()
                .count { it.estado == EstadoPedido.PENDIENTE }
            val texto = "Wi-Fi conectada: $pendientes pedidos pendientes para sincronizar"
            Log.i(TAG, texto)
            Toast.makeText(context, texto, Toast.LENGTH_LONG).show()
        }
        wifiActiva = conectada
    }

    // El broadcast trae el estado de la red. Si no viene, se consulta ConnectivityManager
    @Suppress("DEPRECATION")
    private fun wifiConectada(context: Context, intent: Intent): Boolean {
        val info = intent.getParcelableExtra<NetworkInfo>(WifiManager.EXTRA_NETWORK_INFO)
        if (info != null) {
            return info.type == ConnectivityManager.TYPE_WIFI && info.isConnected
        }
        val conectividad = context.getSystemService(ConnectivityManager::class.java)
        val red = conectividad.activeNetwork ?: return false
        return conectividad.getNetworkCapabilities(red)?.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) == true
    }

    companion object {
        const val ACCION = WifiManager.NETWORK_STATE_CHANGED_ACTION
        private const val TAG = "ConectividadReceiver"
        private var wifiActiva = false
    }
}
