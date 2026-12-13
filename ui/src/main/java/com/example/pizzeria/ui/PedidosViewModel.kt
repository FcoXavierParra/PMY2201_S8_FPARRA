package com.example.pizzeria.ui

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.pizzeria.modelo.EstadoPedido
import com.example.pizzeria.modelo.Pedido
import com.example.pizzeria.servicio.ServicioPedidos
import com.example.pizzeria.utils.Resultado
import com.example.pizzeria.utils.formatearPesos

// Listado de pedidos con acciones Actualizar y Cancelar.
// Devuelve el resultado de cada acción; la Activity decide qué hacer después (p. ej., iniciar el Service).
class PedidosViewModel(
    private val pedidos: ServicioPedidos
) : ViewModel() {

    private val _filas = MutableLiveData<List<FilaPedidoUi>>()
    val filas: LiveData<List<FilaPedidoUi>> = _filas

    private val _mensaje = MutableLiveData<String?>()
    val mensaje: LiveData<String?> = _mensaje

    init {
        refrescar()
    }

    fun refrescar() {
        _filas.value = pedidos.pedidos()
            .sortedByDescending { it.id }
            .map { it.aFila() }
    }

    // PENDIENTE → EN_CAMINO. Si no hay repartidor libre, el pedido no cambia
    fun actualizar(id: Int): Resultado<Pedido> {
        val pedido = pedidos.buscar(id) ?: return error("No existe el pedido #$id")
        return pedidos.enCamino(pedido).also { informar(it, "Pedido #$id en camino") }
    }

    // Solo pedidos pendientes: devuelve el stock
    fun cancelar(id: Int): Resultado<Pedido> {
        val pedido = pedidos.buscar(id) ?: return error("No existe el pedido #$id")
        return pedidos.cancelar(pedido).also { informar(it, "Pedido #$id cancelado") }
    }

    private fun informar(resultado: Resultado<Pedido>, exito: String) {
        _mensaje.value = when (resultado) {
            is Resultado.Exito -> exito
            is Resultado.Error -> resultado.mensaje
        }
        refrescar()
    }

    private fun error(texto: String): Resultado<Pedido> {
        _mensaje.value = texto
        return Resultado.Error(texto)
    }

    fun limpiarMensaje() {
        _mensaje.value = null
    }

    private fun Pedido.aFila(): FilaPedidoUi {
        val repartidorTexto = repartidor?.let { " · ${it.nombre}" } ?: ""
        return FilaPedidoUi(
            id = id,
            titulo = cliente.nombre,
            descripcion = "${estado.etiqueta}$repartidorTexto",
            total = formatearPesos(calcularTotal().total),
            puedeActualizar = estado == EstadoPedido.PENDIENTE,
            puedeCancelar = estado == EstadoPedido.PENDIENTE
        )
    }
}
