package com.example.appinventario.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.appinventario.data.model.Item


@Composable
fun ItemCard(
    item: Item,
    nombreFamilia: String,
    nombreUbicacion: String
) {

    val stockBajo = item.stock != null &&
            item.stock < item.stockMinimo

    val colorEstado = if (stockBajo) {
        MaterialTheme.colorScheme.error
    } else {
        MaterialTheme.colorScheme.primary
    }

    Card(
        modifier = Modifier
            .fillMaxWidth(),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 2.dp
        ),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {

        Column(
            modifier = Modifier.padding(16.dp)
        ) {

            // NOMBRE DEL ARTÍCULO
            Text(
                text = item.nombre,
                style = MaterialTheme.typography.titleLarge
            )

            Spacer(modifier = Modifier.height(4.dp))

            // DESCRIPCIÓN
            Text(
                text = item.descripcion ?: "Sin descripción",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(12.dp))

            // FAMILIA
            Text(
                text = "Familia: $nombreFamilia",
                style = MaterialTheme.typography.bodyMedium
            )
            // UBICACION
            Text(
                text = "Ubicación: $nombreUbicacion",
                style = MaterialTheme.typography.bodyMedium
            )
            // TIPO
            Text(
                text = "Tipo: ${item.tipo}",
                style = MaterialTheme.typography.bodyMedium
            )

            Spacer(modifier = Modifier.height(12.dp))

            // INFORMACIÓN DE STOCK
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {

                Column {
                    Text(
                        text = "Stock",
                        style = MaterialTheme.typography.labelMedium
                    )

                    Text(
                        text = item.stock?.toString() ?: "N/D",
                        style = MaterialTheme.typography.titleMedium
                    )
                }

                Column {
                    Text(
                        text = "Stock mínimo",
                        style = MaterialTheme.typography.labelMedium
                    )

                    Text(
                        text = item.stockMinimo.toString(),
                        style = MaterialTheme.typography.titleMedium
                    )
                }

                Column {
                    Text(
                        text = "Estado",
                        style = MaterialTheme.typography.labelMedium
                    )

                    Text(
                        text = if (stockBajo) "Stock bajo" else "Correcto",
                        color = colorEstado,
                        style = MaterialTheme.typography.titleSmall
                    )
                }
            }

            // AVISO DE STOCK BAJO
            if (stockBajo) {

                Spacer(modifier = Modifier.height(12.dp))

                Surface(
                    color = MaterialTheme.colorScheme.errorContainer,
                    shape = MaterialTheme.shapes.small
                ) {

                    Text(
                        text = "¡Es necesario reponer este artículo!",
                        modifier = Modifier.padding(8.dp),
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        style = MaterialTheme.typography.labelMedium
                    )
                }
            }
        }
    }
}