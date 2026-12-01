package br.com.vapstor.roadlog.data.local

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.OnConflictStrategy
import androidx.room3.Query
import androidx.room3.Transaction
import br.com.vapstor.roadlog.data.local.model.CityEntity
import br.com.vapstor.roadlog.data.local.model.EventEntity
import br.com.vapstor.roadlog.data.local.model.RoadtripEntity
import br.com.vapstor.roadlog.data.local.model.RoadtripWithCitiesAndEvents
import kotlinx.coroutines.flow.Flow

@Dao
interface RoadtripDao {
    @Transaction
    @Query("SELECT * FROM roadtrips")
    fun observeRoadtrips(): Flow<List<RoadtripWithCitiesAndEvents>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertRoadtrips(roadtrips: List<RoadtripEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCities(cities: List<CityEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertEvents(events: List<EventEntity>)

    @Transaction
    suspend fun replaceAllRoadtrips(
        roadtrips: List<RoadtripEntity>,
        cities: List<CityEntity>,
        events: List<EventEntity>,
    ) {
        // DELETE FROM roadtrips
        upsertRoadtrips(roadtrips)
        upsertCities(cities)
        upsertEvents(events)
    }
}
