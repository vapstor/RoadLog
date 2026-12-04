package br.com.vapstor.roadlog.data.local.model

import androidx.room3.Entity
import androidx.room3.ForeignKey
import androidx.room3.Index
import androidx.room3.PrimaryKey

/** Entidade Room que guarda o status local e a pendência de sincronização do evento. */
@Entity(
    tableName = "events",
    foreignKeys = [
        ForeignKey(
            entity = CityEntity::class,
            parentColumns = ["id"],
            childColumns = ["cityId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("cityId")],
)
data class EventEntity(
    @PrimaryKey val id: String,
    val cityId: String,
    val title: String,
    val status: String,
    val updatedAt: String,
    val isPendingSync: Boolean = false,
)
