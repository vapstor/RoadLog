package br.com.vapstor.roadlog.presentation.home

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

@Composable
fun HomeScreen(
    uiState: HomeUiState,
    onRefresh: () -> Unit,
    onSelectRoadtrip: (String) -> Unit,
    modifier: Modifier = Modifier,
    onDismissError: () -> Unit = {},
) {
    HomeContent(
        uiState = uiState,
        onRefresh = onRefresh,
        onDismissError = onDismissError,
        onSelectRoadtrip = onSelectRoadtrip,
        modifier = modifier,
    )
}
