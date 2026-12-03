package br.com.vapstor.roadlog.presentation.roadtripdetail

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel

@Composable
fun RoadtripDetailRoute(
    onBackClick: () -> Unit,
    isDarkTheme: Boolean = false,
    onToggleTheme: () -> Unit = {},
    modifier: Modifier = Modifier,
    viewModel: RoadtripDetailViewModel = hiltViewModel(),
) {
    // O Route resolve o ViewModel; a tela recebe a dependência sem conhecer o Hilt.
    RoadtripDetailScreen(
        viewModel = viewModel,
        isDarkTheme = isDarkTheme,
        onToggleTheme = onToggleTheme,
        modifier = modifier,
        onBackClick = onBackClick,
    )
}
