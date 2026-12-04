package br.com.vapstor.roadlog.presentation.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import br.com.vapstor.roadlog.presentation.PresentationConstants
import br.com.vapstor.roadlog.presentation.components.ConnectionStatus
import br.com.vapstor.roadlog.presentation.components.RoadtripFeedbackBanner

/** Apresenta estados de carregamento, feedback e a lista de roadtrips disponíveis. */
@Composable
fun HomeContent(
    modifier: Modifier = Modifier,
    uiState: HomeUiState,
    onRefresh: () -> Unit,
    onSelectRoadtrip: (String) -> Unit,
    onDismissError: () -> Unit = {},
) {
    // Os estados vazios e de erro ficam separados do conteúdo para não esconder dados existentes.
    val feedbackMessage =
        when (uiState.connectionStatus) {
            ConnectionStatus.OFFLINE -> PresentationConstants.OFFLINE_BANNER_MESSAGE
            else -> uiState.errorMessage
        }

    PullToRefreshBox(
        isRefreshing = uiState.isRefreshing,
        onRefresh = onRefresh,
        modifier = modifier.fillMaxSize(),
    ) {
        when {
            uiState.isLoading -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center,
                ) {
                    CircularProgressIndicator()
                }
            }

            else -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    item(key = "header", contentType = "header") {
                        HeaderSection()
                    }

                    feedbackMessage?.let { message ->
                        item(key = "feedback", contentType = "feedback") {
                            RoadtripFeedbackBanner(
                                message = message,
                                onDismiss =
                                    if (uiState.connectionStatus != ConnectionStatus.OFFLINE &&
                                        uiState.errorMessage != null
                                    ) {
                                        onDismissError
                                    } else {
                                        null
                                    },
                                onRetry = onRefresh,
                            )
                        }
                    }

                    if (uiState.roadtrips.isEmpty()) {
                        item(key = "empty_state", contentType = "empty_state") {
                            Text(
                                text = PresentationConstants.EMPTY_ROADTRIPS_MESSAGE,
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(vertical = 32.dp),
                            )
                        }
                    } else {
                        items(
                            items = uiState.roadtrips,
                            key = { it.id },
                            contentType = { "roadtrip_card" },
                        ) { roadtrip ->
                            RoadtripCard(
                                roadtrip = roadtrip,
                                onClick = { onSelectRoadtrip(roadtrip.id) },
                            )
                        }
                    }
                }
            }
        }
    }
}

/** Apresenta o título e a orientação da tela inicial. */
@Composable
private fun HeaderSection() {
    Column(modifier = Modifier.padding(bottom = 8.dp)) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Icon(
                imageVector = Icons.Rounded.DirectionsCar,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
            )
            Text(
                text = PresentationConstants.HOME_TITLE,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground,
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = PresentationConstants.HOME_SUBTITLE,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun HomeContentEmptyPreview() {
    MaterialTheme {
        HomeContent(
            uiState = HomeUiState(isLoading = false),
            onRefresh = {},
            onSelectRoadtrip = {},
        )
    }
}
