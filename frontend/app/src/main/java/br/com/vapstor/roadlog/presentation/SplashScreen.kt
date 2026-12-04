package br.com.vapstor.roadlog.presentation

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import br.com.vapstor.roadlog.R
import kotlin.time.Duration.Companion.milliseconds
import kotlinx.coroutines.delay

/**
 * Tela de Splash do aplicativo RoadLog.
 * Exibe o logotipo e o slogan com transição temporizada para a tela principal.
 */
@Composable
fun RoadLogSplashScreen(onFinished: () -> Unit) {
    LaunchedEffect(Unit) {
        delay(1_700.milliseconds)
        onFinished()
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Image(
            painter = painterResource(R.drawable.roadlog_splash_background),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
        )
        Box(
            modifier =
                Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colorStops =
                                arrayOf(
                                    0f to Color(0xB30B2D5B),
                                    0.45f to Color(0x1A0B2D5B),
                                    1f to Color(0xC20B2D5B),
                                ),
                        ),
                    ),
        )
        Column(
            modifier =
                Modifier
                    .align(Alignment.Center)
                    .fillMaxWidth()
                    .padding(horizontal = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Image(
                painter = painterResource(R.drawable.roadlog_logo_horizontal),
                contentDescription = "RoadLog",
                modifier =
                    Modifier
                        .widthIn(max = 360.dp)
                        .fillMaxWidth()
                        .height(104.dp),
            )
            Text(
                text = "Planeje. Viaje. Registre.",
                color = Color.White,
                style = MaterialTheme.typography.titleLarge,
                fontSize = 22.sp,
                fontStyle = FontStyle.Italic,
                fontWeight = FontWeight.Medium,
            )
        }
    }
}
