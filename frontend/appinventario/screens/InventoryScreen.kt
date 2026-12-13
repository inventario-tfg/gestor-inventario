package com.example.appinventario.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.OutlinedTextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.appinventario.ui.components.ItemCard
import com.example.appinventario.ui.viewmodel.InventoryViewModel
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Button
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.runtime.*
import com.example.appinventario.data.model.Item
import com.example.appinventario.ui.screens.AgregarEditarItemScreen
import androidx.compose.material3.Card
import androidx.compose.foundation.clickable
import com.example.appinventario.ui.screens.AgregarEditarItemScreen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InventoryScreen(
    viewModel: InventoryViewModel = viewModel()
) {

    val items by viewModel.itemsFiltrados
    val familias by viewModel.familias
    val textoBusqueda by viewModel.textoBusqueda
    val familiaSeleccionada by viewModel.familiaSeleccionada
    val ubicaciones by viewModel.ubicaciones

    var desplegableAbierto by remember {
        mutableStateOf(false)
    }
    var mostrarFormulario by remember { mutableStateOf(false) }
    var itemSeleccionado by remember {
        mutableStateOf<Item?>(null)
    }
    val nombreFamilia = familias.find {
        it.id == familiaSeleccionada
    }?.nombre ?: "Todas las familias"
    if (mostrarFormulario) {
        AgregarEditarItemScreen(
            familias = familias,
            ubicaciones = ubicaciones,
            itemEditar = itemSeleccionado,

            onGuardar = { nombre, descripcion, tipo,
                          familiaId, ubicacionId, stock, stockMinimo ->

                if (itemSeleccionado == null) {
                    // Crear artículo
                    viewModel.agregarItem(
                        nombre = nombre,
                        descripcion = descripcion,
                        tipo = tipo,
                        familiaId = familiaId,
                        ubicacionId = ubicacionId,
                        stock = stock,
                        stockMinimo = stockMinimo
                    )
                } else {
                    // Actualizar artículo
                    viewModel.actualizarItem(
                        id = itemSeleccionado!!.id,
                        nombre = nombre,
                        descripcion = descripcion,
                        tipo = tipo,
                        familiaId = familiaId,
                        ubicacionId = ubicacionId,
                        stock = stock,
                        stockMinimo = stockMinimo
                    )
                }

                mostrarFormulario = false
                itemSeleccionado = null
            },

            onCancelar = {
                mostrarFormulario = false
                itemSeleccionado = null
            },
            onEliminar = { id ->
                viewModel.eliminarItem(id)
                mostrarFormulario = false
                itemSeleccionado = null
            }
        )

        return
    }
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text("Mi inventario")
                }
            )
        }
    ) { paddingValues ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
        ) {

            // BUSCADOR
            OutlinedTextField(
                value = textoBusqueda,
                onValueChange = { texto ->
                    viewModel.actualizarBusqueda(texto)
                },
                label = {
                    Text("Buscar artículo")
                },
                placeholder = {
                    Text("Introduce el nombre...")
                },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
            Spacer(modifier = Modifier.height(12.dp))

            Button(
                onClick = {
                    mostrarFormulario = true
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Añadir artículo")
            }

            Spacer(modifier = Modifier.height(12.dp))
            Spacer(modifier = Modifier.height(12.dp))

            // FILTRO POR FAMILIA
            ExposedDropdownMenuBox(
                expanded = desplegableAbierto,
                onExpandedChange = {
                    desplegableAbierto = !desplegableAbierto
                }
            ) {

                OutlinedTextField(
                    value = nombreFamilia,
                    onValueChange = {},xb
                    readOnly = true,
                    label = {
                        Text("Filtrar por familia")
                    },
                    trailingIcon = {
                        ExposedDropdownMenuDefaults.TrailingIcon(
                            expanded = desplegableAbierto
                        )
                    },
                    modifier = Modifier
                        .menuAnchor()
                        .fillMaxWidth()
                )

                ExposedDropdownMenu(
                    expanded = desplegableAbierto,
                    onDismissRequest = {
                        desplegableAbierto = false
                    }
                ) {

                    // OPCIÓN TODAS LAS FAMILIAS
                    DropdownMenuItem(
                        text = {
                            Text("Todas las familias")
                        },
                        onClick = {
                            viewModel.seleccionarFamilia(null)
                            desplegableAbierto = false
                        }
                    )

                    // LISTA DE FAMILIAS
                    familias.forEach { familia ->

                        DropdownMenuItem(
                            text = {
                                Text(familia.nombre)
                            },
                            onClick = {
                                viewModel.seleccionarFamilia(familia.id)
                                desplegableAbierto = false
                            }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Artículos encontrados: ${items.size}",
                style = MaterialTheme.typography.titleMedium
            )

            Spacer(modifier = Modifier.height(12.dp))

            // LISTA DE ARTÍCULOS
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {

                items(items) { item ->

                    val nombreFamilia = familias.find {
                        it.id == item.familiaId
                    }?.nombre ?: "Sin familia"

                    val nombreUbicacion = ubicaciones.find {
                        it.id == item.ubicacionId
                    }?.nombre ?: "Sin ubicación"

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                itemSeleccionado = item
                                mostrarFormulario = true
                            }
                    ) {
                        ItemCard(
                            item = item,
                            nombreFamilia = nombreFamilia,
                            nombreUbicacion = nombreUbicacion
                        )
                    }
                }
            }
        }
    }
}