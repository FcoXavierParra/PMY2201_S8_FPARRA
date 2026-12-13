package com.example.pizzeria.ui

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.pizzeria.modelo.EstadoPedido
import com.example.pizzeria.servicio.ServicioPedidos
import com.example.pizzeria.servicio.ServicioRepartidores

// Estado del equipo que muestra Inicio, alimentado por los Broadcast Receivers de la Activity
data class EstadoSistemaUi(
    val bateriaBaja: Boolean = false,
    val modoAvion: Boolean = false,
    val hora: String = "--:--"
)

// Pantalla de inicio: resumen de la jornada. No conoce vistas ni Context.
class InicioViewModel(
    private val pedidos: ServicioPedidos,
    private val repartidores: ServicioRepartidores
) : ViewModel() {

    private val _resumen = MutableLiveData<ResumenUi>()
    val resumen: LiveData<ResumenUi> = _resumen

    private val _sistema = MutableLiveData(EstadoSistemaUi())
    val sistema: LiveData<EstadoSistemaUi> = _sistema

    fun bateria(baja: Boolean) = cambiarSistema { it.copy(bateriaBaja = baja) }

    fun modoAvion(activado: Boolean) = cambiarSistema { it.copy(modoAvion = activado) }

    fun hora(texto: String) = cambiarSistema { it.copy(hora = texto) }

    private fun cambiarSistema(cambio: (EstadoSistemaUi) -> EstadoSistemaUi) {
        _sistema.value = cambio(_sistema.value ?: EstadoSistemaUi())
    }

    init {
        refrescar()
    }

    // Se llama al volver a la pantalla: otras Activities pueden haber cambiado los datos
    fun refrescar() {
        val todos = pedidos.pedidos()
        _resumen.value = ResumenUi(
            pendientes = todos.count { it.estado == EstadoPedido.PENDIENTE },
            enCamino = todos.count { it.estado == EstadoPedido.EN_CAMINO },
            entregados = todos.count { it.estado == EstadoPedido.ENTREGADO },
            repartidoresLibres = repartidores.disponibles().size
        )
    }
}
