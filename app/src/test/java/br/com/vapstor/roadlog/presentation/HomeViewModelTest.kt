package br.com.vapstor.roadlog.presentation

import app.cash.turbine.test
import br.com.vapstor.roadlog.data.sync.NetworkMonitor
import br.com.vapstor.roadlog.domain.model.City
import br.com.vapstor.roadlog.domain.model.Event
import br.com.vapstor.roadlog.domain.model.Roadtrip
import br.com.vapstor.roadlog.domain.repository.RoadtripRepo
import br.com.vapstor.roadlog.domain.usecase.GetRoadtripsUseCase
import br.com.vapstor.roadlog.domain.usecase.RefreshRoadtripsUseCase
import br.com.vapstor.roadlog.presentation.components.ConnectionStatus
import br.com.vapstor.roadlog.presentation.home.HomeViewModel
import br.com.vapstor.roadlog.util.Constants.STATUS_COMPLETED
import br.com.vapstor.roadlog.util.Constants.STATUS_PENDING
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModelTest {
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
    fun reactiveRoadtripFlowUpdatesEventsAndPendingFooterRules() =
        runTest {
            val roadtrips = MutableStateFlow(listOf(roadtrip(isPending = false)))
            val online = MutableStateFlow(false)
            val serverConnected = MutableStateFlow(true)
            val getUseCase = mockk<GetRoadtripsUseCase>()
            val refreshUseCase = mockk<RefreshRoadtripsUseCase>()
            val roadtripRepo = mockk<RoadtripRepo>()
            val networkMonitor = mockk<NetworkMonitor>()
            every { getUseCase.invoke() } returns roadtrips
            coEvery { refreshUseCase.invoke() } returns Result.success(Unit)
            every { networkMonitor.isOnline } returns online
            every { roadtripRepo.isServerConnected } returns serverConnected

            val viewModel =
                HomeViewModel(getUseCase, refreshUseCase, roadtripRepo, networkMonitor)

            viewModel.uiState.test {
                awaitItem()
                roadtrips.value = listOf(roadtrip(isPending = true))
                online.value = true
                dispatcher.scheduler.runCurrent()

                var onlineWithPending = awaitItem()
                repeat(10) {
                    if (onlineWithPending.hasPendingSync) return@repeat
                    onlineWithPending = awaitItem()
                }
                assertTrue(onlineWithPending.hasPendingSync)

                roadtrips.value = listOf(roadtrip(isPending = false))
                online.value = false
                dispatcher.scheduler.runCurrent()

                var offlineSynced = awaitItem()
                repeat(10) {
                    if (!offlineSynced.hasPendingSync &&
                        offlineSynced.connectionStatus == ConnectionStatus.OFFLINE
                    ) {
                        return@repeat
                    }
                    offlineSynced = awaitItem()
                }
                assertEquals(ConnectionStatus.OFFLINE, offlineSynced.connectionStatus)
                assertFalse(offlineSynced.hasPendingSync)
            }
        }

    @Test
    fun reconnectAutomaticallyChecksServerAndRestoresConnectedStatus() =
        runTest {
            val online = MutableStateFlow(false)
            val serverConnected = MutableStateFlow(true)
            val getUseCase = mockk<GetRoadtripsUseCase>()
            val refreshUseCase = mockk<RefreshRoadtripsUseCase>()
            val roadtripRepo = mockk<RoadtripRepo>()
            val networkMonitor = mockk<NetworkMonitor>()
            every { getUseCase.invoke() } returns MutableStateFlow(listOf(roadtrip(isPending = false)))
            coEvery { refreshUseCase.invoke() } returns Result.success(Unit)
            every { networkMonitor.isOnline } returns online
            every { roadtripRepo.isServerConnected } returns serverConnected

            val viewModel = HomeViewModel(getUseCase, refreshUseCase, roadtripRepo, networkMonitor)

            viewModel.uiState.test {
                awaitItem()
                dispatcher.scheduler.runCurrent()
                assertEquals(ConnectionStatus.OFFLINE, viewModel.uiState.value.connectionStatus)

                online.value = true
                dispatcher.scheduler.runCurrent()

                assertEquals(ConnectionStatus.CONNECTED, viewModel.uiState.value.connectionStatus)
                coVerify(exactly = 2) { refreshUseCase.invoke() }
                cancelAndIgnoreRemainingEvents()
            }
        }

    private fun roadtrip(isPending: Boolean) =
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
                                    status = if (isPending) STATUS_PENDING else STATUS_COMPLETED,
                                    updatedAt = "2026-12-03T10:00:00Z",
                                    isPendingSync = isPending,
                                ),
                            ),
                    ),
                ),
        )
}
