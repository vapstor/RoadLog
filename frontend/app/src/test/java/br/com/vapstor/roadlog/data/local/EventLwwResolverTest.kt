package br.com.vapstor.roadlog.data.local

import br.com.vapstor.roadlog.data.local.model.EventEntity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Test

class EventLwwResolverTest {
    @Test
    fun pendingLocalEventIsPreservedAgainstDifferentServerEvent() {
        val localEvent = event(status = "COMPLETED", updatedAt = "2026-12-03T10:00:00Z", isPendingSync = true)
        val serverEvent = event(status = "PENDING", updatedAt = "2026-12-03T12:00:00Z")

        val resolved = EventLwwResolver.resolve(localEvent, serverEvent)

        assertSame(localEvent, resolved)
    }

    @Test
    fun newerLocalEventPrevailsOverServerEvent() {
        val localEvent = event(status = "SKIPPED", updatedAt = "2026-12-03T11:00:00Z")
        val serverEvent = event(status = "PENDING", updatedAt = "2026-12-03T10:00:00Z")

        val resolved = EventLwwResolver.resolve(localEvent, serverEvent)

        assertSame(localEvent, resolved)
    }

    @Test
    fun newerServerEventUpdatesLocalEvent() {
        val localEvent = event(status = "PENDING", updatedAt = "2026-12-03T10:00:00Z")
        val serverEvent = event(status = "COMPLETED", updatedAt = "2026-12-03T12:00:00Z")

        val resolved = EventLwwResolver.resolve(localEvent, serverEvent)

        assertSame(serverEvent, resolved)
    }

    @Test
    fun equalUpdatedAtHasDeterministicLocalPreference() {
        val localEvent = event(status = "IN_PROGRESS", updatedAt = "2026-12-03T10:00:00Z")
        val serverEvent = event(status = "COMPLETED", updatedAt = "2026-12-03T10:00:00Z")

        val firstResolution = EventLwwResolver.resolve(localEvent, serverEvent)
        val secondResolution = EventLwwResolver.resolve(localEvent, serverEvent)

        assertSame(localEvent, firstResolution)
        assertSame(localEvent, secondResolution)
    }

    @Test
    fun rapidConsecutiveUpdatesConvergeToLatestTimestamp() {
        val firstUpdate = event(status = "IN_PROGRESS", updatedAt = "2026-12-03T10:00:00Z", isPendingSync = true)
        val secondUpdate = event(status = "COMPLETED", updatedAt = "2026-12-03T10:00:01Z", isPendingSync = true)
        val serverSnapshot = event(status = "PENDING", updatedAt = "2026-12-03T10:00:00.500Z")

        val afterFirstClick = EventLwwResolver.resolve(firstUpdate, serverSnapshot)
        val afterSecondClick = EventLwwResolver.resolve(secondUpdate, afterFirstClick)

        assertEquals(secondUpdate.updatedAt, afterSecondClick.updatedAt)
        assertEquals("COMPLETED", afterSecondClick.status)
    }

    @Test
    fun clearPendingSyncIsRejectedWhenNewerLocalEditExists() {
        val olderSyncedEdit =
            event(status = "PENDING", updatedAt = "2026-12-03T10:00:00Z", isPendingSync = true)
        val newerLocalEdit =
            olderSyncedEdit.copy(status = "COMPLETED", updatedAt = "2026-12-03T10:00:01Z")

        assertEquals(false, EventLwwResolver.shouldClearPendingSync(newerLocalEdit, olderSyncedEdit.updatedAt))
        assertEquals(true, EventLwwResolver.shouldClearPendingSync(olderSyncedEdit, olderSyncedEdit.updatedAt))
    }

    private fun event(
        status: String,
        updatedAt: String,
        isPendingSync: Boolean = false,
    ) = EventEntity(
        id = "event-1",
        cityId = "city-1",
        title = "Evento",
        status = status,
        updatedAt = updatedAt,
        isPendingSync = isPendingSync,
    )
}
