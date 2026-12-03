package br.com.vapstor.roadlog.presentation.home

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import br.com.vapstor.roadlog.presentation.components.ConnectionStatusBar
import br.com.vapstor.roadlog.presentation.components.RoadLogTopAppBar

@Composable
fun HomeScreen(
    modifier: Modifier = Modifier,
    uiState: HomeUiState,
    isDarkTheme: Boolean = false,
    onToggleTheme: () -> Unit = {},
    onRefresh: () -> Unit,
    onSelectRoadtrip: (String) -> Unit,
    onDismissError: () -> Unit = {},
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        bottomBar = {
            ConnectionStatusBar(
                connectionStatus = uiState.connectionStatus,
                hasPendingSync = uiState.hasPendingSync,
            )
        },
        topBar = {
            RoadLogTopAppBar(
                isDarkTheme = isDarkTheme,
                onToggleTheme = onToggleTheme,
            )
        },
    ) { innerPadding ->
        HomeContent(
            uiState = uiState,
            onRefresh = onRefresh,
            onDismissError = onDismissError,
            onSelectRoadtrip = onSelectRoadtrip,
            modifier = Modifier.padding(innerPadding),
        )
    }
}
