package br.com.vapstor.roadlog.presentation.home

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
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 *  ViewModel para gerenciar o estado da tela inicial, incluindo a lista de roadtrips e o roadtrip selecionado.
 *  Ele utiliza o GetRoadtripUseCase para buscar os dados de roadtrips do repositório
 *  e expor o estado da UI através de um StateFlow.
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

        // Filtra uma vez por emissão do Room, não a cada mudança de loading ou seleção.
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

        val uiState: StateFlow<HomeUiState> =
            combine(
                roadtripsFlow,
                isLoading,
                selectedRoadtripId,
                errorMessage,
            ) { roadtrips, loading, selectedId, error ->
                val currentSelectedId = selectedId ?: roadtrips.firstOrNull()?.id

                HomeUiState(
                    isLoading = loading && roadtrips.isEmpty(),
                    isRefreshing = loading && roadtrips.isNotEmpty(),
                    roadtrips = roadtrips,
                    selectedRoadtripId = currentSelectedId,
                    errorMessage = error,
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
            refresh(minDurationMs = 0L)
            viewModelScope.launch {
                networkMonitor.networkAvailable.collect {
                    errorMessage.value = null
                }
            }

            viewModelScope.launch {
                networkMonitor.networkLost.collect {
                    errorMessage.value =
                        PresentationConstants.errorMessage(
                            RoadtripSyncException(RoadtripSyncErrorType.CONNECTION),
                        )
                }
            }
        }

        fun refresh(minDurationMs: Long = PresentationConstants.MIN_REFRESH_DURATION_MS) {
            viewModelScope.launch {
                isLoading.value = true
                errorMessage.value = null
                // Mantém o indicador visível pelo tempo mínimo, mesmo com resposta local rápida.
                val elapsed =
                    measureTimeMillis {
                        val result =
                            try {
                                refreshRoadtripsUseCase()
                            } catch (cancellation: CancellationException) {
                                throw cancellation
                            } catch (exception: Exception) {
                                Result.failure(exception)
                            }
                        result.onFailure { throwable ->
                            errorMessage.value = PresentationConstants.errorMessage(throwable)
                        }
                    }
                val remaining = (minDurationMs - elapsed).coerceAtLeast(0L)
                if (remaining > 0) {
                    delay(remaining.milliseconds)
                }
                isLoading.value = false
            }
        }
    }
