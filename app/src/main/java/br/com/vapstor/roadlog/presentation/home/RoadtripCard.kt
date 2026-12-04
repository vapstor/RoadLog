package br.com.vapstor.roadlog.presentation.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import br.com.vapstor.roadlog.domain.model.Roadtrip
import br.com.vapstor.roadlog.presentation.PresentationConstants

/**
 * Cartão de resumo de uma roadtrip exibido na lista da tela inicial.
 */
@Composable
internal fun RoadtripCard(
    roadtrip: Roadtrip,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val totalCities = roadtrip.cities.size
    val totalEvents = roadtrip.cities.sumOf { it.events.size }

    Card(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        colors =
            CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            ),
    ) {
        Row(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(
                    text = roadtrip.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )

                Text(
                    text =
                        "$totalCities ${if (totalCities == 1) "cidade" else "cidades"} • " +
                            "$totalEvents ${if (totalEvents == 1) "evento" else "eventos"}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )

                if (roadtrip.cities.isNotEmpty()) {
                    val citiesSummary = roadtrip.cities.joinToString(" → ") { it.name }
                    Text(
                        text = citiesSummary,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            Icon(
                imageVector = Icons.Rounded.ChevronRight,
                contentDescription = PresentationConstants.VIEW_DETAILS_DESCRIPTION,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
