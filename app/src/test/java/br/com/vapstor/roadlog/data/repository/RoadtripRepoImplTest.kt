package br.com.vapstor.roadlog.data.repository

import br.com.vapstor.roadlog.data.local.RoadtripDao
import br.com.vapstor.roadlog.data.local.model.EventEntity
import br.com.vapstor.roadlog.data.remote.api.RoadtripApiService
import br.com.vapstor.roadlog.data.sync.RoadtripSyncScheduler
import br.com.vapstor.roadlog.util.EventTimestampProvider
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.coVerifyOrder
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertTrue
import org.junit.Test

class RoadtripRepoImplTest {
    private val api = mockk<RoadtripApiService>()
    private val dao = mockk<RoadtripDao>()
    private val scheduler = mockk<RoadtripSyncScheduler>(relaxed = true)
    private val timestampProvider = mockk<EventTimestampProvider>()
    private val repo = RoadtripRepoImpl(api, dao, scheduler, timestampProvider)

    @Test
    fun pendingEventsArePatchedSequentiallyBeforeGet() =
        runBlocking {
            val event1 = pendingEvent("event-1", "2026-12-03T10:00:01Z")
            val event2 = pendingEvent("event-2", "2026-12-03T10:00:02Z")
            coEvery { dao.getPendingSyncEvents() } returns listOf(event1, event2)
            coEvery { dao.getRoadtripIdForEvent("event-1") } returns "roadtrip-1"
            coEvery { dao.getRoadtripIdForEvent("event-2") } returns "roadtrip-1"
            coEvery { api.updateEventStatus(any(), any(), any()) } returns Unit
            coEvery { dao.clearPendingSync(any(), any()) } returns Unit
            coEvery { api.getRoadtrips() } returns emptyList()
            coEvery { dao.replaceAllRoadtrips(any(), any(), any()) } returns Unit

            val result = repo.refreshRoadtrips()

            assertTrue(result.isSuccess)
            coVerifyOrder {
                api.updateEventStatus(
                    "roadtrip-1",
                    "event-1",
                    RoadtripApiService.UpdateEventStatusRequest("COMPLETED", "2026-12-03T10:00:01Z"),
                )
                api.updateEventStatus(
                    "roadtrip-1",
                    "event-2",
                    RoadtripApiService.UpdateEventStatusRequest("SKIPPED", "2026-12-03T10:00:02Z"),
                )
                api.getRoadtrips()
                dao.replaceAllRoadtrips(any(), any(), any())
            }
        }

    @Test
    fun patchFailureKeepsPendingStateAndSkipsGetAndMerge() =
        runBlocking {
            val event = pendingEvent("event-1", "2026-12-03T10:00:01Z")
            coEvery { dao.getPendingSyncEvents() } returns listOf(event)
            coEvery { dao.getRoadtripIdForEvent("event-1") } returns "roadtrip-1"
            coEvery {
                api.updateEventStatus(any(), any(), any())
            } throws java.io.IOException("Transient server failure")

            val result = repo.refreshRoadtrips()

            assertTrue(result.isFailure)
            coVerify(exactly = 0) { dao.clearPendingSync(any(), any()) }
            coVerify(exactly = 0) { api.getRoadtrips() }
            coVerify(exactly = 0) { dao.replaceAllRoadtrips(any(), any(), any()) }
        }

    @Test
    fun successfulPatchClearAndGetConsolidateSyncState() =
        runBlocking {
            val event = pendingEvent("event-1", "2026-12-03T10:00:01Z")
            coEvery { dao.getPendingSyncEvents() } returns listOf(event)
            coEvery { dao.getRoadtripIdForEvent("event-1") } returns "roadtrip-1"
            coEvery { api.updateEventStatus(any(), any(), any()) } returns Unit
            coEvery { dao.clearPendingSync("event-1", event.updatedAt) } returns Unit
            coEvery { api.getRoadtrips() } returns emptyList()
            coEvery { dao.replaceAllRoadtrips(any(), any(), any()) } returns Unit

            val result = repo.refreshRoadtrips()

            assertTrue(result.isSuccess)
            coVerify {
                dao.clearPendingSync("event-1", "2026-12-03T10:00:01Z")
                api.getRoadtrips()
                dao.replaceAllRoadtrips(any(), any(), any())
            }
        }

    @Test
    fun consecutiveWritesKeepLatestTimestampAndPendingFlag() =
        runBlocking {
            coEvery { dao.getEventById("event-1") } returns pendingEvent("event-1", "2026-12-03T10:00:00Z")
            every { timestampProvider.nowIsoUtc() } returnsMany
                listOf(
                    "2026-12-03T10:00:01Z",
                    "2026-12-03T10:00:02Z",
                    "2026-12-03T10:00:03Z",
                )
            coEvery { dao.updateEventStatus(any(), any(), any(), true) } returns Unit

            repo.updateEventStatus("event-1", "COMPLETED")
            repo.updateEventStatus("event-1", "SKIPPED")
            repo.updateEventStatus("event-1", "PENDING")

            coVerify(exactly = 3) { dao.updateEventStatus("event-1", any(), any(), true) }
            coVerify(exactly = 1) {
                dao.updateEventStatus("event-1", "PENDING", "2026-12-03T10:00:03Z", true)
            }
            verify(exactly = 3) { scheduler.scheduleSync() }
        }

    private fun pendingEvent(
        id: String,
        updatedAt: String,
    ) = EventEntity(
        id = id,
        cityId = "city-1",
        title = "Evento",
        status = if (id == "event-2") "SKIPPED" else "COMPLETED",
        updatedAt = updatedAt,
        isPendingSync = true,
    )
}
