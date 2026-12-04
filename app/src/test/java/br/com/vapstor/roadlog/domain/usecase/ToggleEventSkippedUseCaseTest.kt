package br.com.vapstor.roadlog.domain.usecase

import br.com.vapstor.roadlog.domain.model.Roadtrip
import br.com.vapstor.roadlog.domain.repository.RoadtripRepo
import br.com.vapstor.roadlog.util.Constants.STATUS_COMPLETED
import br.com.vapstor.roadlog.util.Constants.STATUS_PENDING
import br.com.vapstor.roadlog.util.Constants.STATUS_SKIPPED
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test

class ToggleEventSkippedUseCaseTest {
    private class FakeRepo : RoadtripRepo {
        override val isServerConnected: StateFlow<Boolean> = MutableStateFlow(true)
        var status = STATUS_PENDING
        var updatedStatus: String? = null

        override fun observeRoadtrips(): Flow<List<Roadtrip>> = emptyFlow()

        override suspend fun refreshRoadtrips(): Result<Unit> = Result.success(Unit)

        override suspend fun getEventStatus(eventId: String): String = status

        override suspend fun updateEventStatus(
            eventId: String,
            newStatus: String,
        ) {
            updatedStatus = newStatus
            status = newStatus
        }
    }

    @Test
    fun pendingBecomesSkipped() =
        runBlocking {
            val repo = FakeRepo()

            ToggleEventSkippedUseCase(repo)("event-1")

            assertEquals(STATUS_SKIPPED, repo.updatedStatus)
        }

    @Test
    fun skippedBecomesPending() =
        runBlocking {
            val repo = FakeRepo().apply { status = STATUS_SKIPPED }

            ToggleEventSkippedUseCase(repo)("event-1")

            assertEquals(STATUS_PENDING, repo.updatedStatus)
        }

    @Test
    fun completedBecomesSkipped() =
        runBlocking {
            val repo = FakeRepo().apply { status = STATUS_COMPLETED }

            ToggleEventSkippedUseCase(repo)("event-1")

            assertEquals(STATUS_SKIPPED, repo.updatedStatus)
        }
}
