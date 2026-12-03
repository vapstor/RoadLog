package br.com.vapstor.roadlog.presentation.roadtripdetail

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel

@Composable
fun RoadtripDetailRoute(
    modifier: Modifier = Modifier,
    @Suppress("UNUSED_PARAMETER") onBackClick: () -> Unit = {},
    viewModel: RoadtripDetailViewModel = hiltViewModel(),
) {
    // O Route resolve o ViewModel; a tela recebe a dependência sem conhecer o Hilt.
    RoadtripDetailScreen(
        viewModel = viewModel,
        modifier = modifier,
    )
}
