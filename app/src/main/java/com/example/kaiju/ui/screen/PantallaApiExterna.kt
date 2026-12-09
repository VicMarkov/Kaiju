
package com.example.kaiju.ui.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import coil3.compose.SubcomposeAsyncImage
import com.example.kaiju.viewmodel.ApiExternaEstado

@Composable
fun PantallaApiExterna(
    estado: ApiExternaEstado,
    onConsultarGato: () -> Unit,
    onVolver: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        OutlinedButton(
            onClick = onVolver,
            modifier = Modifier.align(Alignment.Start)
        ) {
            Text("Volver al catálogo")
        }

        Text(
            text = "Sorpresa felina",
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.primary
        )

        Text(
            text = "¡Descubriste el Easter Egg de Kaiju!"
        )

        Text(
            text = "Fotografías e información obtenidas desde The Cat API.",
            style = MaterialTheme.typography.bodySmall
        )

        HorizontalDivider()

        if (estado.cargando) {
            CircularProgressIndicator()

            Text("Buscando un gato...")
        }

        if (estado.error != null) {
            Text(
                text = estado.error,
                color = MaterialTheme.colorScheme.error
            )

            OutlinedButton(onClick = onConsultarGato) {
                Text("Reintentar")
            }
        }

        estado.gato?.let { gato ->

            SubcomposeAsyncImage(
                model = gato.imagenUrl,
                contentDescription =
                    "Fotografía de un gato de raza ${gato.nombreRaza}",
                modifier = Modifier
                    .fillMaxWidth()
                    .height(240.dp),
                contentScale = ContentScale.Crop,
                loading = {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                },
                error = {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("No se pudo cargar la fotografía")
                    }
                }
            )

            Text(
                text = gato.nombreRaza,
                style = MaterialTheme.typography.titleLarge
            )

            Text("Origen: ${gato.origen}")

            Text(
                text = "Temperamento: ${gato.temperamento}"
            )

            Text(
                text = "Esperanza de vida: ${gato.esperanzaVida} años"
            )

            HorizontalDivider()
        }

        if (estado.gato != null) {
            Button(
                onClick = onConsultarGato,
                enabled = !estado.cargando
            ) {
                Text("Otro gato")
            }
        }
    }
}
