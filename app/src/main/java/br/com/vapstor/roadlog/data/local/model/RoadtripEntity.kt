package br.com.vapstor.roadlog.data.local.model

import androidx.room3.Entity
import androidx.room3.PrimaryKey

@Entity(tableName = "roadtrips")
data class RoadtripEntity(
    @PrimaryKey val id: String,
    val title: String,
    val syncedAt: Long = System.currentTimeMillis(),
)
