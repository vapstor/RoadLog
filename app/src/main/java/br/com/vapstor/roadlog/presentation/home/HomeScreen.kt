package br.com.vapstor.roadlog.presentation.home

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import br.com.vapstor.roadlog.presentation.components.ConnectionStatusBar

@Composable
fun HomeScreen(
    modifier: Modifier = Modifier,
    uiState: HomeUiState,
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
