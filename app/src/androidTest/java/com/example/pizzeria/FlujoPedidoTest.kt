package com.example.pizzeria

import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextClearance
import androidx.compose.ui.test.performTextInput
import com.example.pizzeria.datos.ContenedorCompartido
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

// Integración: un pedido confirmado descuenta stock y el listado de pedidos lo muestra
class FlujoPedidoTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<NuevoPedidoActivity>()

    @Test
    fun pedidoConfirmadoDescuentaStockYAparece() {
        val pedidos = ContenedorCompartido.instancia.pedidos
        val margarita = pedidos.catalogo().first { it.nombre == "Pizza Margarita" }
        val stockAntes = pedidos.stock(margarita)

        composeRule.onNodeWithTag("campo_Nombre").performTextInput("Test Cliente")
        composeRule.onNodeWithTag("campo_Teléfono").performTextInput("+56 9 1234 5678")
        composeRule.onNodeWithTag("campo_Correo").performTextInput("test@correo.cl")
        composeRule.onNodeWithTag("campo_Dirección de entrega").performTextInput("Calle Prueba 1")
        composeRule.onNodeWithText("Pizza Margarita").performClick()
        composeRule.onNodeWithTag("campo_Cantidad").performTextClearance()
        composeRule.onNodeWithTag("campo_Cantidad").performTextInput("2")
        composeRule.onNodeWithText("Confirmar pedido").performClick()
        composeRule.waitForIdle()

        assertEquals(stockAntes - 2, pedidos.stock(margarita))
        assertEquals("Test Cliente", pedidos.pedidos().last().cliente.nombre)
    }
}
