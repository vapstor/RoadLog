package br.com.vapstor.roadlog.data.local.model

import androidx.room3.Embedded
import androidx.room3.Relation

/** Agrega uma roadtrip às suas cidades e eventos para consultas reativas do Room. */
data class RoadtripWithCitiesAndEvents(
    @Embedded val roadtrip: RoadtripEntity,
    @Relation(
        entity = CityEntity::class,
        parentColumns = ["id"],
        entityColumns = ["roadtripId"],
    )
    val cities: List<CityWithEvents>,
)

data class CityWithEvents(
    @Embedded val city: CityEntity,
    @Relation(
        entityColumns = ["cityId"],
        parentColumns = ["id"],
    )
    val events: List<EventEntity>,
)
