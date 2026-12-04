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
import br.com.vapstor.roadlog.presentation.PresentationConstants
import br.com.vapstor.roadlog.util.Constants

/** Representa visualmente o status semântico de um evento. */
@Composable
fun EventStatusIcon(
    status: String,
    modifier: Modifier = Modifier,
) {
    val (statusIcon, statusColor, statusDescription) =
        when (status) {
            Constants.STATUS_COMPLETED -> {
                Triple(
                    Icons.Rounded.CheckCircle,
                    Color(0xFF2E7D32),
                    PresentationConstants.STATUS_DESC_COMPLETED,
                )
            }

            Constants.STATUS_IN_PROGRESS -> {
                Triple(
                    Icons.Rounded.PlayCircle,
                    Color(0xFF1565C0),
                    PresentationConstants.STATUS_DESC_IN_PROGRESS,
                )
            }

            Constants.STATUS_PENDING -> {
                Triple(
                    Icons.Rounded.RadioButtonUnchecked,
                    MaterialTheme.colorScheme.onSurfaceVariant,
                    PresentationConstants.STATUS_DESC_PENDING,
                )
            }

            Constants.STATUS_SKIPPED -> {
                Triple(
                    Icons.Rounded.Cancel,
                    MaterialTheme.colorScheme.outline,
                    PresentationConstants.STATUS_DESC_SKIPPED,
                )
            }

            else -> {
                Triple(
                    Icons.Rounded.RadioButtonUnchecked,
                    MaterialTheme.colorScheme.onSurfaceVariant,
                    status,
                )
            }
        }

    Icon(
        imageVector = statusIcon,
        contentDescription = statusDescription,
        tint = statusColor,
        modifier = modifier,
    )
}
