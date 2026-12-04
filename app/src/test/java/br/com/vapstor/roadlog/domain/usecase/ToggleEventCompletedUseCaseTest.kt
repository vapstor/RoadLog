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

class ToggleEventCompletedUseCaseTest {
    class FakeRoadtripRepo : RoadtripRepo {
        override val isServerConnected: StateFlow<Boolean> = MutableStateFlow(true)
        var currentStatusValue: String = STATUS_PENDING
        var updatedEventId: String? = null
        var updatedStatus: String? = null

        override fun observeRoadtrips(): Flow<List<Roadtrip>> = emptyFlow()

        override suspend fun refreshRoadtrips(): Result<Unit> = Result.success(Unit)

        override suspend fun getEventStatus(eventId: String): String = currentStatusValue

        override suspend fun updateEventStatus(
            eventId: String,
            newStatus: String,
        ) {
            updatedEventId = eventId
            updatedStatus = newStatus
            currentStatusValue = newStatus
        }
    }

    @Test
    fun invokeTogglesCompletedToPending() =
        runBlocking {
            val repo = FakeRoadtripRepo().apply { currentStatusValue = STATUS_COMPLETED }
            val useCase = ToggleEventCompletedUseCase(repo)

            useCase("event-1")

            assertEquals("event-1", repo.updatedEventId)
            assertEquals(STATUS_PENDING, repo.updatedStatus)
        }

    @Test
    fun invokeTogglesSkippedToCompleted() =
        runBlocking {
            val repo = FakeRoadtripRepo().apply { currentStatusValue = STATUS_SKIPPED }
            val useCase = ToggleEventCompletedUseCase(repo)

            useCase("event-1")

            assertEquals(STATUS_COMPLETED, repo.updatedStatus)
        }

    @Test
    fun invokeTogglesPendingToCompleted() =
        runBlocking {
            val repo = FakeRoadtripRepo().apply { currentStatusValue = STATUS_PENDING }
            val useCase = ToggleEventCompletedUseCase(repo)

            useCase("event-1")

            assertEquals("event-1", repo.updatedEventId)
            assertEquals(STATUS_COMPLETED, repo.updatedStatus)
        }

    @Test
    fun invokeTogglesSkippedToPending() =
        runBlocking {
            val repo = FakeRoadtripRepo().apply { currentStatusValue = STATUS_SKIPPED }
            val useCase = ToggleEventSkippedUseCase(repo)

            useCase("event-1")

            assertEquals("event-1", repo.updatedEventId)
            assertEquals(STATUS_PENDING, repo.updatedStatus)
        }

    @Test
    fun invokeTogglesPendingToSkipped() =
        runBlocking {
            val repo = FakeRoadtripRepo().apply { currentStatusValue = STATUS_PENDING }
            val useCase = ToggleEventSkippedUseCase(repo)

            useCase("event-1")

            assertEquals("event-1", repo.updatedEventId)
            assertEquals(STATUS_SKIPPED, repo.updatedStatus)
        }
}
