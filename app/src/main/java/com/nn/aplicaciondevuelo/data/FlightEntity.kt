package com.nn.aplicaciondevuelo.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.LocalDateTime

@Entity(tableName = "flights")
data class FlightEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val flightNumber: String,
    val airline: String,
    val origin: String,        // IATA
    val destination: String,   // IATA
    val departure: LocalDateTime,
    val arrival: LocalDateTime,
    val seat: String? = null,
    val price: Double? = null,
    val status: FlightStatus = FlightStatus.SCHEDULED,
    val notes: String? = null,
    val imageUri: String? = null
)
