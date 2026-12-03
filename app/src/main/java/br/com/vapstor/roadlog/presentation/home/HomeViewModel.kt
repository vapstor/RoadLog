package br.com.vapstor.roadlog.presentation.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.com.vapstor.roadlog.data.mapper.RoadtripSyncErrorMapper
import br.com.vapstor.roadlog.data.sync.NetworkMonitor
import br.com.vapstor.roadlog.domain.model.RoadtripSyncErrorType
import br.com.vapstor.roadlog.domain.model.RoadtripSyncException
import br.com.vapstor.roadlog.domain.usecase.GetRoadtripsUseCase
import br.com.vapstor.roadlog.domain.usecase.RefreshRoadtripsUseCase
import br.com.vapstor.roadlog.presentation.PresentationConstants
import br.com.vapstor.roadlog.presentation.components.ConnectionStatus
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlin.system.measureTimeMillis
import kotlin.time.Duration.Companion.milliseconds
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * ViewModel responsável pelo gerenciamento de estado da tela inicial (Home).
 * Segue a arquitetura limpa:
 * - Room atua como a Fonte Única de Verdade (SSOT), emitindo dados locais reativamente.
 * - O estado contínuo de rede (dispositivo + servidor) é separado dos erros pontuais de operação (errorMessage).
 */
@HiltViewModel
class HomeViewModel
    @Inject
    constructor(
        private val getRoadtripsUseCase: GetRoadtripsUseCase,
        private val refreshRoadtripsUseCase: RefreshRoadtripsUseCase,
        private val networkMonitor: NetworkMonitor,
    ) : ViewModel() {
        private val isLoading = MutableStateFlow(true)
        private val errorMessage = MutableStateFlow<String?>(null)
        private val selectedRoadtripId = MutableStateFlow<String?>(null)
        private val isServerConnected = MutableStateFlow(false)

        // Filtra os dados emitidos pelo Room mantendo reatividade local.
        private val roadtripsFlow =
            getRoadtripsUseCase()
                .catch { throwable ->
                    isLoading.value = false
                    errorMessage.value = PresentationConstants.errorMessage(throwable)
                    emit(emptyList())
                }.map { roadtrips ->
                    roadtrips.map { roadtrip ->
                        roadtrip.copy(
                            cities = roadtrip.cities.filter { city -> city.events.isNotEmpty() },
                        )
                    }
                }

        // Combina conectividade do dispositivo (isOnline) com a saúde da API (isServerConnected)
        // para derivar um dos 3 estados: CONNECTED, SERVER_DISCONNECTED ou OFFLINE.
        private val connectivityFlow =
            combine(networkMonitor.isOnline, isServerConnected) { online, serverConnected ->
                when {
                    !online -> ConnectionStatus.OFFLINE
                    !serverConnected -> ConnectionStatus.SERVER_DISCONNECTED
                    else -> ConnectionStatus.CONNECTED
                }
            }

        val uiState: StateFlow<HomeUiState> =
            combine(
                roadtripsFlow,
                isLoading,
                selectedRoadtripId,
                errorMessage,
                connectivityFlow,
            ) { roadtrips, loading, selectedId, error, connectionStatus ->
                val currentSelectedId = selectedId ?: roadtrips.firstOrNull()?.id
                val hasPending =
                    roadtrips.any { roadtrip ->
                        roadtrip.cities.any { city ->
                            city.events.any { it.isPendingSync }
                        }
                    }

                HomeUiState(
                    isLoading = loading && roadtrips.isEmpty(),
                    isRefreshing = loading && roadtrips.isNotEmpty(),
                    roadtrips = roadtrips,
                    selectedRoadtripId = currentSelectedId,
                    errorMessage = error,
                    connectionStatus = connectionStatus,
                    hasPendingSync = hasPending,
                )
            }.stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000),
                initialValue = HomeUiState(isLoading = true),
            )

        fun onSelectRoadtrip(roadtripId: String) {
            selectedRoadtripId.value = roadtripId
        }

        fun dismissError() {
            errorMessage.value = null
        }

        init {
            observeNetworkRecovery()
            refresh(minDurationMs = 0L, showIndicator = false)
        }

        private fun observeNetworkRecovery() {
            viewModelScope.launch {
                networkMonitor.isOnline.drop(1).collect { online ->
                    if (online) {
                        errorMessage.value = null
                        refresh(minDurationMs = 0L, showIndicator = false)
                    }
                }
            }
        }

        fun refresh(
            minDurationMs: Long = PresentationConstants.MIN_REFRESH_DURATION_MS,
            showIndicator: Boolean = true,
        ) {
            viewModelScope.launch {
                if (showIndicator) {
                    isLoading.value = true
                }
                errorMessage.value = null
                var refreshResult: Result<Unit>
                val elapsed =
                    measureTimeMillis {
                        refreshResult =
                            try {
                                refreshRoadtripsUseCase()
                            } catch (cancellation: CancellationException) {
                                throw cancellation
                            } catch (exception: Exception) {
                                Result.failure(exception)
                            }
                        refreshResult.fold(
                            onSuccess = {
                                isServerConnected.value = true
                            },
                            onFailure = { throwable ->
                                errorMessage.value = PresentationConstants.errorMessage(throwable)
                                val syncException =
                                    throwable as? RoadtripSyncException ?: RoadtripSyncErrorMapper.map(throwable)
                                if (syncException.type != RoadtripSyncErrorType.UNKNOWN) {
                                    isServerConnected.value = false
                                } else {
                                    if (networkMonitor.isOnline.value) {
                                        isServerConnected.value = true
                                    }
                                }
                            },
                        )
                    }
                val remaining = (minDurationMs - elapsed).coerceAtLeast(0L)
                if (remaining > 0) {
                    delay(remaining.milliseconds)
                }
                isLoading.value = false
            }
        }
    }
