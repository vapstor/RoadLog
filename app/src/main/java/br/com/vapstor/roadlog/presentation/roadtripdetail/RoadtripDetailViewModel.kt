package br.com.vapstor.roadlog.presentation.roadtripdetail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.com.vapstor.roadlog.data.sync.NetworkMonitor
import br.com.vapstor.roadlog.domain.model.RoadtripSyncErrorType
import br.com.vapstor.roadlog.domain.model.RoadtripSyncException
import br.com.vapstor.roadlog.domain.usecase.GetRoadtripsUseCase
import br.com.vapstor.roadlog.domain.usecase.RefreshRoadtripsUseCase
import br.com.vapstor.roadlog.presentation.PresentationConstants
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
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class RoadtripDetailViewModel
    @Inject
    constructor(
        savedStateHandle: SavedStateHandle,
        private val getRoadtripsUseCase: GetRoadtripsUseCase,
        private val refreshRoadtripsUseCase: RefreshRoadtripsUseCase,
        private val networkMonitor: NetworkMonitor,
    ) : ViewModel() {
        private val roadtripId: String = checkNotNull(savedStateHandle[ROADTRIP_DETAIL_SCREEN_ARG_ROADTRIP_ID])

        private val _uiState = MutableStateFlow(RoadtripDetailUiState())
        val uiState: StateFlow<RoadtripDetailUiState> = _uiState.asStateFlow()

        init {
            observeRoadtrip()
            viewModelScope.launch {
                networkMonitor.networkAvailable.collect {
                    _uiState.update { it.copy(errorMessage = null) }
                }
            }
            viewModelScope.launch {
                networkMonitor.networkLost.collect {
                    _uiState.update {
                        it.copy(
                            errorMessage =
                                PresentationConstants.errorMessage(
                                    RoadtripSyncException(RoadtripSyncErrorType.CONNECTION),
                                ),
                        )
                    }
                }
            }
        }

        private fun observeRoadtrip() {
            viewModelScope.launch {
                // O Room emite a fonte de verdade; selecionar aqui mantém a tela reativa a syncs.
                getRoadtripsUseCase()
                    .map { list -> list.find { it.id == roadtripId } }
                    .catch { throwable ->
                        _uiState.update { it.copy(errorMessage = PresentationConstants.errorMessage(throwable)) }
                    }.collect { selected ->
                        _uiState.update { it.copy(roadtrip = selected) }
                    }
            }
        }

        fun refresh(minDurationMs: Long = PresentationConstants.MIN_REFRESH_DURATION_MS) {
            viewModelScope.launch {
                _uiState.update { it.copy(isRefreshing = true, errorMessage = null) }
                // A espera pertence à apresentação para o gesto de refresh ter feedback perceptível.
                var result: Result<Unit> = Result.success(Unit)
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
                    }
                val remaining = (minDurationMs - elapsed).coerceAtLeast(0L)
                if (remaining > 0) {
                    delay(remaining.milliseconds)
                }
                _uiState.update { current ->
                    current.copy(
                        isRefreshing = false,
                        errorMessage = result.exceptionOrNull()?.let(PresentationConstants::errorMessage),
                    )
                }
            }
        }

        fun dismissError() {
            _uiState.update { it.copy(errorMessage = null) }
        }
    }

const val ROADTRIP_DETAIL_SCREEN_ARG_ROADTRIP_ID = "roadtripId"
