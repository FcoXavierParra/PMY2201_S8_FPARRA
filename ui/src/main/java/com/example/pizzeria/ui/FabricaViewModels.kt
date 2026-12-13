package com.example.pizzeria.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.pizzeria.datos.Contenedor

// Crea los ViewModels con sus dependencias tomadas del contenedor recibido (inyección por constructor).
// Los ViewModels no conocen ContenedorCompartido: la composición la hace quien construye la fábrica.
class FabricaViewModels(private val contenedor: Contenedor) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T = when {
        modelClass.isAssignableFrom(ClientesViewModel::class.java) -> ClientesViewModel(
            clientes = contenedor.clientes,
            repartidores = contenedor.repartidores
        )
        modelClass.isAssignableFrom(ConfirmacionViewModel::class.java) -> ConfirmacionViewModel(
            pedidos = contenedor.pedidos
        )
        modelClass.isAssignableFrom(InicioViewModel::class.java) -> InicioViewModel(
            pedidos = contenedor.pedidos,
            repartidores = contenedor.repartidores
        )
        modelClass.isAssignableFrom(NuevoPedidoViewModel::class.java) -> NuevoPedidoViewModel(
            pedidos = contenedor.pedidos
        )
        modelClass.isAssignableFrom(PedidosViewModel::class.java) -> PedidosViewModel(
            pedidos = contenedor.pedidos
        )
        else -> throw IllegalArgumentException("ViewModel desconocido: ${modelClass.name}")
    } as T
}
