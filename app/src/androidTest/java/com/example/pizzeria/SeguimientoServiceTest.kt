package com.example.pizzeria

import androidx.test.platform.app.InstrumentationRegistry
import com.example.pizzeria.datos.ContenedorCompartido
import com.example.pizzeria.modelo.Cliente
import com.example.pizzeria.modelo.EstadoPedido
import com.example.pizzeria.servicios.SeguimientoService
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

// Service: al iniciar avisa "en camino" (primer plano); tras la demora avisa "llegó" y entrega el pedido.
// Se verifica la secuencia de avisos que publica el Service. La presencia de las notificaciones en el
// sistema se comprueba aparte con adb (dumpsys notification), porque el emulador las publica con latencia variable.
class SeguimientoServiceTest {

    @Test
    fun avisaEnCaminoYLlegadaYEntregaElPedido() {
        val contexto = InstrumentationRegistry.getInstrumentation().targetContext
        val pedidos = ContenedorCompartido.instancia.pedidos
        val brownie = pedidos.catalogo().first { it.nombre == "Brownie" }
        val pedido = pedidos.confirmarPedido(
            Cliente("Test Servicio", "+56 (912) 000-000", "servicio@correo.cl", "Calle Servicio 1"),
            listOf(brownie),
            LocalDate.now()
        ).pedido!!
        pedidos.enCamino(pedido)

        SeguimientoService.iniciar(contexto, pedido.id)
        val enCamino = "en camino #${pedido.id}"
        val llegada = "llegó #${pedido.id}"
        assertTrue("No se publicó el aviso '$enCamino'", esperar(10_000) { SeguimientoService.avisos.contains(enCamino) })

        assertTrue("No se publicó el aviso '$llegada'", esperar(SeguimientoService.DEMORA_ENTREGA_MS + 10_000) {
            SeguimientoService.avisos.contains(llegada)
        })
        assertEquals(EstadoPedido.ENTREGADO, pedido.estado)
        assertTrue(SeguimientoService.avisos.indexOf(enCamino) < SeguimientoService.avisos.indexOf(llegada))
    }

    private fun esperar(milisegundos: Long, condicion: () -> Boolean): Boolean {
        val limite = System.currentTimeMillis() + milisegundos
        while (System.currentTimeMillis() < limite) {
            if (condicion()) return true
            Thread.sleep(250)
        }
        return false
    }
}
