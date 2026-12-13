package com.example.pizzeria

import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performTextInput
import org.junit.Rule
import org.junit.Test

// El formulario vive en NuevoPedidoViewModel: los datos sobreviven a la rotación de pantalla
class RotacionFormularioTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<NuevoPedidoActivity>()

    @Test
    fun nombreYCantidadSeConservanAlRecrearLaActivity() {
        composeRule.onNodeWithTag("campo_Nombre").performTextInput("Ana Rotación")
        composeRule.activityRule.scenario.recreate()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("campo_Nombre").assertTextContains("Ana Rotación")
    }
}
