package com.example.pizzeria.servicio

import com.example.pizzeria.modelo.Repartidor
import com.example.pizzeria.modelo.Vehiculo
import com.example.pizzeria.repositorio.Repositorio
import com.example.pizzeria.utils.Resultado

// Reglas de repartidores: alta, disponibilidad y asignación a un pedido.
class ServicioRepartidores(
    private val repoRepartidores: Repositorio<Repartidor>
) {
    fun todos(): List<Repartidor> = repoRepartidores.todos()

    fun disponibles(): List<Repartidor> = todos().filter { it.disponible }

    fun agregar(nombre: String, telefono: String, vehiculo: Vehiculo): Resultado<Repartidor> {
        val limpio = nombre.trim()
        if (limpio.isEmpty()) return Resultado.Error("El nombre del repartidor es obligatorio")
        val repartidor = Repartidor(limpio, telefono, vehiculo)
        if (!repoRepartidores.agregar(repartidor)) {
            return Resultado.Error("Ya existe un repartidor llamado $limpio")
        }
        return Resultado.Exito(repartidor)
    }

    // Toma al primer repartidor libre y lo marca ocupado. Null si todos están en ruta
    fun asignarDisponible(): Repartidor? =
        disponibles().firstOrNull()?.also { it.ocupar() }

    // Devuelve al repartidor a la lista de disponibles (si hay uno asignado)
    fun liberar(repartidor: Repartidor?) {
        repartidor?.liberar()
    }
}
