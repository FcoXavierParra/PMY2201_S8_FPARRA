package com.example.pizzeria.proveedor

import android.content.ContentProvider
import android.content.ContentValues
import android.content.UriMatcher
import android.database.Cursor
import android.database.MatrixCursor
import android.net.Uri
import com.example.pizzeria.datos.ContenedorCompartido
import com.example.pizzeria.modelo.Pedido

// Content Provider de solo lectura: otras apps (con el permiso) pueden listar los pedidos.
// Rutas: content://com.example.pizzeria.provider/pedidos  y  .../pedidos/{id}
class PedidosProvider : ContentProvider() {

    override fun onCreate(): Boolean = true

    override fun query(
        uri: Uri,
        projection: Array<out String>?,
        selection: String?,
        selectionArgs: Array<out String>?,
        sortOrder: String?
    ): Cursor {
        val todos = ContenedorCompartido.instancia.pedidos.pedidos()
        val pedidos: List<Pedido> = when (MATCHER.match(uri)) {
            CODIGO_PEDIDOS -> todos
            CODIGO_PEDIDO -> todos.filter { it.id == uri.lastPathSegment?.toIntOrNull() }
            else -> throw IllegalArgumentException("URI desconocida: $uri")
        }
        val cursor = MatrixCursor(COLUMNAS)
        pedidos.forEach { p ->
            cursor.addRow(arrayOf(p.id, p.cliente.nombre, p.estado.name, p.calcularTotal().total, p.fecha.toString()))
        }
        context?.let { cursor.setNotificationUri(it.contentResolver, uri) }
        return cursor
    }

    override fun getType(uri: Uri): String? = when (MATCHER.match(uri)) {
        CODIGO_PEDIDOS -> "vnd.android.cursor.dir/vnd.com.example.pizzeria.pedido"
        CODIGO_PEDIDO -> "vnd.android.cursor.item/vnd.com.example.pizzeria.pedido"
        else -> null
    }

    // Solo lectura: los pedidos se cambian desde la app, no desde otras apps
    override fun insert(uri: Uri, values: ContentValues?): Uri? =
        throw UnsupportedOperationException("PedidosProvider es de solo lectura")

    override fun update(uri: Uri, values: ContentValues?, selection: String?, selectionArgs: Array<out String>?): Int =
        throw UnsupportedOperationException("PedidosProvider es de solo lectura")

    override fun delete(uri: Uri, selection: String?, selectionArgs: Array<out String>?): Int =
        throw UnsupportedOperationException("PedidosProvider es de solo lectura")

    companion object {
        const val AUTORIDAD = "com.example.pizzeria.provider"
        const val PERMISO_LECTURA = "com.example.pizzeria.permission.LEER_PEDIDOS"
        val URI_PEDIDOS: Uri = Uri.parse("content://$AUTORIDAD/pedidos")
        val COLUMNAS = arrayOf("_id", "cliente", "estado", "total", "fecha")

        private const val CODIGO_PEDIDOS = 1
        private const val CODIGO_PEDIDO = 2
        private val MATCHER = UriMatcher(UriMatcher.NO_MATCH).apply {
            addURI(AUTORIDAD, "pedidos", CODIGO_PEDIDOS)
            addURI(AUTORIDAD, "pedidos/#", CODIGO_PEDIDO)
        }
    }
}
