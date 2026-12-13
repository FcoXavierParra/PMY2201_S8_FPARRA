package com.example.pizzeria

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import com.example.pizzeria.datos.ContenedorCompartido
import com.example.pizzeria.ui.FabricaViewModels
import com.example.pizzeria.ui.NuevoPedidoViewModel
import com.example.pizzeria.ui.pantallas.NuevoPedidoScreen
import com.example.pizzeria.ui.theme.PizzeriaTheme

// Formulario de pedido. Se abre desde el inicio con un intent explícito.
class NuevoPedidoActivity : ComponentActivity() {

    private val viewModel: NuevoPedidoViewModel by viewModels {
        FabricaViewModels(ContenedorCompartido.instancia)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            PizzeriaTheme {
                val estado by viewModel.estado.observeAsState()
                val mensaje by viewModel.mensaje.observeAsState()
                val ultimo by viewModel.ultimoPedido.observeAsState()
                NuevoPedidoScreen(
                    estado = estado,
                    catalogo = viewModel.catalogo,
                    mensaje = mensaje,
                    alCambiar = { campo, valor -> viewModel.cambiar(campo, valor) },
                    alElegirProducto = { viewModel.elegirProducto(it) },
                    alConfirmar = { viewModel.confirmar() },
                    puedeCompartir = ultimo != null,
                    alCompartir = { ultimo?.let { compartirPedido(this, it) } },
                    alMostrado = { viewModel.limpiarMensaje() },
                    alVolver = { finish() }
                )
            }
        }
    }
}
