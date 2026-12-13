package com.example.pizzeria.repositorio

import com.example.pizzeria.modelo.Producto

// Catálogo y stock. Es el único que sabe cuántas unidades quedan de cada producto.
interface ProductoRepositorio {
    fun catalogo(): List<Producto>

    fun stock(producto: Producto): Int

    // Descuenta una unidad. La regla de cuándo descontar la decide el servicio de pedidos
    fun descontar(producto: Producto)

    // Devuelve una unidad (pedido cancelado)
    fun devolver(producto: Producto)
}

// Implementación en memoria. El stock se guarda por nombre del producto (sin distinguir mayúsculas)
class ProductoRepositorioMemoria(
    productos: List<Producto>,
    stockInicial: Map<String, Int>
) : ProductoRepositorio {
    private val catalogoFijo: List<Producto> = productos.toList()
    private val existencias: MutableMap<String, Int> = stockInicial.toMutableMap()

    override fun catalogo(): List<Producto> = catalogoFijo

    override fun stock(producto: Producto): Int = existencias[producto.nombre] ?: 0

    override fun descontar(producto: Producto) {
        existencias[producto.nombre] = stock(producto) - 1
    }

    override fun devolver(producto: Producto) {
        existencias[producto.nombre] = stock(producto) + 1
    }
}
