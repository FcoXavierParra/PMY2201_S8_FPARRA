package com.example.pizzeria

import com.example.pizzeria.modelo.Categoria
import com.example.pizzeria.modelo.Cliente
import com.example.pizzeria.modelo.Producto
import com.example.pizzeria.modelo.Repartidor
import com.example.pizzeria.modelo.Vehiculo
import com.example.pizzeria.repositorio.ProductoRepositorioMemoria
import com.example.pizzeria.repositorio.RepositorioEnMemoria
import com.example.pizzeria.servicio.ServicioClientes
import com.example.pizzeria.servicio.ServicioPedidos
import com.example.pizzeria.servicio.ServicioRepartidores
import java.time.LocalDate

// Datos y servicios de prueba: catálogo pequeño, dos repartidores y un cliente conocido
class Escenario(stock: Map<String, Int> = mapOf("Margarita" to 5, "Bebida" to 3)) {
    val margarita = Producto("Margarita", 8990, Categoria.PIZZA)
    val bebida = Producto("Bebida", 2490, Categoria.BEBIDA)
    val ana = Cliente("Ana Pérez", "+56 (912) 345-678", "ana@correo.cl", "Av. Uno 1")
    val hoy: LocalDate = LocalDate.of(2026, 12, 9)

    private val productos = ProductoRepositorioMemoria(listOf(margarita, bebida), stock)
    val clientes = ServicioClientes(RepositorioEnMemoria())
    val repartidores = ServicioRepartidores(RepositorioEnMemoria<Repartidor>()).also {
        it.agregar("Carlos", "+56 (912) 111-111", Vehiculo.MOTO)
        it.agregar("Lucía", "+56 (923) 222-222", Vehiculo.BICI)
    }
    val pedidos = ServicioPedidos(productos, RepositorioEnMemoria(), clientes, repartidores)
    val stockRestante: (Producto) -> Int = { pedidos.stock(it) }
}
