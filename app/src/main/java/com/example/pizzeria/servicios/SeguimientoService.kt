package com.example.pizzeria.servicios

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.example.pizzeria.datos.ContenedorCompartido
import com.example.pizzeria.modelo.EstadoPedido
import java.util.concurrent.CopyOnWriteArrayList
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

// Started Service de seguimiento. Al iniciarse avisa "en camino" y, tras la demora simulada,
// avisa "llegó" y entrega el pedido. Corre en primer plano (notificación fija), así sigue
// funcionando aunque la app esté en segundo plano.
class SeguimientoService : Service() {

    // Main: el Service y las Activities comparten los mismos datos en memoria, sin concurrencia
    private val alcance = CoroutineScope(SupervisorJob() + Dispatchers.Main)

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val pedidoId = intent?.getIntExtra(EXTRA_PEDIDO_ID, -1) ?: -1
        crearCanal()
        // startForeground debe llamarse enseguida (Android exige hacerlo en 5 segundos)
        iniciarPrimerPlano(construir("Pedido #$pedidoId en camino", "Tu pedido va en camino. Te avisamos al llegar."))
        registrarAviso("en camino #$pedidoId")

        val pedido = ContenedorCompartido.instancia.pedidos.buscar(pedidoId)
        Log.i(TAG, "Inicio pedido=$pedidoId estado=${pedido?.estado}")
        if (pedido == null || pedido.estado != EstadoPedido.EN_CAMINO) {
            detenerPrimerPlano()
            stopSelf(startId)
            return START_NOT_STICKY
        }
        alcance.launch {
            delay(DEMORA_ENTREGA_MS)
            ContenedorCompartido.instancia.pedidos.entregar(pedido)
            notificar(ID_LLEGADA + pedidoId, construir("Pedido #$pedidoId llegó", "Que lo disfrutes."))
            registrarAviso("llegó #$pedidoId")
            detenerPrimerPlano()
            stopSelf(startId)
        }
        return START_NOT_STICKY
    }

    override fun onDestroy() {
        alcance.cancel()
        super.onDestroy()
    }

    private fun crearCanal() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val canal = NotificationChannel(CANAL, "Seguimiento de pedidos", NotificationManager.IMPORTANCE_DEFAULT)
        getSystemService(NotificationManager::class.java).createNotificationChannel(canal)
    }

    private fun construir(titulo: String, texto: String): Notification =
        NotificationCompat.Builder(this, CANAL)
            .setSmallIcon(android.R.drawable.ic_menu_send)
            .setContentTitle(titulo)
            .setContentText(texto)
            .setOngoing(false)
            .setAutoCancel(true)
            .build()

    private fun iniciarPrimerPlano(notificacion: Notification) {
        if (Build.VERSION.SDK_INT >= 34) {
            startForeground(ID_SEGUIMIENTO, notificacion, ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC)
        } else {
            startForeground(ID_SEGUIMIENTO, notificacion)
        }
    }

    @Suppress("DEPRECATION")
    private fun detenerPrimerPlano() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            stopForeground(STOP_FOREGROUND_REMOVE)
        } else {
            stopForeground(true)
        }
    }

    private fun registrarAviso(texto: String) {
        avisos += texto
        Log.i(TAG, "Aviso: $texto")
    }

    private fun notificar(id: Int, notificacion: Notification) {
        // Sin permiso POST_NOTIFICATIONS (Android 13+) la notificación no se muestra
        if (ContextCompat.checkSelfPermission(this, android.Manifest.permission.POST_NOTIFICATIONS) == android.content.pm.PackageManager.PERMISSION_GRANTED ||
            Build.VERSION.SDK_INT < 33
        ) {
            getSystemService(NotificationManager::class.java).notify(id, notificacion)
        }
    }

    companion object {
        const val EXTRA_PEDIDO_ID = "pedido_id"
        const val DEMORA_ENTREGA_MS = 15_000L
        private const val TAG = "SeguimientoService"

        // Avisos publicados en esta ejecución (p. ej. "en camino #1001"). Lo usan las pruebas para verificar la secuencia
        internal val avisos = CopyOnWriteArrayList<String>()
        private const val CANAL = "seguimiento_pedidos"
        private const val ID_SEGUIMIENTO = 1
        private const val ID_LLEGADA = 2000

        // Inicia el Service desde una Activity que está en primer plano
        fun iniciar(context: Context, pedidoId: Int) {
            val intent = Intent(context, SeguimientoService::class.java).putExtra(EXTRA_PEDIDO_ID, pedidoId)
            ContextCompat.startForegroundService(context, intent)
        }
    }
}
