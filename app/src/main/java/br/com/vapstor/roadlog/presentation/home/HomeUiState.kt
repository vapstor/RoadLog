package br.com.vapstor.roadlog.presentation.home

import br.com.vapstor.roadlog.domain.model.Roadtrip
import br.com.vapstor.roadlog.presentation.components.ConnectionStatus

/**
 * Estado de UI da tela inicial (Home).
 * Agrupa o estado de carregamento, lista de roadtrips, mensagens e status de sincronização.
 */
data class HomeUiState(
    val isLoading: Boolean = false,
    val isRefreshing: Boolean = false,
    val roadtrips: List<Roadtrip> = emptyList(),
    val selectedRoadtripId: String? = null,
    val errorMessage: String? = null,
    val connectionStatus: ConnectionStatus = ConnectionStatus.CONNECTED,
    val hasPendingSync: Boolean = false,
)
