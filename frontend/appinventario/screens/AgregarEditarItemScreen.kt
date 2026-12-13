
package com.example.appinventario.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.appinventario.data.model.Familia
import com.example.appinventario.data.model.Item
import com.example.appinventario.data.model.Ubicacion

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AgregarEditarItemScreen(
    familias: List<Familia>,
    ubicaciones: List<Ubicacion>,
    itemEditar: Item? = null,
    onGuardar: (
        String, String?, String, Int, Int?, Int?, Int
    ) -> Unit,
    onCancelar: () -> Unit,
    onEliminar: (Int) -> Unit
) {
    var nombre by remember(itemEditar) {
        mutableStateOf(itemEditar?.nombre ?: "")
    }

    var descripcion by remember(itemEditar) {
        mutableStateOf(itemEditar?.descripcion ?: "")
    }

    var tipo by remember(itemEditar) {
        mutableStateOf(itemEditar?.tipo ?: "CONSUMIBLE")
    }

    var familiaId by remember(itemEditar) {
        mutableStateOf(itemEditar?.familiaId)
    }

    var ubicacionId by remember(itemEditar) {
        mutableStateOf(itemEditar?.ubicacionId)
    }

    var stock by remember(itemEditar) {
        mutableStateOf(itemEditar?.stock?.toString() ?: "")
    }

    var stockMinimo by remember(itemEditar) {
        mutableStateOf(itemEditar?.stockMinimo?.toString() ?: "0")
    }

    var tipoAbierto by remember { mutableStateOf(false) }
    var familiaAbierta by remember { mutableStateOf(false) }
    var ubicacionAbierta by remember { mutableStateOf(false) }

    var mostrarDialogoEliminar by remember {
        mutableStateOf(false)
    }
    val nombreFamilia = familias.find {
        it.id == familiaId
    }?.nombre ?: "Selecciona una familia"

    val nombreUbicacion = ubicaciones.find {
        it.id == ubicacionId
    }?.nombre ?: "Sin ubicación"

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = if (itemEditar == null) {
                "Nuevo artículo"
            } else {
                "Editar artículo"
            },
            style = MaterialTheme.typography.headlineSmall
        )

        OutlinedTextField(
            value = nombre,
            onValueChange = { nombre = it },
            label = { Text("Nombre") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        OutlinedTextField(
            value = descripcion,
            onValueChange = { descripcion = it },
            label = { Text("Descripción") },
            modifier = Modifier.fillMaxWidth()
        )

        // Tipo de artículo
        ExposedDropdownMenuBox(
            expanded = tipoAbierto,
            onExpandedChange = { tipoAbierto = !tipoAbierto }
        ) {
            OutlinedTextField(
                value = tipo,
                onValueChange = {},
                readOnly = true,
                label = { Text("Tipo") },
                trailingIcon = {
                    ExposedDropdownMenuDefaults.TrailingIcon(tipoAbierto)
                },
                modifier = Modifier.menuAnchor().fillMaxWidth()
            )

            ExposedDropdownMenu(
                expanded = tipoAbierto,
                onDismissRequest = { tipoAbierto = false }
            ) {
                listOf("CONSUMIBLE", "HERRAMIENTA").forEach {
                    DropdownMenuItem(
                        text = { Text(it) },
                        onClick = {
                            tipo = it
                            tipoAbierto = false
                        }
                    )
                }
            }
        }

        // Familia
        ExposedDropdownMenuBox(
            expanded = familiaAbierta,
            onExpandedChange = {
                familiaAbierta = !familiaAbierta
            }
        ) {
            OutlinedTextField(
                value = nombreFamilia,
                onValueChange = {},
                readOnly = true,
                label = { Text("Familia") },
                trailingIcon = {
                    ExposedDropdownMenuDefaults.TrailingIcon(familiaAbierta)
                },
                modifier = Modifier.menuAnchor().fillMaxWidth()
            )

            ExposedDropdownMenu(
                expanded = familiaAbierta,
                onDismissRequest = { familiaAbierta = false }
            ) {
                familias.forEach { familia ->
                    DropdownMenuItem(
                        text = { Text(familia.nombre) },
                        onClick = {
                            familiaId = familia.id
                            familiaAbierta = false
                        }
                    )
                }
            }
        }

        // Ubicación
        ExposedDropdownMenuBox(
            expanded = ubicacionAbierta,
            onExpandedChange = {
                ubicacionAbierta = !ubicacionAbierta
            }
        ) {
            OutlinedTextField(
                value = nombreUbicacion,
                onValueChange = {},
                readOnly = true,
                label = { Text("Ubicación") },
                trailingIcon = {
                    ExposedDropdownMenuDefaults.TrailingIcon(ubicacionAbierta)
                },
                modifier = Modifier.menuAnchor().fillMaxWidth()
            )

            ExposedDropdownMenu(
                expanded = ubicacionAbierta,
                onDismissRequest = { ubicacionAbierta = false }
            ) {
                DropdownMenuItem(
                    text = { Text("Sin ubicación") },
                    onClick = {
                        ubicacionId = null
                        ubicacionAbierta = false
                    }
                )

                ubicaciones.forEach { ubicacion ->
                    DropdownMenuItem(
                        text = { Text(ubicacion.nombre) },
                        onClick = {
                            ubicacionId = ubicacion.id
                            ubicacionAbierta = false
                        }
                    )
                }
            }
        }

        OutlinedTextField(
            value = stock,
            onValueChange = { stock = it },
            label = { Text("Stock") },
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Number
            ),
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = stockMinimo,
            onValueChange = { stockMinimo = it },
            label = { Text("Stock mínimo") },
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Number
            ),
            modifier = Modifier.fillMaxWidth()
        )
        if (itemEditar != null) {
            Button(
                onClick = {
                    mostrarDialogoEliminar = true
                },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.error
                )
            ) {
                Text("Eliminar artículo")
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedButton(
                onClick = onCancelar,
                modifier = Modifier.weight(1f)
            ) {
                Text("Cancelar")
            }

            Button(
                onClick = {
                    val stockValor = stock.toIntOrNull()
                    val minimoValor = stockMinimo.toIntOrNull()

                    if (
                        nombre.isNotBlank() &&
                        familiaId != null &&
                        minimoValor != null &&
                        minimoValor >= 0 &&
                        (stock.isBlank() ||
                                (stockValor != null && stockValor >= 0))
                    ) {
                        onGuardar(
                            nombre.trim(),
                            descripcion.trim().ifBlank { null },
                            tipo,
                            familiaId!!,
                            ubicacionId,
                            stockValor,
                            minimoValor
                        )
                    }
                },
                modifier = Modifier.weight(1f),
                enabled = nombre.isNotBlank() &&
                        familiaId != null &&
                        stockMinimo.toIntOrNull()?.let { it >= 0 } == true &&
                        (stock.isBlank() ||
                                stock.toIntOrNull()?.let { it >= 0 } == true)
            ) {
                Text(
                    if (itemEditar == null) "Guardar" else "Guardar cambios"
                )
            }
        }
    }
    // DIÁLOGO DE CONFIRMACIÓN PARA ELIMINAR
    if (mostrarDialogoEliminar && itemEditar != null) {
        AlertDialog(
            onDismissRequest = {
                mostrarDialogoEliminar = false
            },
            title = {
                Text("Eliminar artículo")
            },
            text = {
                Text(
                    "¿Estás seguro de que quieres eliminar " +
                            "\"${itemEditar.nombre}\"? Esta acción no se puede deshacer."
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onEliminar(itemEditar.id)
                    }
                ) {
                    Text(
                        "Eliminar",
                        color = MaterialTheme.colorScheme.error
                    )
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        mostrarDialogoEliminar = false
                    }
                ) {
                    Text("Cancelar")
                }
            }
        )
    }
}

