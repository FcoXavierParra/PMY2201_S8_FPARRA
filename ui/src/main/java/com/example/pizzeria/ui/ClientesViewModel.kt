package com.example.pizzeria.ui

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.pizzeria.modelo.Vehiculo
import com.example.pizzeria.servicio.ServicioClientes
import com.example.pizzeria.servicio.ServicioRepartidores
import com.example.pizzeria.utils.Resultado
import com.example.pizzeria.utils.formatearTelefono

// Pantalla de clientes y repartidores: listados y alta de repartidores.
class ClientesViewModel(
    private val clientes: ServicioClientes,
    private val repartidores: ServicioRepartidores
) : ViewModel() {

    private val _clientes = MutableLiveData<List<FilaClienteUi>>()
    val filasClientes: LiveData<List<FilaClienteUi>> = _clientes

    private val _repartidores = MutableLiveData<List<FilaRepartidorUi>>()
    val filasRepartidores: LiveData<List<FilaRepartidorUi>> = _repartidores

    private val _mensaje = MutableLiveData<String?>()
    val mensaje: LiveData<String?> = _mensaje

    init {
        refrescar()
    }

    fun refrescar() {
        _clientes.value = clientes.clientes().map {
            FilaClienteUi(nombre = it.nombre, detalle = "${it.correo} · ${it.direccion}")
        }
        _repartidores.value = repartidores.todos().map {
            FilaRepartidorUi(
                nombre = it.nombre,
                detalle = "${it.telefono} · ${it.vehiculo.etiqueta}",
                estado = if (it.disponible) "Disponible" else "En ruta"
            )
        }
    }

    // Valida y agrega; los errores de formato se muestran en el formulario, los de negocio en el mensaje
    fun agregarRepartidor(nombre: String, telefono: String, vehiculo: Vehiculo): Resultado<Unit> {
        FormularioRepartidor.errorNombre(nombre)?.let { return fallo(it) }
        FormularioRepartidor.errorTelefono(telefono)?.let { return fallo(it) }
        val telefonoFormateado = formatearTelefono(telefono) ?: telefono
        return when (val r = repartidores.agregar(nombre, telefonoFormateado, vehiculo)) {
            is Resultado.Exito -> {
                _mensaje.value = "Repartidor ${r.valor.nombre} agregado"
                refrescar()
                Resultado.Exito(Unit)
            }
            is Resultado.Error -> fallo(r.mensaje)
        }
    }

    fun limpiarMensaje() {
        _mensaje.value = null
    }

    private fun fallo(texto: String): Resultado<Unit> {
        _mensaje.value = texto
        return Resultado.Error(texto)
    }
}
