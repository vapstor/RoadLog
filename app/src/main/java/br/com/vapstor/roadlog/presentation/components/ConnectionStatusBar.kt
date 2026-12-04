package br.com.vapstor.roadlog.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import br.com.vapstor.roadlog.presentation.PresentationConstants

enum class ConnectionStatus {
    CONNECTED,
    SERVER_DISCONNECTED,
    OFFLINE,
}

/** Exibe o estado de conectividade e eventuais alterações pendentes de sincronização. */
@Composable
fun ConnectionStatusBar(
    modifier: Modifier = Modifier,
    connectionStatus: ConnectionStatus,
    hasPendingSync: Boolean = false,
) {
    val backgroundColor =
        when (connectionStatus) {
            ConnectionStatus.CONNECTED,
            ConnectionStatus.SERVER_DISCONNECTED,
            -> MaterialTheme.colorScheme.surfaceVariant
            ConnectionStatus.OFFLINE -> MaterialTheme.colorScheme.errorContainer
        }

    val contentColor =
        when (connectionStatus) {
            ConnectionStatus.CONNECTED,
            ConnectionStatus.SERVER_DISCONNECTED,
            -> MaterialTheme.colorScheme.onSurfaceVariant
            ConnectionStatus.OFFLINE -> MaterialTheme.colorScheme.onErrorContainer
        }

    val indicatorColor =
        when (connectionStatus) {
            ConnectionStatus.CONNECTED -> Color(0xFF4CAF50) // Green
            ConnectionStatus.SERVER_DISCONNECTED -> Color(0xFFFF9800) // Amber / Orange
            ConnectionStatus.OFFLINE -> MaterialTheme.colorScheme.error
        }

    val statusText =
        when (connectionStatus) {
            ConnectionStatus.CONNECTED -> PresentationConstants.STATUS_CONNECTED
            ConnectionStatus.SERVER_DISCONNECTED -> PresentationConstants.STATUS_SERVER_DISCONNECTED
            ConnectionStatus.OFFLINE -> PresentationConstants.STATUS_OFFLINE
        }

    val fullStatusText =
        if (connectionStatus == ConnectionStatus.OFFLINE && hasPendingSync) {
            "$statusText • ${PresentationConstants.PENDING_SYNC_LABEL}"
        } else {
            statusText
        }

    Surface(
        modifier = modifier.fillMaxWidth(),
        color = backgroundColor,
        contentColor = contentColor,
    ) {
        Row(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier =
                    Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(indicatorColor),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = fullStatusText,
                style = MaterialTheme.typography.bodySmall,
            )
        }
    }
}
