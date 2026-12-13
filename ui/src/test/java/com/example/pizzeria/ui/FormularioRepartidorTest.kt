package com.example.pizzeria.ui

import kotlin.test.Test
import kotlin.test.assertNotNull
import kotlin.test.assertNull

class FormularioRepartidorTest {

    @Test
    fun `nombre vacio se rechaza`() {
        assertNotNull(FormularioRepartidor.errorNombre("  "))
        assertNull(FormularioRepartidor.errorNombre("Carlos"))
    }

    @Test
    fun `telefono debe ser chileno valido`() {
        assertNotNull(FormularioRepartidor.errorTelefono("abc"))
        assertNull(FormularioRepartidor.errorTelefono("+56 9 1234 5678"))
    }
}
