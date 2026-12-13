package com.example.pizzeria.servicio

import com.example.pizzeria.modelo.Cliente
import com.example.pizzeria.modelo.EstadoPedido
import com.example.pizzeria.modelo.Pedido
import com.example.pizzeria.modelo.Producto
import com.example.pizzeria.repositorio.ProductoRepositorio
import com.example.pizzeria.repositorio.Repositorio
import com.example.pizzeria.utils.Resultado
import java.time.LocalDate

// Reglas de pedidos, stock y despacho (SRP: no sabe de la forma en que se muestran).
// Usa ServicioClientes para registrar o reutilizar al cliente, y ServicioRepartidores para asignar entregas.
class ServicioPedidos(
    private val repoProductos: ProductoRepositorio,
    private val repoPedidos: Repositorio<Pedido>,
    private val clientes: ServicioClientes,
    private val repartidores: ServicioRepartidores
) {
    fun catalogo(): List<Producto> = repoProductos.catalogo()

    fun stock(producto: Producto): Int = repoProductos.stock(producto)

    fun pedidos(): List<Pedido> = repoPedidos.todos()

    fun buscar(id: Int): Pedido? = repoPedidos.todos().find { it.id == id }

    // Productos pedidos que no alcanzan en stock. Lista vacía = el pedido se puede confirmar
    fun faltantes(productos: List<Producto>): List<Faltante> =
        productos.groupingBy { it }.eachCount().mapNotNull { (producto, solicitados) ->
            val disponibles = stock(producto)
            if (disponibles < solicitados) Faltante(producto, solicitados, disponibles) else null
        }

    // Todo o nada: si hay stock de todo, descuenta y guarda el pedido PENDIENTE.
    // Si falta algo, nada cambia en stock ni en pedidos: el resultado informa qué falta.
    fun confirmarPedido(
        cliente: Cliente,
        productos: List<Producto>,
        fecha: LocalDate,
        notas: String? = null
    ): ResultadoPedido {
        val registro = clientes.registrarCliente(cliente)
        val faltantes = faltantes(productos)
        if (faltantes.isNotEmpty()) return ResultadoPedido(null, faltantes, registro)
        productos.forEach { repoProductos.descontar(it) }
        val pedido = Pedido(registro.cliente, productos, fecha, notas)
        repoPedidos.agregar(pedido)
        return ResultadoPedido(pedido, emptyList(), registro)
    }

    // PENDIENTE → EN_CAMINO: asigna un repartidor libre. Si no hay, el pedido no cambia
    fun enCamino(pedido: Pedido): Resultado<Pedido> {
        if (pedido.estado != EstadoPedido.PENDIENTE) {
            return Resultado.Error("El pedido #${pedido.id} ya está ${pedido.estado.etiqueta.lowercase()}")
        }
        val repartidor = repartidores.asignarDisponible()
            ?: return Resultado.Error("No hay repartidores disponibles para el pedido #${pedido.id}")
        pedido.enCamino(repartidor)
        return Resultado.Exito(pedido)
    }

    // EN_CAMINO → ENTREGADO: libera al repartidor
    fun entregar(pedido: Pedido): Resultado<Pedido> {
        if (pedido.estado != EstadoPedido.EN_CAMINO) {
            return Resultado.Error("El pedido #${pedido.id} no está en camino")
        }
        repartidores.liberar(pedido.repartidor)
        pedido.entregar()
        return Resultado.Exito(pedido)
    }

    // PENDIENTE → CANCELADO: devuelve el stock de cada producto
    fun cancelar(pedido: Pedido): Resultado<Pedido> {
        if (pedido.estado != EstadoPedido.PENDIENTE) {
            return Resultado.Error("Solo se cancelan pedidos pendientes (#${pedido.id} está ${pedido.estado.etiqueta.lowercase()})")
        }
        pedido.productos.forEach { repoProductos.devolver(it) }
        pedido.cancelar()
        return Resultado.Exito(pedido)
    }
}

data class Faltante(val producto: Producto, val solicitados: Int, val disponibles: Int)

// Lo que la pantalla necesita después de confirmar un pedido. pedido es null si faltó stock
data class ResultadoPedido(
    val pedido: Pedido?,
    val faltantes: List<Faltante>,
    val registro: ResultadoRegistro
) {
    val confirmado: Boolean
        get() = pedido != null
}
