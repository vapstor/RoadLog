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

/** Acesso reativo e transacional ao cache Room das roadtrips. */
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

    @Query("SELECT * FROM events WHERE isPendingSync = 1")
    suspend fun getPendingSyncEvents(): List<EventEntity>

    @Query("SELECT * FROM events")
    suspend fun getAllEvents(): List<EventEntity>

    @Query("SELECT * FROM events WHERE id = :eventId LIMIT 1")
    suspend fun getEventById(eventId: String): EventEntity?

    @Query(
        """
        UPDATE events
        SET status = :status,
            updatedAt = :updatedAt,
            isPendingSync = :isPendingSync
        WHERE id = :eventId
        """,
    )
    suspend fun updateEventStatus(
        eventId: String,
        status: String,
        updatedAt: String,
        isPendingSync: Boolean,
    )

    @Query("UPDATE events SET isPendingSync = 0 WHERE id = :eventId AND updatedAt = :syncedUpdatedAt")
    suspend fun clearPendingSync(eventId: String, syncedUpdatedAt: String)

    @Transaction
    suspend fun replaceAllRoadtrips(
        roadtrips: List<RoadtripEntity>,
        cities: List<CityEntity>,
        events: List<EventEntity>,
    ) {
        // Preserva alterações locais resolvendo conflitos por updatedAt antes de publicar o estado.
        val pendingEvents = getPendingSyncEvents()
        val localEventMap = getAllEvents().associateBy { it.id }

        val mergedEvents =
            events.map { serverEvent ->
                val localEvent = localEventMap[serverEvent.id]
                EventLwwResolver.resolve(localEvent, serverEvent)
            }

        val allEventsToSave = (mergedEvents + pendingEvents).distinctBy { it.id }

        upsertRoadtrips(roadtrips)
        upsertCities(cities)
        upsertEvents(allEventsToSave)
    }

    @Query(
        """
    SELECT c.roadtripId
    FROM events e
    INNER JOIN cities c ON e.cityId = c.id
    WHERE e.id = :eventId
    LIMIT 1
    """,
    )
    suspend fun getRoadtripIdForEvent(eventId: String): String?
}
