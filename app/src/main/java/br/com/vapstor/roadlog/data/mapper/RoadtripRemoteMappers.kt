package br.com.vapstor.roadlog.data.mapper

import br.com.vapstor.roadlog.data.local.model.CityEntity
import br.com.vapstor.roadlog.data.local.model.EventEntity
import br.com.vapstor.roadlog.data.local.model.RoadtripEntity
import br.com.vapstor.roadlog.data.remote.model.CityDTO
import br.com.vapstor.roadlog.data.remote.model.EventDto
import br.com.vapstor.roadlog.data.remote.model.RoadtripDTO

/**
 *  Mapeia um DTO de viagem para a entidade local correspondente.
 */
fun RoadtripDTO.toEntity(syncedAt: Long = System.currentTimeMillis()): RoadtripEntity =
    RoadtripEntity(
        id = id,
        title = title,
        syncedAt = syncedAt,
    )

fun CityDTO.toEntity(roadtripId: String): CityEntity =
    CityEntity(
        id = id,
        roadtripId = roadtripId,
        name = name,
        order = order,
        latitude = latitude,
        longitude = longitude,
    )

fun EventDto.toEntity(cityId: String): EventEntity =
    EventEntity(
        id = id,
        cityId = cityId,
        title = title,
        status = status,
        updatedAt = updatedAt,
    )
