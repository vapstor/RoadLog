package br.com.vapstor.roadlog.presentation.roadtripdetail

import br.com.vapstor.roadlog.domain.model.Roadtrip
import br.com.vapstor.roadlog.presentation.components.ConnectionStatus

data class RoadtripDetailUiState(
    // Roadtrip nula representa conteúdo ainda indisponível ou identificador não encontrado.
    val roadtrip: Roadtrip? = null,
    val isRefreshing: Boolean = false,
    val errorMessage: String? = null,
    val connectionStatus: ConnectionStatus = ConnectionStatus.CONNECTED,
    val hasPendingSync: Boolean = false,
)
