package com.example.pizzeria.modelo

// Ciclo de un pedido: PENDIENTE → EN_CAMINO → ENTREGADO. Un pedido PENDIENTE también puede CANCELARSE.
enum class EstadoPedido(val etiqueta: String) {
    PENDIENTE("Pendiente"),
    EN_CAMINO("En camino"),
    ENTREGADO("Entregado"),
    CANCELADO("Cancelado")
}
