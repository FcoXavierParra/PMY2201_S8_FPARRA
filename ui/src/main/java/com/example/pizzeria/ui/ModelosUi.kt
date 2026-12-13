package com.example.pizzeria.ui

// Datos ya preparados para la vista: la pantalla solo los muestra, no los calcula.

data class FilaPedidoUi(
    val id: Int,
    val titulo: String,          // nombre del cliente
    val descripcion: String,     // estado y repartidor
    val total: String,
    val puedeActualizar: Boolean,
    val puedeCancelar: Boolean
)

data class ResumenUi(
    val pendientes: Int,
    val enCamino: Int,
    val entregados: Int,
    val repartidoresLibres: Int
)

data class FilaRepartidorUi(
    val nombre: String,
    val detalle: String,         // teléfono y vehículo
    val estado: String           // Disponible / En ruta
)

data class FilaClienteUi(
    val nombre: String,
    val detalle: String          // correo y dirección
)
