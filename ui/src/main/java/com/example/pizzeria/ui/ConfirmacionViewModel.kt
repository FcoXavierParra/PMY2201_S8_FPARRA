package com.example.pizzeria.ui

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.pizzeria.modelo.EstadoPedido
import com.example.pizzeria.servicio.ServicioPedidos
import com.example.pizzeria.utils.formatearPesos

// Pantalla de confirmación que se abre desde un enlace externo: pizzeria://pedido/{id}
class ConfirmacionViewModel(
    private val pedidos: ServicioPedidos
) : ViewModel() {

    private val _pedido = MutableLiveData<FilaPedidoUi?>()
    val pedido: LiveData<FilaPedidoUi?> = _pedido

    private val _texto = MutableLiveData<String>()
    val texto: LiveData<String> = _texto

    // Devuelve false si el id no corresponde a ningún pedido
    fun cargar(id: Int?): Boolean {
        val encontrado = id?.let { pedidos.buscar(it) }
        if (encontrado == null) {
            _pedido.value = null
            _texto.value = "No encontramos ese pedido"
            return false
        }
        _pedido.value = FilaPedidoUi(
            id = encontrado.id,
            titulo = encontrado.cliente.nombre,
            descripcion = encontrado.estado.etiqueta,
            total = formatearPesos(encontrado.calcularTotal().total),
            puedeActualizar = encontrado.estado == EstadoPedido.PENDIENTE,
            puedeCancelar = encontrado.estado == EstadoPedido.PENDIENTE
        )
        _texto.value = "Confirmación del pedido #${encontrado.id}"
        return true
    }
}
