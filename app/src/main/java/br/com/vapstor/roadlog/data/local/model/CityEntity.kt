package br.com.vapstor.roadlog.data.local.model

import androidx.room3.Entity
import androidx.room3.ForeignKey
import androidx.room3.Index
import androidx.room3.PrimaryKey

/** Entidade Room ligada a uma roadtrip e usada para ordenar suas cidades. */
@Entity(
    tableName = "cities",
    foreignKeys = [
        ForeignKey(
            entity = RoadtripEntity::class,
            parentColumns = ["id"],
            childColumns = ["roadtripId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("roadtripId")],
)
data class CityEntity(
    @PrimaryKey val id: String,
    val roadtripId: String,
    val name: String,
    val order: Int,
    val latitude: Double,
    val longitude: Double,
)
