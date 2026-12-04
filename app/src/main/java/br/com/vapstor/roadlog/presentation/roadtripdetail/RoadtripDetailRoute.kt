package br.com.vapstor.roadlog.presentation.roadtripdetail

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel

/**
 * Rota Compose da tela de detalhes de uma roadtrip.
 * Injeta o [RoadtripDetailViewModel] via Hilt e encaminha o estado para a [RoadtripDetailScreen].
 */
@Composable
fun RoadtripDetailRoute(
    modifier: Modifier = Modifier,
    @Suppress("UNUSED_PARAMETER") onBackClick: () -> Unit = {},
    viewModel: RoadtripDetailViewModel = hiltViewModel(),
) {
    RoadtripDetailScreen(
        viewModel = viewModel,
        modifier = modifier,
    )
}
