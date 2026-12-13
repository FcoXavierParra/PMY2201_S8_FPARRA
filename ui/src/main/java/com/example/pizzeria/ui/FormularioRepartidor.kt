package com.example.pizzeria.ui

import com.example.pizzeria.utils.formatearTelefono

// Validación de presentación del alta de repartidor
object FormularioRepartidor {
    fun errorNombre(nombre: String): String? =
        if (nombre.isBlank()) "Ingresa el nombre del repartidor" else null

    fun errorTelefono(telefono: String): String? =
        if (formatearTelefono(telefono) == null) "Teléfono no válido, ej. +56 9 1234 5678" else null
}
