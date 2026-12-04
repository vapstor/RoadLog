package br.com.vapstor.roadlog.presentation.roadtripdetail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import br.com.vapstor.roadlog.presentation.components.RoadtripProgressBar
import br.com.vapstor.roadlog.util.Constants

/**
 * Cabeçalho da tela de detalhes de roadtrip.
 * Exibe o título da viagem, resumo formatado do progresso e a barra de progresso em segmentos.
 */
@Composable
internal fun RoadtripDetailHeader(
    title: String,
    eventStatuses: List<String>,
) {
    val completedCount =
        remember(eventStatuses) { eventStatuses.count { it == Constants.STATUS_COMPLETED } }
    val skippedCount =
        remember(eventStatuses) { eventStatuses.count { it == Constants.STATUS_SKIPPED } }
    val totalCount = eventStatuses.size
    val progress = if (totalCount > 0) completedCount.toFloat() / totalCount else 0f
    val summary =
        if (skippedCount > 0) {
            val completedLabel = if (completedCount == 1) "concluído" else "concluídos"
            val skippedLabel = if (skippedCount == 1) "pulado" else "pulados"
            "$completedCount $completedLabel · $skippedCount $skippedLabel (de $totalCount)"
        } else {
            val completedLabel = if (completedCount == 1) "concluído" else "concluídos"
            "$completedCount de $totalCount $completedLabel"
        }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = summary,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.weight(1f),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = "${(progress * 100).toInt()}%",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
            )
        }

        RoadtripProgressBar(
            eventStatuses = eventStatuses,
            completedCount = completedCount,
            skippedCount = skippedCount,
        )
    }
}
