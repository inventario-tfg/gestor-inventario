package com.example.appinventario.ui.viewmodel
import androidx.lifecycle.ViewModel
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.State
import com.example.appinventario.data.model.Familia
import com.example.appinventario.data.model.Item
import com.example.appinventario.data.model.Ubicacion
import com.example.appinventario.data.repository.ItemRepository
import com.example.appinventario.data.repository.ItemRepositoryLocal


class InventoryViewModel : ViewModel() {

    private val repository: ItemRepository = ItemRepositoryLocal()

    // Lista completa de artículos
    private val _items = mutableStateOf<List<Item>>(emptyList())
    val items: State<List<Item>> = _items

    // Lista de familias
    private val _familias = mutableStateOf<List<Familia>>(emptyList())
    val familias: State<List<Familia>> = _familias

    // Lista de ubicaciones
    private val _ubicaciones = mutableStateOf<List<Ubicacion>>(emptyList())
    val ubicaciones: State<List<Ubicacion>> = _ubicaciones

    // Texto de búsqueda
    private val _textoBusqueda = mutableStateOf("")
    val textoBusqueda: State<String> = _textoBusqueda

    // Familia seleccionada
    private val _familiaSeleccionada = mutableStateOf<Int?>(null)
    val familiaSeleccionada: State<Int?> = _familiaSeleccionada

    // Artículos filtrados
    private val _itemsFiltrados = mutableStateOf<List<Item>>(emptyList())
    val itemsFiltrados: State<List<Item>> = _itemsFiltrados

    init {
        cargarDatos()
    }

    private fun cargarDatos() {
        _items.value = repository.obtenerItems()
        _familias.value = repository.obtenerFamilias()
        _ubicaciones.value = repository.obtenerUbicaciones()
        filtrarItems()
    }

    fun actualizarBusqueda(texto: String) {
        _textoBusqueda.value = texto
        filtrarItems()
    }

    fun seleccionarFamilia(familiaId: Int?) {
        _familiaSeleccionada.value = familiaId
        filtrarItems()
    }

    private fun filtrarItems() {

        _itemsFiltrados.value = _items.value.filter { item ->

            val coincideNombre = item.nombre.contains(
                _textoBusqueda.value,
                ignoreCase = true
            )

            val coincideFamilia =
                _familiaSeleccionada.value == null ||
                        item.familiaId == _familiaSeleccionada.value

            coincideNombre && coincideFamilia
        }
    }

    fun agregarItem(
        nombre: String,
        descripcion: String?,
        tipo: String,
        familiaId: Int,
        ubicacionId: Int?,
        stock: Int?,
        stockMinimo: Int
    ) {
        // Generamos un identificador nuevo
        val nuevoId = (_items.value.maxOfOrNull { it.id } ?: 0) + 1

        // Creamos el nuevo artículo
        val nuevoItem = Item(
            id = nuevoId,
            nombre = nombre,
            descripcion = descripcion,
            tipo = tipo,
            familiaId = familiaId,
            ubicacionId = ubicacionId,
            stock = stock,
            stockMinimo = stockMinimo
        )

        // Lo guardamos en el repositorio
        repository.agregarItem(nuevoItem)

        // Actualizamos la lista de artículos
        _items.value = repository.obtenerItems()

        // Actualizamos los resultados filtrados
        filtrarItems()
    }
    fun actualizarItem(
        id: Int,
        nombre: String,
        descripcion: String?,
        tipo: String,
        familiaId: Int,
        ubicacionId: Int?,
        stock: Int?,
        stockMinimo: Int
    ) {// Creamos el artículo actualizado
    val itemActualizado = Item(
        id = id,
        nombre = nombre,
        descripcion = descripcion,
        tipo = tipo,
        familiaId = familiaId,
        ubicacionId = ubicacionId,
        stock = stock,
        stockMinimo = stockMinimo
    )

    // Actualizamos el repositorio
    repository.actualizarItem(itemActualizado)

    // Recargamos la lista
    _items.value = repository.obtenerItems()

    // Aplicamos de nuevo los filtros
    filtrarItems()
}
    fun eliminarItem(id: Int) {

        // Eliminamos el artículo del repositorio
        repository.eliminarItem(id)

        // Actualizamos la lista de artículos
        _items.value = repository.obtenerItems()

        // Volvemos a aplicar los filtros
        filtrarItems()
    }
}