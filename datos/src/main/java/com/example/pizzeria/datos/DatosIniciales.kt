package com.example.pizzeria.datos

import com.example.pizzeria.modelo.Categoria
import com.example.pizzeria.modelo.Producto
import com.example.pizzeria.modelo.Vehiculo

// Datos de la jornada de la pizzería: catálogo, stock de partida y repartidores.
class DatosIniciales(
    val catalogo: List<Producto> = listOf(
        Producto("Pizza Margarita", 8990, Categoria.PIZZA),
        Producto("Pizza Pepperoni", 10990, Categoria.PIZZA),
        Producto("Pizza Hawaiana", 10490, Categoria.PIZZA),
        Producto("Coca-Cola 1.5 L", 2490, Categoria.BEBIDA),
        Producto("Agua mineral 1 L", 1490, Categoria.BEBIDA),
        Producto("Brownie", 2990, Categoria.POSTRE)
    ),
    private val existenciasPorNombre: Map<String, Int> = mapOf(
        "Pizza Margarita" to 20,
        "Pizza Pepperoni" to 15,
        "Pizza Hawaiana" to 10,
        "Coca-Cola 1.5 L" to 30,
        "Agua mineral 1 L" to 30,
        "Brownie" to 8
    ),
    val repartidores: List<Triple<String, String, Vehiculo>> = listOf(
        Triple("Carlos Muñoz", "+56 (912) 345-678", Vehiculo.MOTO),
        Triple("Lucía Soto", "+56 (923) 456-789", Vehiculo.BICI)
    )
) {
    fun stockInicial(): Map<String, Int> = existenciasPorNombre

    val clientesDemo = listOf(
        Triple("Ana Pérez", "ana.perez@correo.cl", "Av. Principal 123, Santiago"),
        Triple("Jorge Díaz", "jorge.diaz@correo.cl", "Calle Los Olmos 45, Maipú")
    )
}
