@file:OptIn(ExperimentalMaterial3Api::class)

package com.nn.aplicaciondevuelo.ui.screens

import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.nn.aplicaciondevuelo.data.FlightEntity
import com.nn.aplicaciondevuelo.ui.vm.FlightListViewModel
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete


@Composable
fun FlightListScreen(vm: FlightListViewModel, onAdd: () -> Unit, onOpen: (Long) -> Unit) {
    val state by vm.state.collectAsState()

    val ctx = LocalContext.current
    Scaffold(
        topBar = { CenterAlignedTopAppBar(title = { Text("Registro de Vuelos") }) },
        floatingActionButton = {
            FloatingActionButton(onClick = {
                val vibrator = if (Build.VERSION.SDK_INT >= 31) {
                    val vmgr = ctx.getSystemService(VibratorManager::class.java); vmgr?.defaultVibrator
                } else ctx.getSystemService(Vibrator::class.java)
                vibrator?.vibrate(VibrationEffect.createOneShot(40, VibrationEffect.DEFAULT_AMPLITUDE))
                onAdd()
            }) { Text("+") }
        }
    ) { p ->
        AnimatedVisibility(
            visible = state.flights.isEmpty(),
            enter = fadeIn(), exit = fadeOut(),
            modifier = Modifier.fillMaxSize().padding(p)
        ) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("Sin vuelos. Agrega el primero con +")
            }
        }
        AnimatedVisibility(
            visible = state.flights.isNotEmpty(),
            enter = fadeIn(), exit = fadeOut(),
            modifier = Modifier.fillMaxSize().padding(p)
        ) {
            LazyColumn(Modifier.fillMaxSize().padding(12.dp)) {
                items(state.flights) { flight ->
                    FlightItem(flight = flight, onOpen = onOpen, onDelete = { vm.delete(flight) })
                    Spacer(Modifier.height(8.dp))
                }
            }
        }
    }
}

@Composable
private fun FlightItem(flight: FlightEntity, onOpen: (Long) -> Unit, onDelete: () -> Unit) {
    Card(Modifier.fillMaxWidth().clickable { onOpen(flight.id) }) {
        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            AsyncImage(model = flight.imageUri, contentDescription = null, modifier = Modifier.size(56.dp))
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text("${flight.flightNumber} • ${flight.airline}", fontWeight = FontWeight.SemiBold)
                Text("${flight.origin} → ${flight.destination}")
                AssistChip(onClick = {}, label = { Text(flight.status.name) })
            }
            IconButton(onClick = onDelete) { Icon(Icons.Default.Delete, contentDescription = "Eliminar") }
        }
    }
}
