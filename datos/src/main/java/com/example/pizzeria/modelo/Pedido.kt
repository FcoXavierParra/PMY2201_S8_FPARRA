package com.example.pizzeria.modelo

import java.time.LocalDate

// Pedido a domicilio. Nace PENDIENTE; el repartidor se asigna al pasar a EN_CAMINO.
// Las transiciones válidas viven aquí; ServicioPedidos decide cuándo se aplican (stock y repartidores).
class Pedido(
    val cliente: Cliente,
    val productos: List<Producto>,
    val fecha: LocalDate,
    val notas: String? = null
) {
    init {
        require(productos.isNotEmpty()) { "El pedido debe tener al menos un producto" }
    }

    val id: Int = siguienteId++

    var estado: EstadoPedido = EstadoPedido.PENDIENTE
        private set

    var repartidor: Repartidor? = null
        private set

    fun calcularTotal(): Totales = calcularTotales(productos)

    fun enCamino(asignado: Repartidor) {
        check(estado == EstadoPedido.PENDIENTE) { "Pedido #$id no está pendiente (${estado.etiqueta.lowercase()})" }
        repartidor = asignado
        estado = EstadoPedido.EN_CAMINO
    }

    fun entregar() {
        check(estado == EstadoPedido.EN_CAMINO) { "Pedido #$id no está en camino (${estado.etiqueta.lowercase()})" }
        estado = EstadoPedido.ENTREGADO
    }

    fun cancelar() {
        check(estado == EstadoPedido.PENDIENTE) { "Pedido #$id no se puede cancelar (${estado.etiqueta.lowercase()})" }
        estado = EstadoPedido.CANCELADO
    }

    companion object {
        private var siguienteId = 1001
    }
}
