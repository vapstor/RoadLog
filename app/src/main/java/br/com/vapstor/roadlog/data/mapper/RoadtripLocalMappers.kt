package br.com.vapstor.roadlog.data.mapper

import br.com.vapstor.roadlog.data.local.model.CityWithEvents
import br.com.vapstor.roadlog.data.local.model.EventEntity
import br.com.vapstor.roadlog.data.local.model.RoadtripWithCitiesAndEvents
import br.com.vapstor.roadlog.domain.model.City
import br.com.vapstor.roadlog.domain.model.Event
import br.com.vapstor.roadlog.domain.model.Roadtrip

/**
 *  Mapeia uma entidade local de viagem para o modelo de domínio correspondente.
 */
fun RoadtripWithCitiesAndEvents.toDomain(): Roadtrip =
    Roadtrip(
        id = roadtrip.id,
        title = roadtrip.title,
        cities =
            cities
                .sortedBy { it.city.order }
                .map { it.toDomain() },
    )

fun CityWithEvents.toDomain(): City =
    City(
        id = city.id,
        name = city.name,
        order = city.order,
        latitude = city.latitude,
        longitude = city.longitude,
        events = events.map { it.toDomain() },
    )

fun EventEntity.toDomain(): Event =
    Event(
        id = id,
        cityId = cityId,
        title = title,
        status = status,
        updatedAt = updatedAt,
        isPendingSync = isPendingSync,
    )
