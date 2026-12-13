package com.example.pizzeria

import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertNotNull
import org.junit.Rule
import org.junit.Test
import org.junit.rules.RuleChain

// Navegación con intents explícitos: desde el inicio se abre cada Activity
class NavegacionTest {

    private val composeRule = createAndroidComposeRule<MainActivity>()

    @get:Rule
    val reglas: RuleChain = RuleChain.outerRule(Permisos.concederNotificaciones()).around(composeRule)

    private fun abreDesdeInicio(boton: String, destino: Class<*>) {
        val instrumentacion = InstrumentationRegistry.getInstrumentation()
        val monitor = instrumentacion.addMonitor(destino.name, null, false)
        composeRule.onNodeWithText(boton).performClick()
        val abierta = instrumentacion.waitForMonitorWithTimeout(monitor, 5_000)
        assertNotNull("No se abrió ${destino.simpleName} desde '$boton'", abierta)
        abierta.finish()
        instrumentacion.removeMonitor(monitor)
    }

    @Test
    fun inicioAbrePedidos() = abreDesdeInicio("Pedidos", PedidosActivity::class.java)

    @Test
    fun inicioAbreNuevoPedido() = abreDesdeInicio("Nuevo pedido", NuevoPedidoActivity::class.java)

    @Test
    fun inicioAbreClientesYRepartidores() = abreDesdeInicio("Clientes y repartidores", ClientesActivity::class.java)
}
