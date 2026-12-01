package br.com.vapstor.roadlog.presentation.home

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

@Composable
fun HomeScreen(
    uiState: HomeUiState,
    onRefresh: () -> Unit,
    onSelectRoadtrip: (String) -> Unit,
    onDismissError: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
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
