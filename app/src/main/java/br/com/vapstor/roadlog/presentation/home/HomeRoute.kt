package br.com.vapstor.roadlog.presentation.home

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle

/**
 * Rota Compose da tela inicial (Home).
 * Conecta o [HomeViewModel] com a [HomeScreen] e encaminha a seleção de roadtrip.
 */
@Composable
fun HomeRoute(
    onRoadtripClick: (String) -> Unit,
    modifier: Modifier = Modifier,
    homeViewModel: HomeViewModel = hiltViewModel(),
) {
    val uiState by homeViewModel.uiState.collectAsStateWithLifecycle()

    HomeScreen(
        uiState = uiState,
        onRefresh = { homeViewModel.refresh() },
        onDismissError = homeViewModel::dismissError,
        onSelectRoadtrip = { roadtripId ->
            homeViewModel.onSelectRoadtrip(roadtripId)
            onRoadtripClick(roadtripId)
        },
        modifier = modifier,
    )
}
