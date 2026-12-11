package com.example.appinventario.data.repository

import com.example.appinventario.data.model.Familia
import com.example.appinventario.data.model.Item
import com.example.appinventario.data.model.Ubicacion

interface ItemRepository {
    fun obtenerItems(): List<Item>
    fun obtenerFamilias(): List<Familia>
    fun obtenerUbicaciones(): List<Ubicacion>

    fun agregarItem(item: Item)
    fun actualizarItem(item: Item)
    fun eliminarItem(id: Int)
}