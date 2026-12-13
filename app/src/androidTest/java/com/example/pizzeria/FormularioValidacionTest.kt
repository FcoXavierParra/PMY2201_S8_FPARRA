package com.example.pizzeria

import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performTextClearance
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performClick
import org.junit.Rule
import org.junit.Test

// Validación en tiempo real del formulario de pedido
class FormularioValidacionTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<NuevoPedidoActivity>()

    @Test
    fun correoInvalidoMuestraErrorYDeshabilitaConfirmar() {
        composeRule.onNodeWithTag("campo_Correo").performTextInput("ana@correo")
        composeRule.onNodeWithText("Correo no válido, ej. nombre@correo.cl").assertIsDisplayed()
        composeRule.onNodeWithText("Confirmar pedido").assertIsNotEnabled()
    }

    @Test
    fun corregirCorreoQuitaElErrorDelCorreo() {
        composeRule.onNodeWithTag("campo_Correo").performTextInput("ana@correo")
        composeRule.onNodeWithTag("campo_Correo").performTextClearance()
        composeRule.onNodeWithTag("campo_Correo").performTextInput("ana@correo.cl")
        composeRule.onAllNodesWithText("Correo no válido, ej. nombre@correo.cl").assertCountEquals(0)
    }

    @Test
    fun cantidadMayorA10MuestraTope() {
        composeRule.onNodeWithTag("campo_Cantidad").performTextClearance()
        composeRule.onNodeWithTag("campo_Cantidad").performTextInput("11")
        composeRule.onNodeWithTag("campo_Cantidad").performScrollTo()
        // El teclado virtual tapa la parte baja de la pantalla: basta con que el error exista en el árbol
        composeRule.onAllNodesWithText("Máximo 10 unidades por pedido").assertCountEquals(1)
    }

    @Test
    fun formularioCompletoHabilitaConfirmar() {
        composeRule.onNodeWithTag("campo_Nombre").performTextInput("Ana Pérez")
        composeRule.onNodeWithTag("campo_Teléfono").performTextInput("+56 9 1234 5678")
        composeRule.onNodeWithTag("campo_Correo").performTextInput("ana@correo.cl")
        composeRule.onNodeWithTag("campo_Dirección de entrega").performTextInput("Av. Uno 1")
        composeRule.onNodeWithText("Pizza Margarita").performClick()
        composeRule.onNodeWithText("Confirmar pedido").assertIsEnabled()
    }
}
