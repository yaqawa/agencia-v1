package com.nn.aplicaciondevuelo.data
import androidx.annotation.StringRes
import com.nn.aplicaciondevuelo.R

enum class FlightStatus(@StringRes val titleRes: Int) {
    SCHEDULED(R.string.status_scheduled),
    BOARDING(R.string.status_boarding),
    DELAYED(R.string.status_delayed),
    ARRIVED(R.string.status_arrived)



}
