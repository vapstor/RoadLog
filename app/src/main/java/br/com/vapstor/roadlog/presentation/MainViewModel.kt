package br.com.vapstor.roadlog.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.com.vapstor.roadlog.data.sync.NetworkMonitor
import br.com.vapstor.roadlog.domain.repository.RoadtripRepo
import br.com.vapstor.roadlog.presentation.components.ConnectionStatus
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

data class MainUiState(
    val connectionStatus: ConnectionStatus = ConnectionStatus.CONNECTED,
    val hasPendingSync: Boolean = false,
)

/**
 * ViewModel global da aplicação que provê o estado unificado para o App Shell compartilhado
 * (Scaffold contendo a TopAppBar e a ConnectionStatusBar no nível raiz).
 */
@HiltViewModel
class MainViewModel
    @Inject
    constructor(
        networkMonitor: NetworkMonitor,
        roadtripRepo: RoadtripRepo,
    ) : ViewModel() {
        val uiState: StateFlow<MainUiState> =
            combine(
                networkMonitor.isOnline,
                roadtripRepo.observeRoadtrips(),
            ) { isOnline, roadtrips ->
                val connectionStatus =
                    if (isOnline) ConnectionStatus.CONNECTED else ConnectionStatus.OFFLINE
                val hasPending =
                    roadtrips.any { roadtrip ->
                        roadtrip.cities.any { city ->
                            city.events.any { it.isPendingSync }
                        }
                    }
                MainUiState(
                    connectionStatus = connectionStatus,
                    hasPendingSync = hasPending,
                )
            }.stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000),
                initialValue = MainUiState(),
            )
    }
