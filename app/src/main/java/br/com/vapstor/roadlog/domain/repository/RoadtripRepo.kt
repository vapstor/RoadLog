package br.com.vapstor.roadlog.domain.repository

import br.com.vapstor.roadlog.domain.model.Roadtrip
import kotlinx.coroutines.flow.Flow

interface RoadtripRepo {
    fun observeRoadtrips(): Flow<List<Roadtrip>>

    suspend fun refreshRoadtrips(): Result<Unit>

    suspend fun getEventStatus(eventId: String): String?

    suspend fun updateEventStatus(eventId: String, newStatus: String)
}
