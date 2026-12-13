package com.example.pizzeria

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import com.example.pizzeria.datos.ContenedorCompartido
import com.example.pizzeria.ui.ConfirmacionViewModel
import com.example.pizzeria.ui.FabricaViewModels
import com.example.pizzeria.ui.pantallas.ConfirmacionScreen
import com.example.pizzeria.ui.theme.PizzeriaTheme

// Intent filter: se abre desde pizzeria://pedido/{id} (por ejemplo, un enlace en un mensaje o en el navegador)
class ConfirmacionPedidoActivity : ComponentActivity() {

    private val viewModel: ConfirmacionViewModel by viewModels {
        FabricaViewModels(ContenedorCompartido.instancia)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // lastPathSegment de pizzeria://pedido/1001 es "1001"
        viewModel.cargar(intent?.data?.lastPathSegment?.toIntOrNull())
        setContent {
            PizzeriaTheme {
                val pedido by viewModel.pedido.observeAsState()
                val texto by viewModel.texto.observeAsState("")
                ConfirmacionScreen(titulo = texto, pedido = pedido, alVolver = { finish() })
            }
        }
    }
}
