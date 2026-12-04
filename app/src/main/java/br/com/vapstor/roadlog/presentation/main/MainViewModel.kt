package br.com.vapstor.roadlog.presentation.main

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
    val connectionStatus: ConnectionStatus = ConnectionStatus.OFFLINE,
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
                roadtripRepo.isServerConnected,
                roadtripRepo.observeRoadtrips(),
            ) { isOnline, isServerConnected, roadtrips ->
                val connectionStatus =
                    when {
                        !isOnline -> ConnectionStatus.OFFLINE
                        !isServerConnected -> ConnectionStatus.SERVER_DISCONNECTED
                        else -> ConnectionStatus.CONNECTED
                    }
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
