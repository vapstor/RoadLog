package br.com.vapstor.roadlog.presentation.roadtripdetail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.com.vapstor.roadlog.data.mapper.RoadtripSyncErrorMapper
import br.com.vapstor.roadlog.data.sync.NetworkMonitor
import br.com.vapstor.roadlog.domain.model.RoadtripSyncErrorType
import br.com.vapstor.roadlog.domain.model.RoadtripSyncException
import br.com.vapstor.roadlog.domain.usecase.GetRoadtripsUseCase
import br.com.vapstor.roadlog.domain.usecase.RefreshRoadtripsUseCase
import br.com.vapstor.roadlog.domain.usecase.ToggleEventCompletedUseCase
import br.com.vapstor.roadlog.domain.usecase.ToggleEventSkippedUseCase
import br.com.vapstor.roadlog.presentation.PresentationConstants
import br.com.vapstor.roadlog.presentation.components.ConnectionStatus
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlin.system.measureTimeMillis
import kotlin.time.Duration.Companion.milliseconds
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * ViewModel responsável pelo gerenciamento de estado da tela de detalhes da Roadtrip.
 * Garante que o Room opere como SSOT, isolando erros de operação (banner dismissable)
 * do status contínuo de conectividade (barra inferior de 3 estados).
 */
@HiltViewModel
class RoadtripDetailViewModel
    @Inject
    constructor(
        savedStateHandle: SavedStateHandle,
        private val getRoadtripsUseCase: GetRoadtripsUseCase,
        private val refreshRoadtripsUseCase: RefreshRoadtripsUseCase,
        private val toggleEventCompletedUseCase: ToggleEventCompletedUseCase,
        private val toggleEventSkippedUseCase: ToggleEventSkippedUseCase,
        private val networkMonitor: NetworkMonitor,
    ) : ViewModel() {
        private val roadtripId: String = checkNotNull(savedStateHandle[ROADTRIP_DETAIL_SCREEN_ARG_ROADTRIP_ID])

        private val _uiState = MutableStateFlow(RoadtripDetailUiState())
        val uiState: StateFlow<RoadtripDetailUiState> = _uiState.asStateFlow()
        private val isServerConnected = MutableStateFlow(true)

        init {
            observeRoadtrip()
            viewModelScope.launch {
                combine(networkMonitor.isOnline, isServerConnected) { online, serverConnected ->
                    when {
                        !online -> ConnectionStatus.OFFLINE
                        !serverConnected -> ConnectionStatus.SERVER_DISCONNECTED
                        else -> ConnectionStatus.CONNECTED
                    }
                }.collect { status ->
                    _uiState.update { it.copy(connectionStatus = status) }
                }
            }
            observeNetworkRecovery()
            refresh(minDurationMs = 0L, showIndicator = false)
        }

        private fun observeNetworkRecovery() {
            viewModelScope.launch {
                networkMonitor.isOnline.drop(1).collect { online ->
                    if (online) {
                        _uiState.update { it.copy(errorMessage = null) }
                        refresh(minDurationMs = 0L, showIndicator = false)
                    }
                }
            }
        }

        private fun observeRoadtrip() {
            viewModelScope.launch {
                getRoadtripsUseCase()
                    .map { list -> list.find { it.id == roadtripId } }
                    .catch { throwable ->
                        // Erros locais do Room não afetam o status de conectividade de rede/servidor.
                        _uiState.update { it.copy(errorMessage = PresentationConstants.errorMessage(throwable)) }
                    }.collect { selected ->
                        val hasPending =
                            selected?.cities?.any { city ->
                                city.events.any { it.isPendingSync }
                            } == true
                        _uiState.update {
                            it.copy(
                                roadtrip = selected,
                                hasPendingSync = hasPending,
                            )
                        }
                    }
            }
        }

        fun refresh(
            minDurationMs: Long = PresentationConstants.MIN_REFRESH_DURATION_MS,
            showIndicator: Boolean = true,
        ) {
            viewModelScope.launch {
                _uiState.update {
                    it.copy(
                        isRefreshing = showIndicator || it.isRefreshing,
                        errorMessage = null,
                    )
                }
                var result: Result<Unit>
                val elapsed =
                    measureTimeMillis {
                        result =
                            try {
                                refreshRoadtripsUseCase()
                            } catch (cancellation: CancellationException) {
                                throw cancellation
                            } catch (exception: Exception) {
                                Result.failure(exception)
                            }
                        result.fold(
                            onSuccess = {
                                isServerConnected.value = true
                            },
                            onFailure = { throwable ->
                                // Apenas falhas de rede/servidor (CONNECTION, TIMEOUT, SERVER) marcam o servidor como desconectado.
                                // Falhas locais (Room/banco) mantêm o status de conexão inalterado.
                                val syncException =
                                    throwable as? RoadtripSyncException ?: RoadtripSyncErrorMapper.map(throwable)
                                if (syncException.type != RoadtripSyncErrorType.UNKNOWN) {
                                    isServerConnected.value = false
                                }
                            },
                        )
                    }
                val remaining = (minDurationMs - elapsed).coerceAtLeast(0L)
                if (remaining > 0) {
                    delay(remaining.milliseconds)
                }
                _uiState.update { current ->
                    current.copy(
                        isRefreshing = !showIndicator && current.isRefreshing,
                        errorMessage = result.exceptionOrNull()?.let(PresentationConstants::errorMessage),
                    )
                }
            }
        }

        fun dismissError() {
            _uiState.update { it.copy(errorMessage = null) }
        }

        fun onToggleEventCompleted(eventId: String) {
            viewModelScope.launch {
                try {
                    toggleEventCompletedUseCase(eventId)
                } catch (e: Exception) {
                    _uiState.update { it.copy(errorMessage = PresentationConstants.errorMessage(e)) }
                }
            }
        }

        fun onToggleEventSkipped(eventId: String) {
            viewModelScope.launch {
                try {
                    toggleEventSkippedUseCase(eventId)
                } catch (e: Exception) {
                    _uiState.update { it.copy(errorMessage = PresentationConstants.errorMessage(e)) }
                }
            }
        }
    }

const val ROADTRIP_DETAIL_SCREEN_ARG_ROADTRIP_ID =
    br.com.vapstor.roadlog.util.Constants.ROADTRIP_DETAIL_ARG
