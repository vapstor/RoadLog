package br.com.vapstor.roadlog.data.remote.model

import kotlinx.serialization.Serializable

/** Estruturas serializáveis recebidas pela API de roadtrips. */
@Serializable
data class RoadtripDTO(
    val id: String,
    val title: String,
    val cities: List<CityDTO>,
)

@Serializable
data class CityDTO(
    val id: String,
    val name: String,
    val order: Int,
    val latitude: Double,
    val longitude: Double,
    val events: List<EventDto>,
)

@Serializable
data class EventDto(
    val id: String,
    val cityId: String? = null,
    val title: String,
    val status: String,
    val updatedAt: String,
    val isPendingSync: Boolean = false,
)
