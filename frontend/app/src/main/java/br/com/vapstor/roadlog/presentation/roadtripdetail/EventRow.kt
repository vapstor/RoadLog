package br.com.vapstor.roadlog.presentation.roadtripdetail

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import br.com.vapstor.roadlog.domain.model.Event
import br.com.vapstor.roadlog.presentation.PresentationConstants
import br.com.vapstor.roadlog.presentation.components.EventStatusIcon
import br.com.vapstor.roadlog.presentation.components.formatEventDate
import br.com.vapstor.roadlog.util.Constants

/**
 * Seção de eventos de uma cidade e linha individual de cada evento.
 * Permite marcar a conclusão (ícone da esquerda) e o pulo (ícone da direita) de forma atômica.
 */
@Composable
internal fun CityEventsSection(
    events: List<Event>,
    onToggleEventCompleted: (String) -> Unit,
    onToggleEventSkipped: (String) -> Unit,
) {
    if (events.isEmpty()) {
        Text(
            text = PresentationConstants.EMPTY_EVENTS_MESSAGE,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    } else {
        events.forEachIndexed { index, event ->
            EventRow(
                event = event,
                onToggleEventCompleted = onToggleEventCompleted,
                onToggleEventSkipped = onToggleEventSkipped,
            )
            if (index < events.lastIndex) {
                HorizontalDivider(
                    modifier = Modifier.padding(vertical = 8.dp),
                    color = MaterialTheme.colorScheme.outlineVariant,
                )
            }
        }
    }
}

@Composable
private fun EventRow(
    event: Event,
    onToggleEventCompleted: (String) -> Unit,
    onToggleEventSkipped: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val formattedDate =
        remember(event.updatedAt) {
            formatEventDate(event.updatedAt)
        }

    Row(
        modifier =
            modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // Ícone de status à esquerda (clicável para alternar Concluído / Pendente)
        Box(
            modifier =
                Modifier
                    .size(40.dp)
                    .clickable { onToggleEventCompleted(event.id) },
            contentAlignment = Alignment.Center,
        ) {
            EventStatusIcon(
                status = event.status,
                modifier = Modifier.size(24.dp),
            )
        }

        // Título e data centralizados
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = event.title,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = "Atualizado: $formattedDate",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        // Ícone à direita para pular / desfazer pulo (SKIPPED <-> PENDING)
        val isSkipped = event.status == Constants.STATUS_SKIPPED
        Box(
            modifier =
                Modifier
                    .size(40.dp)
                    .clickable { onToggleEventSkipped(event.id) },
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Rounded.SkipNext,
                contentDescription =
                    if (isSkipped) {
                        PresentationConstants.UN_SKIP_EVENT_DESCRIPTION
                    } else {
                        PresentationConstants.SKIP_EVENT_DESCRIPTION
                    },
                tint =
                    if (isSkipped) {
                        MaterialTheme.colorScheme.tertiary
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                modifier = Modifier.size(22.dp),
            )
        }
    }
}
