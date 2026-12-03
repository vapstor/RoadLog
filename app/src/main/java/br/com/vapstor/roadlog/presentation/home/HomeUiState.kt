package br.com.vapstor.roadlog.presentation.home

import br.com.vapstor.roadlog.domain.model.Roadtrip
import br.com.vapstor.roadlog.presentation.components.ConnectionStatus

data class HomeUiState(
    // Loading inicial e refresh são separados para a lista permanecer visível durante a sincronização.
    val isLoading: Boolean = false,
    val isRefreshing: Boolean = false,
    val roadtrips: List<Roadtrip> = emptyList(),
    val selectedRoadtripId: String? = null,
    val errorMessage: String? = null,
    val connectionStatus: ConnectionStatus = ConnectionStatus.CONNECTED,
    val hasPendingSync: Boolean = false,
)
