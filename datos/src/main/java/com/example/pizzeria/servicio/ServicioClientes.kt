package com.example.pizzeria.servicio

import com.example.pizzeria.modelo.Cliente
import com.example.pizzeria.repositorio.Repositorio

// Reglas de clientes (SRP: no sabe de stock, pedidos ni repartidores).
// Depende de una interfaz de repositorio, no de la lista concreta.
class ServicioClientes(
    private val repoClientes: Repositorio<Cliente>
) {
    fun clientes(): List<Cliente> = repoClientes.todos()

    // Si ya existe un cliente con el mismo nombre y correo, se reutiliza y se actualizan sus datos de contacto
    fun registrarCliente(cliente: Cliente): ResultadoRegistro {
        repoClientes.buscar(cliente)?.let { existente ->
            return ResultadoRegistro(existente, esNuevo = false, datosActualizados = existente.actualizarContacto(cliente))
        }
        repoClientes.agregar(cliente)
        return ResultadoRegistro(cliente, esNuevo = true)
    }
}

// Lo que se informa después de registrar (o reutilizar) un cliente
data class ResultadoRegistro(
    val cliente: Cliente,
    val esNuevo: Boolean,
    // Campos de contacto del cliente existente que se reemplazaron por los nuevos
    val datosActualizados: List<String> = emptyList()
)
