package br.com.vapstor.roadlog.presentation.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.com.vapstor.roadlog.domain.usecase.GetRoadtripsUseCase
import br.com.vapstor.roadlog.domain.usecase.RefreshRoadtripsUseCase
import br.com.vapstor.roadlog.presentation.PresentationConstants
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlin.system.measureTimeMillis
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
    ) : ViewModel() {
        private val isLoading = MutableStateFlow(true)
        private val errorMessage = MutableStateFlow<String?>(null)
        private val selectedRoadtripId = MutableStateFlow<String?>(null)

        // Filtra uma vez por emissão do Room, não a cada mudança de loading ou seleção.
        private val roadtripsFlow =
            getRoadtripsUseCase()
                .catch { throwable ->
                    isLoading.value = false
                    errorMessage.value = throwable.message ?: "Erro ao carregar roadtrips"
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

        init {
            refresh(minDurationMs = 0L)
        }

        fun refresh(minDurationMs: Long = PresentationConstants.MIN_REFRESH_DURATION_MS) {
            viewModelScope.launch {
                isLoading.value = true
                errorMessage.value = null
                // Mantém o indicador visível pelo tempo mínimo, mesmo com resposta local rápida.
                val elapsed =
                    measureTimeMillis {
                        refreshRoadtripsUseCase()
                            .onFailure { throwable ->
                                errorMessage.value = throwable.message ?: "Erro ao sincronizar roadtrips"
                            }
                    }
                val remaining = (minDurationMs - elapsed).coerceAtLeast(0L)
                if (remaining > 0) {
                    delay(remaining)
                }
                isLoading.value = false
            }
        }
    }
