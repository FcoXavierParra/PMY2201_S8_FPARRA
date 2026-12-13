package com.example.pizzeria

import com.example.pizzeria.modelo.Cliente
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class ServicioClientesTest {

    @Test
    fun `cliente nuevo se agrega`() {
        val e = Escenario()
        val r = e.clientes.registrarCliente(e.ana)
        assertTrue(r.esNuevo)
        assertEquals(1, e.clientes.clientes().size)
    }

    @Test
    fun `mismo nombre y correo sin distinguir mayusculas se reutiliza`() {
        val e = Escenario()
        e.clientes.registrarCliente(e.ana)
        val r = e.clientes.registrarCliente(Cliente("ANA PÉREZ", "+56 (912) 345-678", "ANA@correo.cl", "Av. Uno 1"))
        assertFalse(r.esNuevo)
        assertEquals(1, e.clientes.clientes().size)
        assertTrue(r.datosActualizados.isEmpty())
    }

    @Test
    fun `al reutilizar se reemplaza la direccion y se informa el cambio`() {
        val e = Escenario()
        e.clientes.registrarCliente(e.ana)
        val r = e.clientes.registrarCliente(Cliente("Ana Pérez", "+56 (912) 345-678", "ana@correo.cl", "Calle Nueva 9"))
        assertEquals(listOf("dirección"), r.datosActualizados)
        assertEquals("Calle Nueva 9", r.cliente.direccion)
    }
}
