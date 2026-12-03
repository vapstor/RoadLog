package br.com.vapstor.roadlog.data.local

import androidx.room3.Database
import androidx.room3.RoomDatabase
import br.com.vapstor.roadlog.data.local.model.CityEntity
import br.com.vapstor.roadlog.data.local.model.EventEntity
import br.com.vapstor.roadlog.data.local.model.RoadtripEntity

/**
 *  Banco de dados local (Room) para armazenar roadtrips, cidades e eventos.
 */
@Database(
    entities = [
        RoadtripEntity::class,
        CityEntity::class,
        EventEntity::class,
    ],
    version = 1,
    exportSchema = false,
)
abstract class RoadtripDatabase : RoomDatabase() {
    abstract fun roadtripDao(): RoadtripDao
}
