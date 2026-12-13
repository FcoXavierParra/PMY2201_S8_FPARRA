package com.example.pizzeria

import com.example.pizzeria.modelo.EstadoPedido
import com.example.pizzeria.modelo.Pedido
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class PedidoTest {

    @Test
    fun `no se puede entregar sin pasar por en camino`() {
        val e = Escenario()
        val pedido = Pedido(e.ana, listOf(e.bebida), e.hoy)
        assertFailsWith<IllegalStateException> { pedido.entregar() }
    }

    @Test
    fun `el ciclo completo cambia el estado en orden`() {
        val e = Escenario()
        val pedido = Pedido(e.ana, listOf(e.bebida), e.hoy)
        assertEquals(EstadoPedido.PENDIENTE, pedido.estado)
        pedido.enCamino(e.repartidores.todos().first())
        assertEquals(EstadoPedido.EN_CAMINO, pedido.estado)
        pedido.entregar()
        assertEquals(EstadoPedido.ENTREGADO, pedido.estado)
    }

    @Test
    fun `un pedido sin productos no se crea`() {
        val e = Escenario()
        assertFailsWith<IllegalArgumentException> { Pedido(e.ana, emptyList(), e.hoy) }
    }
}
