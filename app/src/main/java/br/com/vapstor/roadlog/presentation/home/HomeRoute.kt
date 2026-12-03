package br.com.vapstor.roadlog.presentation.home

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
fun HomeRoute(
    onRoadtripClick: (String) -> Unit,
    isDarkTheme: Boolean = false,
    onToggleTheme: () -> Unit = {},
    modifier: Modifier = Modifier,
    homeViewModel: HomeViewModel = hiltViewModel(),
) {
    // O Route liga o fluxo do ViewModel à UI e encaminha a seleção para a navegação.
    val uiState by homeViewModel.uiState.collectAsStateWithLifecycle()

    HomeScreen(
        uiState = uiState,
        isDarkTheme = isDarkTheme,
        onToggleTheme = onToggleTheme,
        onRefresh = { homeViewModel.refresh() },
        onDismissError = homeViewModel::dismissError,
        onSelectRoadtrip = { roadtripId ->
            homeViewModel.onSelectRoadtrip(roadtripId)
            onRoadtripClick(roadtripId)
        },
        modifier = modifier,
    )
}
