package br.com.vapstor.roadlog.domain.model

import br.com.vapstor.roadlog.util.Constants.STATUS_COMPLETED
import br.com.vapstor.roadlog.util.Constants.STATUS_PENDING
import br.com.vapstor.roadlog.util.Constants.STATUS_SKIPPED
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ProgressRulesTest {
    @Test
    fun emptyEventListHasZeroProgress() {
        val summary = ProgressRules.summarize(emptyList())

        assertEquals(0, summary.totalCount)
        assertEquals(0f, summary.completedPercentage)
        assertEquals("0%", summary.completedPercentageText)
    }

    @Test
    fun allPendingEventsRemainAtZeroProgress() {
        val summary = ProgressRules.summarize(events(STATUS_PENDING, STATUS_PENDING))

        assertEquals(2, summary.pendingCount)
        assertEquals(0, summary.completedCount)
        assertEquals(0f, summary.completedPercentage)
    }

    @Test
    fun allCompletedEventsReachOneHundredPercent() {
        val summary = ProgressRules.summarize(events(STATUS_COMPLETED, STATUS_COMPLETED))

        assertEquals(2, summary.completedCount)
        assertEquals(1f, summary.completedPercentage)
        assertEquals("100%", summary.completedPercentageText)
    }

    @Test
    fun skippedEventsAreExcludedFromCompletedPercentage() {
        val summary =
            ProgressRules.summarize(
                events(STATUS_COMPLETED, STATUS_PENDING, STATUS_SKIPPED),
            )

        assertEquals(1, summary.completedCount)
        assertEquals(1, summary.skippedCount)
        assertEquals(1, summary.pendingCount)
        assertEquals(0.333f, summary.completedPercentage, 0.001f)
        assertEquals("33%", summary.completedPercentageText)
    }

    @Test
    fun allSkippedEventsRemainAtZeroCompletedProgress() {
        val summary = ProgressRules.summarize(events(STATUS_SKIPPED, STATUS_SKIPPED))

        assertEquals(0, summary.completedCount)
        assertEquals(2, summary.skippedCount)
        assertEquals(0f, summary.completedPercentage)
    }

    @Test
    fun progressIsGroupedByCity() {
        val cities =
            listOf(
                city("city-1", STATUS_COMPLETED),
                city("city-2", STATUS_PENDING, STATUS_SKIPPED),
            )

        val grouped = ProgressRules.summarizeByCity(cities)

        assertEquals(1, grouped["city-1"]?.completedCount)
        assertEquals(1, grouped["city-2"]?.pendingCount)
        assertEquals(1, grouped["city-2"]?.skippedCount)
    }

    @Test
    fun pendingFooterRequiresOfflineAndPendingEvent() {
        assertTrue(ProgressRules.shouldShowPendingSyncFooter(isOnline = false, hasPendingSync = true))
        assertFalse(ProgressRules.shouldShowPendingSyncFooter(isOnline = true, hasPendingSync = true))
        assertFalse(ProgressRules.shouldShowPendingSyncFooter(isOnline = false, hasPendingSync = false))
    }

    private fun events(vararg statuses: String) =
        statuses.mapIndexed { index, status ->
            Event(
                id = "event-$index",
                title = "Evento $index",
                status = status,
                updatedAt = "2026-12-03T10:00:0${index}Z",
            )
        }

    private fun city(id: String, vararg statuses: String): City =
        City(
            id = id,
            name = "Cidade",
            order = 1,
            latitude = 0.0,
            longitude = 0.0,
            events =
                statuses.mapIndexed { index, status ->
                    Event(
                        id = "$id-event-$index",
                        title = "Evento",
                        status = status,
                        updatedAt = "2026-12-03T10:00:00Z",
                    )
                },
        )
}
