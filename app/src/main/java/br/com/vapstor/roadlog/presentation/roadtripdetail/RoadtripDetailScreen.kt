package br.com.vapstor.roadlog.presentation.roadtripdetail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import br.com.vapstor.roadlog.domain.model.City
import br.com.vapstor.roadlog.domain.model.Roadtrip
import br.com.vapstor.roadlog.presentation.PresentationConstants
import br.com.vapstor.roadlog.presentation.components.CityAccordionCard
import br.com.vapstor.roadlog.presentation.components.ConnectionStatus
import br.com.vapstor.roadlog.presentation.components.RoadtripFeedbackBanner
import br.com.vapstor.roadlog.util.Constants

@Composable
fun RoadtripDetailScreen(
    viewModel: RoadtripDetailViewModel,
    modifier: Modifier = Modifier,
) {
    // A tela acompanha o estado apenas enquanto está ativa no ciclo de vida Android.
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val roadtrip = uiState.roadtrip
    val feedbackMessage =
        when (uiState.connectionStatus) {
            ConnectionStatus.OFFLINE -> PresentationConstants.OFFLINE_BANNER_MESSAGE
            else -> uiState.errorMessage
        }
    val onDismissFeedback =
        if (uiState.connectionStatus != ConnectionStatus.OFFLINE && uiState.errorMessage != null) {
            viewModel::dismissError
        } else {
            null
        }

    PullToRefreshBox(
        isRefreshing = uiState.isRefreshing,
        onRefresh = { viewModel.refresh() },
        modifier = modifier.fillMaxSize(),
    ) {
        if (roadtrip == null) {
            Column(
                modifier =
                    Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                feedbackMessage?.let { message ->
                    RoadtripFeedbackBanner(
                        message = message,
                        onDismiss = onDismissFeedback,
                        onRetry = { viewModel.refresh() },
                    )
                }
                Text(
                    text =
                        if (uiState.errorMessage == null) {
                            PresentationConstants.ROADTRIP_NOT_FOUND_MESSAGE
                        } else {
                            PresentationConstants.ROADTRIP_LOCAL_DATA_UNAVAILABLE_MESSAGE
                        },
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        } else {
            RoadtripDetailContent(
                roadtrip = roadtrip,
                feedbackMessage = feedbackMessage,
                onDismissFeedback = onDismissFeedback,
                onRetry = { viewModel.refresh() },
                onToggleEventCompleted = viewModel::onToggleEventCompleted,
                onToggleEventSkipped = viewModel::onToggleEventSkipped,
            )
        }
    }
}

@Composable
private fun RoadtripDetailContent(
    modifier: Modifier = Modifier,
    roadtrip: Roadtrip,
    feedbackMessage: String?,
    onDismissFeedback: (() -> Unit)?,
    onRetry: () -> Unit,
    onToggleEventCompleted: (String) -> Unit,
    onToggleEventSkipped: (String) -> Unit,
) {
    // A ordenação e a cidade atual só são recalculadas quando a lista de cidades muda.
    val sortedCities = remember(roadtrip.cities) { roadtrip.cities.sortedBy { it.order } }
    val cityProgress =
        remember(sortedCities) {
            sortedCities.map { city ->
                CityProgress(
                    city = city,
                    completedCount = city.events.count { it.status == Constants.STATUS_COMPLETED },
                    skippedCount = city.events.count { it.status == Constants.STATUS_SKIPPED },
                )
            }
        }
    val currentCityId =
        remember(sortedCities) {
            // A primeira cidade com atividade pendente guia a expansão; se acabou, fica a última.
            sortedCities
                .firstOrNull { city ->
                    city.events.any {
                        it.status != Constants.STATUS_COMPLETED &&
                            it.status != Constants.STATUS_SKIPPED
                    }
                }?.id ?: sortedCities.lastOrNull()?.id
        }

    // O estado inicial de expansão é determinado no primeiro frame de composição,
    // eliminando recomposições extras e piscadas no primeiro frame de entrada da tela.
    var expandedCityIds by remember(currentCityId) {
        mutableStateOf(if (currentCityId != null) setOf(currentCityId) else emptySet())
    }

    // A sequência da barra segue a ordem das cidades e dos eventos em cada cidade.
    val eventStatuses =
        remember(sortedCities) {
            sortedCities.flatMap { city -> city.events.map { it.status } }
        }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        feedbackMessage?.let { message ->
            item(key = "feedback", contentType = "feedback") {
                RoadtripFeedbackBanner(
                    message = message,
                    onDismiss = onDismissFeedback,
                    onRetry = onRetry,
                )
            }
        }

        item(key = "header", contentType = "header") {
            RoadtripDetailHeader(
                title = roadtrip.title,
                eventStatuses = eventStatuses,
            )
        }

        items(
            items = cityProgress,
            key = { it.city.id },
            contentType = { "city_card" },
        ) { progress ->
            val city = progress.city
            val isExpanded = expandedCityIds.contains(city.id)
            CityAccordionCard(
                cityName = city.name,
                cityOrder = city.order,
                completedCount = progress.completedCount,
                skippedCount = progress.skippedCount,
                totalCount = city.events.size,
                isExpanded = isExpanded,
                onToggleExpand = {
                    expandedCityIds =
                        if (isExpanded) {
                            expandedCityIds - city.id
                        } else {
                            expandedCityIds + city.id
                        }
                },
                content = {
                    CityEventsSection(
                        events = city.events,
                        onToggleEventCompleted = onToggleEventCompleted,
                        onToggleEventSkipped = onToggleEventSkipped,
                    )
                },
            )
        }
    }
}

private data class CityProgress(
    val city: City,
    val completedCount: Int,
    val skippedCount: Int,
)
