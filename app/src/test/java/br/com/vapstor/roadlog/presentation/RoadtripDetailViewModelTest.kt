package br.com.vapstor.roadlog.presentation

import androidx.lifecycle.SavedStateHandle
import br.com.vapstor.roadlog.data.sync.NetworkMonitor
import br.com.vapstor.roadlog.domain.model.City
import br.com.vapstor.roadlog.domain.model.Event
import br.com.vapstor.roadlog.domain.model.Roadtrip
import br.com.vapstor.roadlog.domain.repository.RoadtripRepo
import br.com.vapstor.roadlog.domain.usecase.GetRoadtripsUseCase
import br.com.vapstor.roadlog.domain.usecase.RefreshRoadtripsUseCase
import br.com.vapstor.roadlog.domain.usecase.ToggleEventCompletedUseCase
import br.com.vapstor.roadlog.domain.usecase.ToggleEventSkippedUseCase
import br.com.vapstor.roadlog.presentation.components.ConnectionStatus
import br.com.vapstor.roadlog.presentation.roadtripdetail.ROADTRIP_DETAIL_SCREEN_ARG_ROADTRIP_ID
import br.com.vapstor.roadlog.presentation.roadtripdetail.RoadtripDetailViewModel
import br.com.vapstor.roadlog.util.Constants.STATUS_COMPLETED
import br.com.vapstor.roadlog.util.Constants.STATUS_PENDING
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class RoadtripDetailViewModelTest {
    private val dispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun initialRefreshUpdatesDataWithoutShowingPullIndicator() =
        runTest {
            val refreshResult = CompletableDeferred<Result<Unit>>()
            val getUseCase = mockk<GetRoadtripsUseCase>()
            val refreshUseCase = mockk<RefreshRoadtripsUseCase>()
            val roadtripRepo = mockk<RoadtripRepo>()
            val networkMonitor = mockk<NetworkMonitor>()
            every { getUseCase.invoke() } returns MutableStateFlow(emptyList())
            coEvery { refreshUseCase.invoke() } coAnswers { refreshResult.await() }
            every { networkMonitor.isOnline } returns MutableStateFlow(true)
            every { roadtripRepo.isServerConnected } returns MutableStateFlow(true)
            val savedState =
                SavedStateHandle(
                    mapOf(ROADTRIP_DETAIL_SCREEN_ARG_ROADTRIP_ID to "roadtrip-1"),
                )

            val viewModel =
                RoadtripDetailViewModel(
                    savedState,
                    getUseCase,
                    refreshUseCase,
                    mockk(relaxed = true),
                    mockk(relaxed = true),
                    roadtripRepo,
                    networkMonitor,
                )
            dispatcher.scheduler.runCurrent()

            assertEquals(false, viewModel.uiState.value.isRefreshing)
            refreshResult.complete(Result.success(Unit))
            dispatcher.scheduler.advanceUntilIdle()
            assertEquals(false, viewModel.uiState.value.isRefreshing)
        }

    @Test
    fun reactiveFlowUpdatesStatusCountAndPendingSync() =
        runTest {
            val roadtrips = MutableStateFlow(listOf(roadtrip(STATUS_PENDING, false)))
            val online = MutableStateFlow(true)
            val getUseCase = mockk<GetRoadtripsUseCase>()
            val refreshUseCase = mockk<RefreshRoadtripsUseCase>()
            val completedUseCase = mockk<ToggleEventCompletedUseCase>()
            val skippedUseCase = mockk<ToggleEventSkippedUseCase>()
            val roadtripRepo = mockk<RoadtripRepo>()
            val networkMonitor = mockk<NetworkMonitor>()
            every { getUseCase.invoke() } returns roadtrips
            coEvery { refreshUseCase.invoke() } returns Result.success(Unit)
            coEvery { completedUseCase.invoke(any()) } answers {
                roadtrips.value = listOf(roadtrip(STATUS_COMPLETED, true))
            }
            coEvery { skippedUseCase.invoke(any()) } returns Unit
            every { networkMonitor.isOnline } returns online
            every { roadtripRepo.isServerConnected } returns MutableStateFlow(true)
            val savedState =
                SavedStateHandle(
                    mapOf(ROADTRIP_DETAIL_SCREEN_ARG_ROADTRIP_ID to "roadtrip-1"),
                )

            val viewModel =
                RoadtripDetailViewModel(
                    savedState,
                    getUseCase,
                    refreshUseCase,
                    completedUseCase,
                    skippedUseCase,
                    roadtripRepo,
                    networkMonitor,
                )

            viewModel.onToggleEventCompleted("event-1")
            dispatcher.scheduler.advanceUntilIdle()

            val updated = viewModel.uiState.value
            val event =
                updated.roadtrip
                    ?.cities
                    ?.single()
                    ?.events
                    ?.single()
            assertEquals(STATUS_COMPLETED, event?.status)
            assertEquals(true, event?.isPendingSync)
            assertEquals(true, updated.hasPendingSync)
            coVerify { completedUseCase.invoke("event-1") }
        }

    @Test
    fun reconnectAutomaticallyChecksServerWithoutShowingRefreshIndicator() =
        runTest {
            val online = MutableStateFlow(true)
            val serverConnected = MutableStateFlow(true)
            val getUseCase = mockk<GetRoadtripsUseCase>()
            val refreshUseCase = mockk<RefreshRoadtripsUseCase>()
            val roadtripRepo = mockk<RoadtripRepo>()
            val networkMonitor = mockk<NetworkMonitor>()
            every { getUseCase.invoke() } returns MutableStateFlow(listOf(roadtrip(STATUS_PENDING, false)))
            coEvery { refreshUseCase.invoke() } returns Result.success(Unit)
            every { networkMonitor.isOnline } returns online
            every { roadtripRepo.isServerConnected } returns serverConnected
            val savedState =
                SavedStateHandle(
                    mapOf(ROADTRIP_DETAIL_SCREEN_ARG_ROADTRIP_ID to "roadtrip-1"),
                )
            val viewModel =
                RoadtripDetailViewModel(
                    savedState,
                    getUseCase,
                    refreshUseCase,
                    mockk(relaxed = true),
                    mockk(relaxed = true),
                    roadtripRepo,
                    networkMonitor,
                )
            dispatcher.scheduler.runCurrent()

            online.value = false
            dispatcher.scheduler.runCurrent()
            assertEquals(ConnectionStatus.OFFLINE, viewModel.uiState.value.connectionStatus)

            online.value = true
            dispatcher.scheduler.runCurrent()

            assertEquals(ConnectionStatus.CONNECTED, viewModel.uiState.value.connectionStatus)
            assertEquals(false, viewModel.uiState.value.isRefreshing)
            coVerify(exactly = 2) { refreshUseCase.invoke() }
        }

    @Test
    fun localRoomFailureDoesNotCorruptConnectivityStatus() =
        runTest {
            val roadtrips = MutableStateFlow<List<Roadtrip>>(emptyList())
            val online = MutableStateFlow(true)
            val getUseCase = mockk<GetRoadtripsUseCase>()
            val refreshUseCase = mockk<RefreshRoadtripsUseCase>()
            val roadtripRepo = mockk<RoadtripRepo>()
            val networkMonitor = mockk<NetworkMonitor>()
            every { getUseCase.invoke() } returns roadtrips
            coEvery { refreshUseCase.invoke() } returns
                Result.failure(IllegalStateException("Room write failed"))
            every { networkMonitor.isOnline } returns online
            every { roadtripRepo.isServerConnected } returns MutableStateFlow(true)
            val savedState =
                SavedStateHandle(
                    mapOf(ROADTRIP_DETAIL_SCREEN_ARG_ROADTRIP_ID to "roadtrip-1"),
                )

            val viewModel =
                RoadtripDetailViewModel(
                    savedState,
                    getUseCase,
                    refreshUseCase,
                    mockk(relaxed = true),
                    mockk(relaxed = true),
                    roadtripRepo,
                    networkMonitor,
                )
            dispatcher.scheduler.advanceUntilIdle()

            assertEquals(ConnectionStatus.CONNECTED, viewModel.uiState.value.connectionStatus)
            assertEquals(
                true,
                viewModel.uiState.value.errorMessage
                    ?.isNotBlank(),
            )
        }

    private fun roadtrip(status: String, isPending: Boolean) =
        Roadtrip(
            id = "roadtrip-1",
            title = "Viagem",
            cities =
                listOf(
                    City(
                        id = "city-1",
                        name = "Cidade",
                        order = 1,
                        latitude = 0.0,
                        longitude = 0.0,
                        events =
                            listOf(
                                Event(
                                    id = "event-1",
                                    title = "Evento",
                                    status = status,
                                    updatedAt = "2026-12-03T10:00:00Z",
                                    isPendingSync = isPending,
                                ),
                            ),
                    ),
                ),
        )
}
