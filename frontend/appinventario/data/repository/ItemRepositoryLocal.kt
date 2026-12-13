
package com.example.appinventario.data.repository

import com.example.appinventario.data.model.Item
import com.example.appinventario.data.model.Familia
import com.example.appinventario.data.model.Ubicacion

class ItemRepositoryLocal : ItemRepository {

    // Lista de artículos
    private val items = mutableListOf(
        Item(
            id = 1,
            nombre = "Taladro Bosch",
            descripcion = "Taladro percutor",
            tipo = "HERRAMIENTA",
            familiaId = 1,
            ubicacionId = 1,
            stock = 4,
            stockMinimo = 2
        ),
        Item(
            id = 2,
            nombre = "Discos de corte",
            descripcion = "Discos para radial",
            tipo = "CONSUMIBLE",
            familiaId = 2,
            ubicacionId = 2,
            stock = 25,
            stockMinimo = 10
        ),
        Item(
            id = 3,
            nombre = "Calibre digital",
            descripcion = "Calibre digital de precisión",
            tipo = "HERRAMIENTA",
            familiaId = 3,
            ubicacionId = 1,
            stock = 2,
            stockMinimo = 5
        ),
        Item(
            id = 4,
            nombre = "Guantes de protección",
            descripcion = "Guantes de trabajo",
            tipo = "CONSUMIBLE",
            familiaId = 2,
            ubicacionId = 3,
            stock = 8,
            stockMinimo = 15
        )
    )

    override fun obtenerItems(): List<Item> {
        return items.toList()
    }

    override fun obtenerFamilias(): List<Familia> {
        return listOf(
            Familia(1, "Herramientas eléctricas", "Herramientas eléctricas"),
            Familia(2, "Consumibles de corte", "Material consumible"),
            Familia(3, "Medición", "Instrumentos de medición")
        )
    }

    override fun obtenerUbicaciones(): List<Ubicacion> {
        return listOf(
            Ubicacion(1, "Almacén principal", "Almacén general del taller"),
            Ubicacion(2, "Estantería A", "Estantería de consumibles"),
            Ubicacion(3, "Estantería B", "Estantería de material auxiliar")
        )
    }

    override fun agregarItem(item: Item) {
        items.add(item)
    }

    override fun actualizarItem(item: Item) {
        val indice = items.indexOfFirst {
            it.id == item.id
        }

        if (indice != -1) {
            items[indice] = item
        }
    }

    override fun eliminarItem(id: Int) {
        items.removeAll { item ->
            item.id == id
        }
    }
}
