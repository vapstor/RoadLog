package br.com.vapstor.roadlog.presentation.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import br.com.vapstor.roadlog.R

/** Barra compartilhada com identidade visual, tema e navegação opcional. */
@Composable
fun RoadLogTopAppBar(
    isDarkTheme: Boolean,
    onToggleTheme: () -> Unit,
    canNavigateBack: Boolean = false,
    onBackClick: () -> Unit = {},
) {
    CenterAlignedTopAppBar(
        title = {
            Image(
                painter = painterResource(R.drawable.roadlog_logo_horizontal),
                contentDescription = "RoadLog",
                modifier =
                    Modifier
                        .width(164.dp)
                        .height(48.dp),
            )
        },
        navigationIcon = {
            if (canNavigateBack) {
                IconButton(
                    onClick = onBackClick,
                    modifier =
                        Modifier.semantics {
                            contentDescription = "Voltar"
                        },
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimary,
                    )
                }
            }
        },
        actions = {
            IconButton(
                onClick = onToggleTheme,
                modifier =
                    Modifier.semantics {
                        contentDescription =
                            if (isDarkTheme) "Ativar tema claro" else "Ativar tema escuro"
                    },
            ) {
                Icon(
                    imageVector = if (isDarkTheme) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                    contentDescription = null,
                    tint = Color(0xFFFFA000),
                )
            }
        },
        colors =
            TopAppBarDefaults.topAppBarColors(
                containerColor = Color(0xFF0B2D5B),
                titleContentColor = MaterialTheme.colorScheme.onPrimary,
            ),
    )
}
