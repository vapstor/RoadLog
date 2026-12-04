package br.com.vapstor.roadlog.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import br.com.vapstor.roadlog.util.Constants

/** Renderiza o progresso contínuo da viagem na ordem dos eventos. */
@Composable
fun RoadtripProgressBar(
    eventStatuses: List<String>,
    completedCount: Int,
    skippedCount: Int,
    modifier: Modifier = Modifier,
) {
    val totalCount = eventStatuses.size
    val description =
        "Progresso da viagem: $completedCount concluídos, $skippedCount pulados, " +
            "de $totalCount eventos"

    Row(
        modifier =
            modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surfaceContainerHighest)
                .semantics { contentDescription = description },
    ) {
        // Cada status ocupa o mesmo peso, preservando a sequência recebida pela tela.
        eventStatuses.forEach { status ->
            val segmentColor =
                when (status) {
                    Constants.STATUS_COMPLETED -> MaterialTheme.colorScheme.primary
                    Constants.STATUS_SKIPPED -> MaterialTheme.colorScheme.tertiary
                    else -> MaterialTheme.colorScheme.surfaceContainerHighest
                }

            Box(
                modifier =
                    Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .background(segmentColor),
            )
        }
    }
}
