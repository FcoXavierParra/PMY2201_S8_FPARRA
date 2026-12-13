package com.example.pizzeria

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import com.example.pizzeria.datos.ContenedorCompartido
import com.example.pizzeria.ui.ClientesViewModel
import com.example.pizzeria.ui.FabricaViewModels
import com.example.pizzeria.ui.pantallas.ClientesScreen
import com.example.pizzeria.ui.theme.PizzeriaTheme

// Clientes y repartidores: listados y alta de repartidores
class ClientesActivity : ComponentActivity() {

    private val viewModel: ClientesViewModel by viewModels {
        FabricaViewModels(ContenedorCompartido.instancia)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            PizzeriaTheme {
                val clientes by viewModel.filasClientes.observeAsState(emptyList())
                val repartidores by viewModel.filasRepartidores.observeAsState(emptyList())
                val mensaje by viewModel.mensaje.observeAsState()
                ClientesScreen(
                    clientes = clientes,
                    repartidores = repartidores,
                    mensaje = mensaje,
                    alMostrado = { viewModel.limpiarMensaje() },
                    alAgregarRepartidor = { nombre, telefono, vehiculo -> viewModel.agregarRepartidor(nombre, telefono, vehiculo) },
                    alVolver = { finish() }
                )
            }
        }
    }
}
