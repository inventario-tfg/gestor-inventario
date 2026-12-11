package com.example.appinventario.data.model

data class Item(
    val id: Int,
    val nombre: String,
    val descripcion: String?,
    val tipo: String,
    val familiaId: Int,
    val ubicacionId: Int?,
    val stock: Int?,
    val stockMinimo: Int
)