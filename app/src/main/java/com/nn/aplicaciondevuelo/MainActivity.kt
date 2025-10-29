package com.nn.aplicaciondevuelo

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.room.Room
import com.nn.aplicaciondevuelo.data.AppDatabase
import com.nn.aplicaciondevuelo.data.FlightRepository
import com.nn.aplicaciondevuelo.aplicaciondevuelo.theme.AplicacionDeVueloTheme
import com.nn.aplicaciondevuelo.ui.AppNav

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val db = Room.databaseBuilder(applicationContext, AppDatabase::class.java, "flightlog.db").build()
        val repo = FlightRepository(db.flightDao())

        setContent {
            AplicacionDeVueloTheme {
                Surface(color = MaterialTheme.colorScheme.background) {
                    AppNav(repo)
                }
            }
        }
    }
}