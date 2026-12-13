package com.example.pizzeria.ui

import com.example.pizzeria.modelo.Producto
import com.example.pizzeria.utils.formatearTelefono
import com.example.pizzeria.utils.validarCorreo

// Validación de presentación del formulario de pedido. No usa Android: se prueba con JVM.
// Las reglas de negocio (stock, descuento) quedan en ServicioPedidos; aquí solo se revisa lo que escribe la persona.
class FormularioPedido(private val stock: (Producto) -> Int) {

    fun errores(datos: DatosPedido): ErroresPedido = ErroresPedido(
        nombre = if (datos.nombre.isBlank()) "Ingresa el nombre" else null,
        telefono = if (formatearTelefono(datos.telefono) == null) "Teléfono no válido, ej. +56 9 1234 5678" else null,
        correo = if (validarCorreo(datos.correo) == null) "Correo no válido, ej. nombre@correo.cl" else null,
        direccion = if (datos.direccion.isBlank()) "Ingresa la dirección de entrega" else null,
        producto = if (datos.producto == null) "Elige un producto" else null,
        cantidad = errorCantidad(datos)
    )

    private fun errorCantidad(datos: DatosPedido): String? {
        val cantidad = datos.cantidad.trim().toIntOrNull()
            ?: return "Usa un número entero"
        val producto = datos.producto
        return when {
            cantidad < 1 -> "Mínimo 1 unidad"
            cantidad > TOPE_UNIDADES -> "Máximo $TOPE_UNIDADES unidades por pedido"
            producto != null && cantidad > stock(producto) -> "Solo quedan ${stock(producto)} unidades de ${producto.nombre}"
            else -> null
        }
    }

    // Lista de productos del pedido: el producto repetido tantas veces como su cantidad
    fun aProductos(datos: DatosPedido): List<Producto> {
        val producto = datos.producto ?: return emptyList()
        val cantidad = datos.cantidad.trim().toIntOrNull() ?: return emptyList()
        return List(cantidad) { producto }
    }

    fun puedeConfirmar(datos: DatosPedido): Boolean = !errores(datos).hayErrores

    companion object {
        const val TOPE_UNIDADES = 10
    }
}

// Lo que escribe la persona en el formulario
data class DatosPedido(
    val nombre: String = "",
    val telefono: String = "",
    val correo: String = "",
    val direccion: String = "",
    val producto: Producto? = null,
    val cantidad: String = "1"
)

// Un mensaje por campo; null = campo válido
data class ErroresPedido(
    val nombre: String?,
    val telefono: String?,
    val correo: String?,
    val direccion: String?,
    val producto: String?,
    val cantidad: String?
) {
    val hayErrores: Boolean
        get() = listOf(nombre, telefono, correo, direccion, producto, cantidad).any { it != null }
}
