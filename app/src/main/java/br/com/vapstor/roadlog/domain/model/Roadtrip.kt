package br.com.vapstor.roadlog.domain.model

/**
 * Modelos de domínio representando uma viagem (roadtrip), suas cidades e eventos.
 */
data class Roadtrip(
    val id: String,
    val title: String,
    val cities: List<City>,
)

data class City(
    val id: String,
    val name: String,
    val order: Int,
    val latitude: Double,
    val longitude: Double,
    val events: List<Event>,
)

data class Event(
    val id: String,
    val cityId: String? = null,
    val title: String,
    val status: String,
    val updatedAt: String,
    val isPendingSync: Boolean = false,
)
