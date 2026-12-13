package com.example.pizzeria

import com.example.pizzeria.modelo.Vehiculo
import com.example.pizzeria.utils.Resultado
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.test.assertTrue

class ServicioRepartidoresTest {

    @Test
    fun `no se agrega un repartidor con nombre repetido`() {
        val e = Escenario()
        assertIs<Resultado.Error>(e.repartidores.agregar("carlos", "+56 (900) 000-000", Vehiculo.AUTO))
        assertEquals(2, e.repartidores.todos().size)
    }

    @Test
    fun `nombre vacio se rechaza`() {
        val e = Escenario()
        assertIs<Resultado.Error>(e.repartidores.agregar("   ", "+56 (900) 000-000", Vehiculo.AUTO))
    }

    @Test
    fun `asignar toma un repartidor libre y luego no hay mas`() {
        val e = Escenario()
        assertTrue(e.repartidores.asignarDisponible() != null)
        assertTrue(e.repartidores.asignarDisponible() != null)
        assertNull(e.repartidores.asignarDisponible())
    }
}
