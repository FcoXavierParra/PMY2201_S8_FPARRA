package com.example.pizzeria

import androidx.test.platform.app.InstrumentationRegistry
import com.example.pizzeria.proveedor.PedidosProvider
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

// Content Provider: la lista de pedidos se puede leer con el permiso (misma firma de depuración)
class ContentProviderTest {

    @Test
    fun listaDePedidosSeLeeDesdeElProvider() {
        val contexto = InstrumentationRegistry.getInstrumentation().targetContext
        val cursor = contexto.contentResolver.query(PedidosProvider.URI_PEDIDOS, null, null, null, null)
        assertNotNull("El provider no devolvió cursor", cursor)
        cursor!!.use {
            assertTrue("Debe haber al menos un pedido", it.count >= 1)
        }
    }
}
