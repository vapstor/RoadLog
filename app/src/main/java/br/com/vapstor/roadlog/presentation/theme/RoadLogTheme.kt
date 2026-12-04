package br.com.vapstor.roadlog.presentation.theme

import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import br.com.vapstor.roadlog.R

private val RoadLogFontFamily =
    FontFamily(
        Font(R.font.montserrat_variable, FontWeight.Normal),
        Font(R.font.montserrat_variable, FontWeight.Medium),
        Font(R.font.montserrat_variable, FontWeight.SemiBold),
        Font(R.font.montserrat_variable, FontWeight.Bold),
    )

private val RoadLogLightColors =
    lightColorScheme(
        primary = Color(0xFF2563EB),
        onPrimary = Color.White,
        primaryContainer = Color(0xFFDBEAFE),
        onPrimaryContainer = Color(0xFF0B2D5B),
        secondary = Color(0xFFF57C00),
        onSecondary = Color(0xFF0B2D5B),
        tertiary = Color(0xFF0B2D5B),
        background = Color(0xFFF7F9FC),
        onBackground = Color(0xFF0B1F3A),
        surface = Color.White,
        onSurface = Color(0xFF0B1F3A),
        surfaceVariant = Color(0xFFE5E7EB),
        onSurfaceVariant = Color(0xFF475569),
        outline = Color(0xFF94A3B8),
    )

private val RoadLogDarkColors =
    darkColorScheme(
        primary = Color(0xFF60A5FA),
        onPrimary = Color(0xFF08234A),
        primaryContainer = Color(0xFF123C75),
        onPrimaryContainer = Color(0xFFDBEAFE),
        secondary = Color(0xFFFFA726),
        onSecondary = Color(0xFF2B1600),
        tertiary = Color(0xFF93C5FD),
        background = Color(0xFF07182D),
        onBackground = Color(0xFFEAF1FA),
        surface = Color(0xFF0B213C),
        onSurface = Color(0xFFEAF1FA),
        surfaceVariant = Color(0xFF18314F),
        onSurfaceVariant = Color(0xFFCAD5E3),
        outline = Color(0xFF8496AD),
    )

/**
 * Tema do aplicativo RoadLog.
 * Aplica os esquemas de cores claro/escuro e a fonte Montserrat via MaterialTheme.
 */
@Composable
fun RoadLogTheme(
    darkTheme: Boolean,
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = if (darkTheme) RoadLogDarkColors else RoadLogLightColors,
    ) {
        CompositionLocalProvider(
            LocalTextStyle provides LocalTextStyle.current.copy(fontFamily = RoadLogFontFamily),
            content = content,
        )
    }
}
