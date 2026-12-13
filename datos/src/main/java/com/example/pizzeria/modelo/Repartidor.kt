package com.example.pizzeria.modelo

enum class Vehiculo(val etiqueta: String) {
    MOTO("Moto"),
    BICI("Bicicleta"),
    AUTO("Auto")
}

// Persona que lleva los pedidos a domicilio. Mientras tiene un pedido en camino no está disponible.
class Repartidor(
    val nombre: String,
    val telefono: String,
    val vehiculo: Vehiculo
) {
    var disponible: Boolean = true
        private set

    fun ocupar() {
        check(disponible) { "$nombre ya tiene un pedido en camino" }
        disponible = false
    }

    fun liberar() {
        disponible = true
    }

    // Mismo repartidor = mismo nombre, sin importar mayúsculas
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is Repartidor) return false
        return nombre.equals(other.nombre, ignoreCase = true)
    }

    override fun hashCode(): Int = nombre.lowercase().hashCode()

    override fun toString(): String = "$nombre (${vehiculo.etiqueta})"
}
