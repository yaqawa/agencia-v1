package com.nn.aplicaciondevuelo.data

import androidx.room.TypeConverter
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

class Converters {
    private val f = DateTimeFormatter.ISO_LOCAL_DATE_TIME
    @TypeConverter fun fromDateTime(dt: LocalDateTime?): String? = dt?.format(f)
    @TypeConverter fun toDateTime(raw: String?): LocalDateTime? = raw?.let { LocalDateTime.parse(it, f) }
    @TypeConverter fun fromStatus(s: FlightStatus?): String? = s?.name
    @TypeConverter fun toStatus(raw: String?): FlightStatus? = raw?.let { FlightStatus.valueOf(it) }
}

