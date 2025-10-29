package com.nn.aplicaciondevuelo.core

object Validation {
    private val iataRegex = Regex("^[A-Z]{3}$")
    private val flightRegex = Regex("^[A-Z0-9]{2,4}-?[0-9]{1,4}$")

    fun nonEmpty(value: String) = value.trim().isNotEmpty()
    fun iata(code: String) = iataRegex.matches(code.trim().uppercase())
    fun flightNumber(code: String) = flightRegex.matches(code.trim().uppercase())
}
