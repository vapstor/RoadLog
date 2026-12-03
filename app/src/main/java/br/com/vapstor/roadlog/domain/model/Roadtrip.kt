package br.com.vapstor.roadlog.domain.model

/**
 *  Model para espelhar o que é recebido da API e para ser usado na UI.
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
