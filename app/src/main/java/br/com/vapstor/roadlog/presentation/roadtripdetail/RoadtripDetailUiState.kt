package br.com.vapstor.roadlog.presentation.roadtripdetail

import br.com.vapstor.roadlog.domain.model.Roadtrip
import br.com.vapstor.roadlog.presentation.components.ConnectionStatus

/**
 * Estado de UI da tela de detalhes da roadtrip.
 * Contém o modelo da viagem, indicadores de refresh/erro e status de sincronização.
 */
data class RoadtripDetailUiState(
    val roadtrip: Roadtrip? = null,
    val isRefreshing: Boolean = false,
    val errorMessage: String? = null,
    val connectionStatus: ConnectionStatus = ConnectionStatus.CONNECTED,
    val hasPendingSync: Boolean = false,
)
