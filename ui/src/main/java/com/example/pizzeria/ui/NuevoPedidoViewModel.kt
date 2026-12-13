package com.example.pizzeria.ui

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.pizzeria.modelo.Cliente
import com.example.pizzeria.modelo.Pedido
import com.example.pizzeria.modelo.Producto
import com.example.pizzeria.servicio.ServicioPedidos
import com.example.pizzeria.utils.Resultado
import com.example.pizzeria.utils.formatearNombre
import com.example.pizzeria.utils.formatearTelefono
import com.example.pizzeria.utils.validarCorreo
import java.time.LocalDate

// Estado del formulario que ve la pantalla: datos, errores y campos que la persona ya tocó.
// Un error solo se muestra en un campo tocado (o después de intentar confirmar).
data class EstadoFormulario(
    val datos: DatosPedido,
    val errores: ErroresPedido,
    val tocados: Set<Campo>,
    val intentoEnviar: Boolean
) {
    fun errorDe(campo: Campo): String? =
        if (campo in tocados || intentoEnviar) errorEn(campo) else null

    private fun errorEn(campo: Campo): String? = when (campo) {
        Campo.NOMBRE -> errores.nombre
        Campo.TELEFONO -> errores.telefono
        Campo.CORREO -> errores.correo
        Campo.DIRECCION -> errores.direccion
        Campo.PRODUCTO -> errores.producto
        Campo.CANTIDAD -> errores.cantidad
    }
}

enum class Campo { NOMBRE, TELEFONO, CORREO, DIRECCION, PRODUCTO, CANTIDAD }

// Formulario de nuevo pedido. Los datos viven aquí, así sobreviven a la rotación de pantalla.
class NuevoPedidoViewModel(
    private val pedidos: ServicioPedidos
) : ViewModel() {

    private val formulario = FormularioPedido(stock = { pedidos.stock(it) })

    private val _datos = MutableLiveData(DatosPedido())
    private val _tocados = MutableLiveData<Set<Campo>>(emptySet())
    private val _intento = MutableLiveData(false)

    private val _estado = MutableLiveData<EstadoFormulario>()
    val estado: LiveData<EstadoFormulario> = _estado

    private val _mensaje = MutableLiveData<String?>()
    val mensaje: LiveData<String?> = _mensaje

    private val _ultimoPedido = MutableLiveData<Pedido?>()
    val ultimoPedido: LiveData<Pedido?> = _ultimoPedido

    val catalogo: List<Producto> get() = pedidos.catalogo()

    init {
        publicar()
    }

    fun cambiar(campo: Campo, valor: String) {
        val actual = _datos.value ?: DatosPedido()
        _datos.value = when (campo) {
            Campo.NOMBRE -> actual.copy(nombre = valor)
            Campo.TELEFONO -> actual.copy(telefono = valor)
            Campo.CORREO -> actual.copy(correo = valor)
            Campo.DIRECCION -> actual.copy(direccion = valor)
            Campo.CANTIDAD -> actual.copy(cantidad = valor)
            Campo.PRODUCTO -> actual
        }
        tocar(campo)
    }

    fun elegirProducto(producto: Producto) {
        _datos.value = (_datos.value ?: DatosPedido()).copy(producto = producto)
        tocar(Campo.PRODUCTO)
    }

    // Devuelve el pedido confirmado, o null si el formulario tiene errores o falta stock
    fun confirmar(): Resultado<Pedido> {
        _intento.value = true
        val datos = _datos.value ?: DatosPedido()
        if (formulario.errores(datos).hayErrores) {
            _mensaje.value = "Revisa los campos marcados"
            publicar()
            return Resultado.Error("Formulario con errores")
        }
        val cliente = Cliente(
            nombre = formatearNombre(datos.nombre) ?: datos.nombre.trim(),
            telefono = formatearTelefono(datos.telefono) ?: datos.telefono,
            correo = validarCorreo(datos.correo) ?: datos.correo.trim(),
            direccion = datos.direccion.trim()
        )
        val resultado = pedidos.confirmarPedido(cliente, formulario.aProductos(datos), LocalDate.now())
        val pedido = resultado.pedido
        if (pedido == null) {
            _mensaje.value = resultado.faltantes.joinToString("; ") {
                "Faltan ${it.solicitados - it.disponibles} de ${it.producto.nombre}"
            }
            publicar()
            return Resultado.Error(_mensaje.value ?: "Sin stock")
        }
        _ultimoPedido.value = pedido
        _mensaje.value = "Pedido #${pedido.id} confirmado para ${pedido.cliente.nombre}"
        limpiar()
        return Resultado.Exito(pedido)
    }

    fun limpiarMensaje() {
        _mensaje.value = null
    }

    private fun tocar(campo: Campo) {
        _tocados.value = (_tocados.value ?: emptySet()) + campo
        publicar()
    }

    private fun limpiar() {
        _datos.value = DatosPedido()
        _tocados.value = emptySet()
        _intento.value = false
        publicar()
    }

    private fun publicar() {
        val datos = _datos.value ?: DatosPedido()
        _estado.value = EstadoFormulario(
            datos = datos,
            errores = formulario.errores(datos),
            tocados = _tocados.value ?: emptySet(),
            intentoEnviar = _intento.value ?: false
        )
    }
}
