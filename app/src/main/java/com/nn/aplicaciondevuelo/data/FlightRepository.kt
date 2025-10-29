package com.nn.aplicaciondevuelo.data

import kotlinx.coroutines.flow.Flow

class FlightRepository(private val dao: FlightDao) {
    fun observeFlights(): Flow<List<FlightEntity>> = dao.observeAll()
    suspend fun get(id: Long) = dao.getById(id)
    suspend fun save(entity: FlightEntity) = dao.upsert(entity)
    suspend fun delete(entity: FlightEntity) = dao.delete(entity)
}
