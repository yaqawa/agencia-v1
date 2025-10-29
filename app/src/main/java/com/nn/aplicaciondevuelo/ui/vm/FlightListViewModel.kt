package com.nn.aplicaciondevuelo.ui.vm

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nn.aplicaciondevuelo.data.FlightEntity
import com.nn.aplicaciondevuelo.data.FlightRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class FlightListViewModel(private val repo: FlightRepository) : ViewModel() {
    data class UiState(val flights: List<FlightEntity> = emptyList())
    val state: StateFlow<UiState> = repo.observeFlights()
        .map { UiState(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), UiState())

    fun delete(entity: FlightEntity) = viewModelScope.launch { repo.delete(entity) }
}
