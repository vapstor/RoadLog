package br.com.vapstor.roadlog.data.mapper

import br.com.vapstor.roadlog.data.remote.model.CityDTO
import br.com.vapstor.roadlog.data.remote.model.EventDto
import br.com.vapstor.roadlog.data.remote.model.RoadtripDTO
import br.com.vapstor.roadlog.domain.model.City
import br.com.vapstor.roadlog.domain.model.Event
import br.com.vapstor.roadlog.domain.model.Roadtrip

/** Extensões legadas que convertem diretamente DTOs remotos em modelos de domínio. */
fun RoadtripDTO.toDomain(): Roadtrip =
    Roadtrip(
        id = id,
        title = title,
        cities = cities.map { it.toDomain() },
    )

fun CityDTO.toDomain(): City =
    City(
        id = id,
        name = name,
        order = order,
        latitude = latitude,
        longitude = longitude,
        events = events.map { it.toDomain() },
    )

fun EventDto.toDomain(): Event =
    Event(
        id = id,
        cityId = cityId,
        title = title,
        status = status,
        updatedAt = updatedAt,
    )
