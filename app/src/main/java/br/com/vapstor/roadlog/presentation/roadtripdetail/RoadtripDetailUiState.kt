package br.com.vapstor.roadlog.presentation.roadtripdetail

import br.com.vapstor.roadlog.domain.model.Roadtrip

data class RoadtripDetailUiState(
    // Roadtrip nula representa conteúdo ainda indisponível ou identificador não encontrado.
    val roadtrip: Roadtrip? = null,
    val isRefreshing: Boolean = false,
    val errorMessage: String? = null,
)
