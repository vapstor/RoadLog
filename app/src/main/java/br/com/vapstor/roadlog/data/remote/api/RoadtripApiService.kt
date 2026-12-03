package br.com.vapstor.roadlog.data.remote.api

import br.com.vapstor.roadlog.data.remote.model.RoadtripDTO
import kotlinx.serialization.Serializable
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.Path

interface RoadtripApiService {
    @GET("roadtrips")
    suspend fun getRoadtrips(): List<RoadtripDTO>

    //  Request para atualizar o status de um evento específico em uma roadtrip
    @Serializable
    data class UpdateEventStatusRequest(
        val status: String,
        val updatedAt: String,
    )

    //  Atualiza o status de um evento específico em uma roadtrip
    @PATCH("roadtrips/{roadtripId}/events/{eventId}")
    suspend fun updateEventStatus(
        @Path("roadtripId") roadtripId: String,
        @Path("eventId") eventId: String,
        @Body body: UpdateEventStatusRequest,
    )
}
