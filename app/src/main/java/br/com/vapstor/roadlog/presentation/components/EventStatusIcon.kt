package br.com.vapstor.roadlog.presentation.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import br.com.vapstor.roadlog.util.RoadtripConstants

@Composable
fun EventStatusIcon(
    status: String,
    modifier: Modifier = Modifier,
) {
    val (statusIcon, statusColor, statusDescription) =
        when (status) {
            RoadtripConstants.STATUS_COMPLETED ->
                Triple(Icons.Rounded.CheckCircle, Color(0xFF2E7D32), "Concluído")
            RoadtripConstants.STATUS_IN_PROGRESS ->
                Triple(Icons.Rounded.PlayCircle, Color(0xFF1565C0), "Em andamento")
            RoadtripConstants.STATUS_PENDING ->
                Triple(
                    Icons.Rounded.RadioButtonUnchecked,
                    MaterialTheme.colorScheme.onSurfaceVariant,
                    "Pendente",
                )
            RoadtripConstants.STATUS_SKIPPED ->
                Triple(
                    Icons.Rounded.Cancel,
                    MaterialTheme.colorScheme.outline,
                    "Ignorado",
                )
            else ->
                Triple(
                    Icons.Rounded.RadioButtonUnchecked,
                    MaterialTheme.colorScheme.onSurfaceVariant,
                    status,
                )
        }

    Icon(
        imageVector = statusIcon,
        contentDescription = statusDescription,
        tint = statusColor,
        modifier = modifier,
    )
}
