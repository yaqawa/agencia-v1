@file:OptIn(ExperimentalMaterial3Api::class)

package com.nn.aplicaciondevuelo.ui.screens

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.res.stringResource

import androidx.compose.ui.text.input.KeyboardType

import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.nn.aplicaciondevuelo.ui.vm.FlightFormViewModel
import java.time.LocalDateTime
import java.time.ZoneId
import java.util.Calendar

@Composable
fun FlightFormScreen(vm: FlightFormViewModel, onDone: () -> Unit) {
    val form by vm.form.collectAsState()
    val errors by vm.errors.collectAsState()
    val ctx = LocalContext.current

    val imgPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) vm.update { f -> f.copy(imageUri = uri.toString()) }
    }

    fun pickDateTime(isDeparture: Boolean) {
        val current = if (isDeparture) form.departure else form.arrival
        val cal = Calendar.getInstance().apply {
            timeInMillis = current.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
        }
        DatePickerDialog(
            ctx,
            { _, y, m, d ->
                TimePickerDialog(
                    ctx,
                    { _, h, min ->
                        val dt = LocalDateTime.of(y, m + 1, d, h, min)
                        vm.update { f -> if (isDeparture) f.copy(departure = dt) else f.copy(arrival = dt) }
                    }, cal.get(Calendar.HOUR_OF_DAY), cal.get(Calendar.MINUTE), true
                ).show()
            }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)
        ).show()
    }

    Scaffold(
        topBar = { CenterAlignedTopAppBar(title = { Text(if (form.id == 0L) "Nuevo vuelo" else "Editar vuelo") }) },
        bottomBar = { BottomAppBar(actions = { Button(onClick = { vm.save(onDone) }) { Text("Guardar") } }) }
    ) { p ->
        Column(Modifier.padding(p).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {

            OutlinedTextField(
                value = form.flightNumber,
                onValueChange = { value -> vm.update { f -> f.copy(flightNumber = value.uppercase().take(8)) } },
                label = { Text("N° de vuelo (ej: LA123)") },
                isError = errors.flightNumber != null
            )
            if (errors.flightNumber != null) Text(errors.flightNumber!!, color = MaterialTheme.colorScheme.error)

            OutlinedTextField(
                value = form.airline,
                onValueChange = { value -> vm.update { f -> f.copy(airline = value) } },
                label = { Text("Aerolínea") },
                isError = errors.airline != null
            )
            if (errors.airline != null) Text(errors.airline!!, color = MaterialTheme.colorScheme.error)

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = form.origin,
                    onValueChange = { value -> vm.update { f -> f.copy(origin = value.uppercase().take(3)) } },
                    label = { Text("Origen (IATA)") },
                    modifier = Modifier.weight(1f),
                    isError = errors.origin != null
                )
                OutlinedTextField(
                    value = form.destination,
                    onValueChange = { value -> vm.update { f -> f.copy(destination = value.uppercase().take(3)) } },
                    label = { Text("Destino (IATA)") },
                    modifier = Modifier.weight(1f),
                    isError = errors.destination != null
                )
            }
            if (errors.origin != null || errors.destination != null) {
                Text((errors.origin ?: errors.destination)!!, color = MaterialTheme.colorScheme.error)
            }

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = form.departure.toString(),
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Salida") },
                    modifier = Modifier.weight(1f)
                )
                Button(onClick = { pickDateTime(true) }) { Text("Cambiar") }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = form.arrival.toString(),
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Llegada") },
                    modifier = Modifier.weight(1f)
                )
                Button(onClick = { pickDateTime(false) }) { Text("Cambiar") }
            }
            if (errors.time != null) Text(errors.time!!, color = MaterialTheme.colorScheme.error)

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = form.seat,
                    onValueChange = { value -> vm.update { f -> f.copy(seat = value) } },
                    label = { Text("Asiento (opcional)") },
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = form.price,
                    onValueChange = { value ->
                        val cleaned = value.filter { ch -> ch.isDigit() || ch == '.' }
                        vm.update { f -> f.copy(price = cleaned) }
                    },
                    label = { Text("Precio (opcional)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f)
                )
            }


            val statusText = stringResource(id = form.status.titleRes)
            OutlinedTextField(
                value = statusText,
                onValueChange = { },
                label = { Text("Estado") },
                readOnly = true
            )


            OutlinedTextField(
                value = form.notes,
                onValueChange = { value -> vm.update { f -> f.copy(notes = value) } },
                label = { Text("Notas") },
                minLines = 3
            )

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Button(onClick = {
                    imgPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                }) { Text("Adjuntar imagen") }
                if (form.imageUri != null) {
                    AsyncImage(model = form.imageUri, contentDescription = null, modifier = Modifier.size(72.dp))
                }
            }
        }
    }
}
