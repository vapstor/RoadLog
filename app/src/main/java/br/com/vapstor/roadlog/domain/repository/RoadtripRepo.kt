package br.com.vapstor.roadlog.domain.repository

import br.com.vapstor.roadlog.domain.model.Roadtrip
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow

/** Contrato reativo para observar, sincronizar e atualizar roadtrips offline-first. */
interface RoadtripRepo {
    val isServerConnected: StateFlow<Boolean>

    fun observeRoadtrips(): Flow<List<Roadtrip>>

    suspend fun refreshRoadtrips(): Result<Unit>

    suspend fun getEventStatus(eventId: String): String?

    suspend fun updateEventStatus(eventId: String, newStatus: String)
}
