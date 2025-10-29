package com.nn.aplicaciondevuelo.ui.vm

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nn.aplicaciondevuelo.core.Validation
import com.nn.aplicaciondevuelo.data.FlightEntity
import com.nn.aplicaciondevuelo.data.FlightRepository
import com.nn.aplicaciondevuelo.data.FlightStatus
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.time.LocalDateTime

class FlightFormViewModel(private val repo: FlightRepository) : ViewModel() {

    data class Form(
        val id: Long = 0,
        val flightNumber: String = "",
        val airline: String = "",
        val origin: String = "",
        val destination: String = "",
        val departure: LocalDateTime = LocalDateTime.now().plusDays(1),
        val arrival: LocalDateTime = LocalDateTime.now().plusDays(1).plusHours(2),
        val seat: String = "",
        val price: String = "",
        val status: FlightStatus = FlightStatus.SCHEDULED,
        val notes: String = "",
        val imageUri: String? = null
    )

    data class Errors(
        val flightNumber: String? = null,
        val airline: String? = null,
        val origin: String? = null,
        val destination: String? = null,
        val time: String? = null
    )

    private val _form = MutableStateFlow(Form())
    val form: StateFlow<Form> = _form

    private val _errors = MutableStateFlow(Errors())
    val errors: StateFlow<Errors> = _errors

    fun reset() { _form.value = Form(); _errors.value = Errors() }

    fun load(id: Long) = viewModelScope.launch {
        repo.get(id)?.let { e ->
            _form.value = Form(
                id = e.id,
                flightNumber = e.flightNumber,
                airline = e.airline,
                origin = e.origin,
                destination = e.destination,
                departure = e.departure,
                arrival = e.arrival,
                seat = e.seat.orEmpty(),
                price = e.price?.toString().orEmpty(),
                status = e.status,
                notes = e.notes.orEmpty(),
                imageUri = e.imageUri
            )
        }
    }

    fun update(transform: (Form) -> Form) { _form.value = transform(_form.value) }

    private fun validate(): Boolean {
        val f = _form.value
        val errs = Errors(
            flightNumber = if (!Validation.flightNumber(f.flightNumber)) "Formato inválido (ej: LA123)" else null,
            airline = if (!Validation.nonEmpty(f.airline)) "Obligatorio" else null,
            origin = if (!Validation.iata(f.origin)) "IATA 3 letras" else null,
            destination = if (!Validation.iata(f.destination)) "IATA 3 letras" else null,
            time = if (f.arrival.isBefore(f.departure)) "Llegada debe ser posterior a salida" else null
        )
        _errors.value = errs
        return listOf(errs.flightNumber, errs.airline, errs.origin, errs.destination, errs.time).all { it == null }
    }

    fun save(onDone: () -> Unit) {
        if (!validate()) return
        viewModelScope.launch {
            val f = _form.value
            val entity = FlightEntity(
                id = f.id,
                flightNumber = f.flightNumber.trim().uppercase(),
                airline = f.airline.trim(),
                origin = f.origin.trim().uppercase(),
                destination = f.destination.trim().uppercase(),
                departure = f.departure,
                arrival = f.arrival,
                seat = f.seat.ifBlank { null },
                price = f.price.toDoubleOrNull(),
                status = f.status,
                notes = f.notes.ifBlank { null },
                imageUri = f.imageUri
            )
            repo.save(entity)
            onDone()
        }
    }
}
