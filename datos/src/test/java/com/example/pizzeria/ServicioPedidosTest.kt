package com.example.pizzeria

import com.example.pizzeria.modelo.EstadoPedido
import com.example.pizzeria.utils.Resultado
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.test.assertTrue

class ServicioPedidosTest {

    @Test
    fun `confirmar descuenta stock y deja el pedido pendiente`() {
        val e = Escenario()
        val r = e.pedidos.confirmarPedido(e.ana, listOf(e.margarita, e.margarita), e.hoy)
        assertTrue(r.confirmado)
        assertEquals(EstadoPedido.PENDIENTE, r.pedido!!.estado)
        assertEquals(3, e.stockRestante(e.margarita))
    }

    @Test
    fun `faltante de stock no guarda el pedido ni descuenta nada`() {
        val e = Escenario(stock = mapOf("Margarita" to 1, "Bebida" to 3))
        val r = e.pedidos.confirmarPedido(e.ana, listOf(e.margarita, e.margarita), e.hoy)
        assertFalse(r.confirmado)
        assertEquals(1, r.faltantes.single().disponibles)
        assertEquals(2, r.faltantes.single().solicitados)
        assertEquals(1, e.stockRestante(e.margarita))
        assertTrue(e.pedidos.pedidos().isEmpty())
    }

    @Test
    fun `en camino asigna un repartidor y lo ocupa`() {
        val e = Escenario()
        val pedido = e.pedidos.confirmarPedido(e.ana, listOf(e.bebida), e.hoy).pedido!!
        val r = e.pedidos.enCamino(pedido)
        assertIs<Resultado.Exito<*>>(r)
        assertEquals(EstadoPedido.EN_CAMINO, pedido.estado)
        assertEquals(1, e.repartidores.disponibles().size)
    }

    @Test
    fun `sin repartidores libres el pedido sigue pendiente`() {
        val e = Escenario()
        val p1 = e.pedidos.confirmarPedido(e.ana, listOf(e.bebida), e.hoy).pedido!!
        val p2 = e.pedidos.confirmarPedido(e.ana, listOf(e.bebida), e.hoy).pedido!!
        val p3 = e.pedidos.confirmarPedido(e.ana, listOf(e.bebida), e.hoy).pedido!!
        e.pedidos.enCamino(p1)
        e.pedidos.enCamino(p2)
        val r = e.pedidos.enCamino(p3)
        assertIs<Resultado.Error>(r)
        assertEquals(EstadoPedido.PENDIENTE, p3.estado)
    }

    @Test
    fun `entregar libera al repartidor`() {
        val e = Escenario()
        val pedido = e.pedidos.confirmarPedido(e.ana, listOf(e.bebida), e.hoy).pedido!!
        e.pedidos.enCamino(pedido)
        e.pedidos.entregar(pedido)
        assertEquals(EstadoPedido.ENTREGADO, pedido.estado)
        assertEquals(2, e.repartidores.disponibles().size)
    }

    @Test
    fun `no se entrega un pedido que no esta en camino`() {
        val e = Escenario()
        val pedido = e.pedidos.confirmarPedido(e.ana, listOf(e.bebida), e.hoy).pedido!!
        assertIs<Resultado.Error>(e.pedidos.entregar(pedido))
    }

    @Test
    fun `cancelar un pendiente devuelve el stock`() {
        val e = Escenario()
        val pedido = e.pedidos.confirmarPedido(e.ana, listOf(e.margarita, e.margarita), e.hoy).pedido!!
        assertEquals(3, e.stockRestante(e.margarita))
        e.pedidos.cancelar(pedido)
        assertEquals(EstadoPedido.CANCELADO, pedido.estado)
        assertEquals(5, e.stockRestante(e.margarita))
    }

    @Test
    fun `no se cancela un pedido en camino`() {
        val e = Escenario()
        val pedido = e.pedidos.confirmarPedido(e.ana, listOf(e.bebida), e.hoy).pedido!!
        e.pedidos.enCamino(pedido)
        assertIs<Resultado.Error>(e.pedidos.cancelar(pedido))
        assertEquals(EstadoPedido.EN_CAMINO, pedido.estado)
    }

    @Test
    fun `buscar devuelve el pedido por id o null`() {
        val e = Escenario()
        val pedido = e.pedidos.confirmarPedido(e.ana, listOf(e.bebida), e.hoy).pedido!!
        assertEquals(pedido, e.pedidos.buscar(pedido.id))
        assertNull(e.pedidos.buscar(-1))
    }
}
