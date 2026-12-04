package br.com.vapstor.roadlog.presentation.main

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.core.content.edit
import androidx.core.view.WindowCompat
import br.com.vapstor.roadlog.presentation.RoadLogSplashScreen
import br.com.vapstor.roadlog.presentation.navigation.NavGraph
import br.com.vapstor.roadlog.presentation.theme.RoadLogTheme
import br.com.vapstor.roadlog.util.Constants
import dagger.hilt.android.AndroidEntryPoint

/**
 * Activity principal do RoadLog.
 * Configura suporte edge-to-edge, persistência de preferência de tema e Splash Screen.
 */
@AndroidEntryPoint
class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()
        setContent {
            val preferences = getSharedPreferences(Constants.THEME_PREFERENCES, MODE_PRIVATE)
            var darkThemeOverride by rememberSaveable {
                mutableStateOf(
                    if (preferences.contains(Constants.THEME_DARK_KEY)) {
                        preferences.getBoolean(Constants.THEME_DARK_KEY, false)
                    } else {
                        null
                    },
                )
            }
            val isDarkTheme = darkThemeOverride ?: isSystemInDarkTheme()
            var isSplashVisible by rememberSaveable { mutableStateOf(true) }

            SideEffect {
                val insetsController = WindowCompat.getInsetsController(window, window.decorView)
                insetsController.isAppearanceLightStatusBars = false
                insetsController.isAppearanceLightNavigationBars = !isDarkTheme
            }

            RoadLogTheme(darkTheme = isDarkTheme) {
                if (isSplashVisible) {
                    RoadLogSplashScreen(onFinished = { isSplashVisible = false })
                } else {
                    NavGraph(
                        isDarkTheme = isDarkTheme,
                        onToggleTheme = {
                            val nextTheme = !isDarkTheme
                            darkThemeOverride = nextTheme
                            preferences
                                .edit {
                                    putBoolean(Constants.THEME_DARK_KEY, nextTheme)
                                }
                        },
                    )
                }
            }
        }
    }
}
