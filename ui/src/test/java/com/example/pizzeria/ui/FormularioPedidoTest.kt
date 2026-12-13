package com.example.pizzeria.ui

import com.example.pizzeria.modelo.Categoria
import com.example.pizzeria.modelo.Producto
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class FormularioPedidoTest {

    private val margarita = Producto("Margarita", 8990, Categoria.PIZZA)
    private val formulario = FormularioPedido(stock = { if (it == margarita) 5 else 0 })

    private val completo = DatosPedido(
        nombre = "Ana Pérez",
        telefono = "+56 9 1234 5678",
        correo = "ana@correo.cl",
        direccion = "Av. Uno 1",
        producto = margarita,
        cantidad = "2"
    )

    @Test
    fun `formulario completo no tiene errores`() {
        assertFalse(formulario.errores(completo).hayErrores)
        assertTrue(formulario.puedeConfirmar(completo))
    }

    @Test
    fun `correo invalido se marca`() {
        val errores = formulario.errores(completo.copy(correo = "ana@correo"))
        assertNotNull(errores.correo)
        assertTrue(errores.hayErrores)
    }

    @Test
    fun `telefono invalido se marca y uno valido se acepta`() {
        assertNotNull(formulario.errores(completo.copy(telefono = "123")).telefono)
        assertNull(formulario.errores(completo.copy(telefono = "912345678")).telefono)
    }

    @Test
    fun `campos vacios se marcan`() {
        val errores = formulario.errores(DatosPedido())
        assertNotNull(errores.nombre)
        assertNotNull(errores.direccion)
        assertNotNull(errores.producto)
    }

    @Test
    fun `cantidad fuera de rango se marca`() {
        assertNotNull(formulario.errores(completo.copy(cantidad = "0")).cantidad)
        assertNotNull(formulario.errores(completo.copy(cantidad = "11")).cantidad)
        assertNotNull(formulario.errores(completo.copy(cantidad = "abc")).cantidad)
    }

    @Test
    fun `el tope de 10 se valida aunque aun no haya producto`() {
        assertNotNull(formulario.errores(DatosPedido(cantidad = "11")).cantidad)
    }

    @Test
    fun `cantidad mayor al stock se marca con el stock disponible`() {
        val mensaje = formulario.errores(completo.copy(cantidad = "6")).cantidad
        assertEquals("Solo quedan 5 unidades de Margarita", mensaje)
    }

    @Test
    fun `aProductos repite el producto segun la cantidad`() {
        assertEquals(listOf(margarita, margarita), formulario.aProductos(completo))
    }

    @Test
    fun `aProductos sin producto o cantidad invalida devuelve vacio`() {
        assertTrue(formulario.aProductos(DatosPedido()).isEmpty())
        assertTrue(formulario.aProductos(completo.copy(cantidad = "x")).isEmpty())
    }
}
