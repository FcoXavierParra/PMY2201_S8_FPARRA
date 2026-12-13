package com.example.pizzeria

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import com.example.pizzeria.modelo.EstadoPedido
import com.example.pizzeria.receptores.ConectividadReceiver
import com.example.pizzeria.servicios.SeguimientoService
import com.example.pizzeria.ui.FabricaViewModels
import com.example.pizzeria.ui.PedidosViewModel
import com.example.pizzeria.ui.pantallas.PedidosScreen
import com.example.pizzeria.ui.theme.PizzeriaTheme
import com.example.pizzeria.datos.ContenedorCompartido
import com.example.pizzeria.utils.Resultado

// Listado de pedidos (LazyColumn). Al pasar un pedido a EN_CAMINO se inicia el Service de seguimiento.
class PedidosActivity : ComponentActivity() {

    private val viewModel: PedidosViewModel by viewModels {
        FabricaViewModels(ContenedorCompartido.instancia)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            PizzeriaTheme {
                val filas by viewModel.filas.observeAsState(emptyList())
                val mensaje by viewModel.mensaje.observeAsState()
                PedidosScreen(
                    filas = filas,
                    mensaje = mensaje,
                    alMostrado = { viewModel.limpiarMensaje() },
                    alActualizar = { id ->
                        val r = viewModel.actualizar(id)
                        // Solo si el pedido salió a la calle se avisa al cliente con el Service
                        if (r is Resultado.Exito) SeguimientoService.iniciar(this, id)
                    },
                    alCancelar = { viewModel.cancelar(it) },
                    alCompartir = { id ->
                        ContenedorCompartido.instancia.pedidos.buscar(id)?.let { compartirPedido(this, it) }
                    },
                    alVolver = { finish() }
                )
            }
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.refrescar()
    }
}
