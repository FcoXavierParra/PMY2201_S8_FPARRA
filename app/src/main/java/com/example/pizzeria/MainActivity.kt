package com.example.pizzeria

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.getValue
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import com.example.pizzeria.datos.ContenedorCompartido
import com.example.pizzeria.receptores.AvionReceiver
import com.example.pizzeria.receptores.BateriaReceiver
import com.example.pizzeria.receptores.ConectividadReceiver
import com.example.pizzeria.receptores.HoraReceiver
import com.example.pizzeria.ui.EstadoSistemaUi
import com.example.pizzeria.ui.FabricaViewModels
import com.example.pizzeria.ui.InicioViewModel
import com.example.pizzeria.ui.pantallas.InicioScreen
import com.example.pizzeria.ui.theme.PizzeriaTheme

// Pantalla de inicio. Navega con intents explícitos y registra en tiempo de ejecución el receptor de Wi-Fi.
class MainActivity : ComponentActivity() {

    private val viewModel: InicioViewModel by viewModels {
        FabricaViewModels(ContenedorCompartido.instancia)
    }

    private val receptor = ConectividadReceiver()

    // Receivers del ejercicio del profesor: batería baja, modo avión y reloj. Se registran en onStart
    private val receptorBateria = BateriaReceiver { viewModel.bateria(it) }
    private val receptorAvion = AvionReceiver { viewModel.modoAvion(it) }
    private val receptorHora = HoraReceiver { viewModel.hora(it) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            PizzeriaTheme {
                val permisoNotificaciones = rememberPermisoNotificaciones()
                LaunchedEffect(Unit) { permisoNotificaciones() }
                val resumen by viewModel.resumen.observeAsState()
                val sistema by viewModel.sistema.observeAsState(EstadoSistemaUi())
                InicioScreen(
                    resumen = resumen,
                    sistema = sistema,
                    alPedidos = { startActivity(Intent(this, PedidosActivity::class.java)) },
                    alNuevoPedido = { startActivity(Intent(this, NuevoPedidoActivity::class.java)) },
                    alClientes = { startActivity(Intent(this, ClientesActivity::class.java)) }
                )
            }
        }
    }

    override fun onStart() {
        super.onStart()
        // Registro dinámico: desde Android 7 los receptores del manifest no reciben cambios de conectividad
        ContextCompat.registerReceiver(
            this, receptor, IntentFilter(ConectividadReceiver.ACCION), ContextCompat.RECEIVER_NOT_EXPORTED
        )
        ContextCompat.registerReceiver(
            this, receptorBateria, BateriaReceiver.filtro(), ContextCompat.RECEIVER_NOT_EXPORTED
        )
        ContextCompat.registerReceiver(
            this, receptorAvion, AvionReceiver.filtro(), ContextCompat.RECEIVER_NOT_EXPORTED
        )
        ContextCompat.registerReceiver(
            this, receptorHora, HoraReceiver.filtro(), ContextCompat.RECEIVER_NOT_EXPORTED
        )
        // Estado inicial: los broadcasts solo avisan cuando hay un cambio
        viewModel.modoAvion(AvionReceiver.estaActivado(this))
        viewModel.hora(HoraReceiver.horaActual())
    }

    override fun onStop() {
        unregisterReceiver(receptor)
        unregisterReceiver(receptorBateria)
        unregisterReceiver(receptorAvion)
        unregisterReceiver(receptorHora)
        super.onStop()
    }

    override fun onResume() {
        super.onResume()
        viewModel.refrescar()
    }
}

// Pide permiso de notificaciones (Android 13+) la primera vez que se abre la app
@androidx.compose.runtime.Composable
private fun rememberPermisoNotificaciones(): () -> Unit {
    val context = LocalContext.current
    val lanzador = androidx.activity.compose.rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { /* el resultado se respeta: sin permiso, las notificaciones no se muestran */ }
    return {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            lanzador.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }
}
