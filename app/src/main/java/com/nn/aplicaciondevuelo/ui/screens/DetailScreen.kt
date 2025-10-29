@file:OptIn(ExperimentalMaterial3Api::class)

package com.nn.aplicaciondevuelo.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.nn.aplicaciondevuelo.data.FlightEntity
import com.nn.aplicaciondevuelo.data.FlightRepository
import androidx.compose.ui.res.stringResource

@Composable
fun DetailScreen(id: Long, repo: FlightRepository, onEdit: () -> Unit) {
    var flight by remember { mutableStateOf<FlightEntity?>(null) }
    LaunchedEffect(id) { flight = repo.get(id) }

    Scaffold(
        topBar = { CenterAlignedTopAppBar(title = { Text("Detalle de vuelo") }) },
        bottomBar = { BottomAppBar(actions = { Button(onClick = onEdit) { Text("Editar") } }) }
    ) { p ->
        flight?.let { f ->
            Column(Modifier.padding(p).padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("${f.flightNumber} • ${f.airline}", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Text("${f.origin} → ${f.destination}")
                Text("Salida: ${f.departure}")
                Text("Llegada: ${f.arrival}")
                if (f.seat != null) Text("Asiento: ${f.seat}")
                if (f.price != null) Text("Precio: ${f.price}")
                AssistChip(onClick = {}, label = { Text(stringResource(id = f.status.titleRes)) })

                if (f.imageUri != null) AsyncImage(model = f.imageUri, contentDescription = null, modifier = Modifier.fillMaxWidth().height(180.dp))
                if (!f.notes.isNullOrBlank()) Text("Notas: ${f.notes}")
            }
        } ?: Column(Modifier.padding(p).padding(16.dp)) { Text("Cargando...") }
    }
}
