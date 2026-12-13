package com.example.pizzeria.datos

import com.example.pizzeria.modelo.Cliente
import com.example.pizzeria.modelo.Pedido
import com.example.pizzeria.repositorio.ProductoRepositorioMemoria
import com.example.pizzeria.repositorio.ProductoRepositorio
import com.example.pizzeria.repositorio.RepositorioEnMemoria
import com.example.pizzeria.servicio.ServicioClientes
import com.example.pizzeria.servicio.ServicioPedidos
import com.example.pizzeria.servicio.ServicioRepartidores
import com.example.pizzeria.modelo.Vehiculo
import com.example.pizzeria.modelo.Repartidor
import java.time.LocalDate

// Composición de la aplicación (inyección manual). Crea cada repositorio y servicio una sola vez,
// los conecta por interfaz y carga la jornada inicial.
class Contenedor(semilla: DatosIniciales = DatosIniciales()) {
    val productos: ProductoRepositorio = ProductoRepositorioMemoria(semilla.catalogo, semilla.stockInicial())

    val clientes = ServicioClientes(RepositorioEnMemoria())

    val repartidores = ServicioRepartidores(RepositorioEnMemoria<Repartidor>())

    val pedidos = ServicioPedidos(
        repoProductos = productos,
        repoPedidos = RepositorioEnMemoria<Pedido>(),
        clientes = clientes,
        repartidores = repartidores
    )

    init {
        semilla.repartidores.forEach { (nombre, telefono, vehiculo: Vehiculo) ->
            repartidores.agregar(nombre, telefono, vehiculo)
        }
        // Un pedido pendiente de ejemplo para que el listado no parta vacío
        val (nombre, correo, direccion) = semilla.clientesDemo[0]
        pedidos.confirmarPedido(
            cliente = Cliente(nombre, "+56 (912) 111-222", correo, direccion),
            productos = listOf(semilla.catalogo[0], semilla.catalogo[3]),
            fecha = LocalDate.now()
        )
    }
}

// Instancia única para toda la app. Activities, Service y Content Provider usan los mismos datos
object ContenedorCompartido {
    val instancia: Contenedor by lazy { Contenedor() }
}
