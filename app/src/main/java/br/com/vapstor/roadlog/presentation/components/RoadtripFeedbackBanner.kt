package br.com.vapstor.roadlog.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import br.com.vapstor.roadlog.presentation.PresentationConstants

/** Exibe feedback recuperável de erro, com ações de dispensar e tentar novamente. */
@Composable
@Preview(showBackground = true)
fun RoadtripFeedbackBanner(
    modifier: Modifier = Modifier,
    message: String = "Ocorreu um erro",
    onDismiss: (() -> Unit)? = {},
    onRetry: (() -> Unit)? = {},
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
        shape = RoundedCornerShape(16.dp),
    ) {
        Column(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(
                        top = 12.dp,
                        start = 12.dp,
                        end = 12.dp,
                    ),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top,
            ) {
                Column(
                    modifier =
                        Modifier
                            .weight(if (onDismiss == null) 1f else 0.85f)
                            .padding(4.dp),
                ) {
                    Text(
                        text = message,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
                onDismiss?.let { dismiss ->
                    Column(
                        modifier = Modifier.weight(0.15f),
                        horizontalAlignment = Alignment.End,
                    ) {
                        IconButton(
                            onClick = dismiss,
                            modifier = Modifier.offset(y = (-8).dp, x = (8).dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = PresentationConstants.DISMISS_MESSAGE_DESCRIPTION,
                                tint = MaterialTheme.colorScheme.onErrorContainer,
                            )
                        }
                    }
                }
            }
            onRetry?.let { retry ->
                TextButton(
                    onClick = retry,
                    modifier =
                        Modifier
                            .align(Alignment.End)
                            .offset(y = (-4).dp),
                ) {
                    Text(PresentationConstants.RETRY_BUTTON_TEXT)
                }
            }
        }
    }
}
