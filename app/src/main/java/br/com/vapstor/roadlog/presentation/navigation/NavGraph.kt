package br.com.vapstor.roadlog.presentation.navigation

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.tween
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import br.com.vapstor.roadlog.presentation.home.HomeRoute
import br.com.vapstor.roadlog.presentation.roadtripdetail.RoadtripDetailRoute
import kotlinx.serialization.Serializable

@Serializable
object HomeDestination

@Serializable
data class RoadtripDetailDestination(
    val roadtripId: String,
)

@Composable
fun NavGraph(
    isDarkTheme: Boolean = false,
    onToggleTheme: () -> Unit = {},
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController(),
) {
    NavHost(
        navController = navController,
        startDestination = HomeDestination,
        modifier = modifier,
    ) {
        composable<HomeDestination>(
            exitTransition = { slideOutHorizontally(animationSpec = tween(220)) { -it } },
            popEnterTransition = { slideInHorizontally(animationSpec = tween(220)) { -it } },
        ) {
            HomeRoute(
                isDarkTheme = isDarkTheme,
                onToggleTheme = onToggleTheme,
                onRoadtripClick = { roadtripId ->
                    navController.navigate(RoadtripDetailDestination(roadtripId = roadtripId))
                },
            )
        }

        composable<RoadtripDetailDestination>(
            enterTransition = { slideInHorizontally(animationSpec = tween(220)) { fullWidth -> fullWidth } },
            exitTransition = { slideOutHorizontally(animationSpec = tween(220)) { fullWidth -> fullWidth } },
            popEnterTransition = { slideInHorizontally(animationSpec = tween(220)) { -it } },
            popExitTransition = { slideOutHorizontally(animationSpec = tween(220)) { it } },
        ) {
            BackHandler {
                navController.popBackStack()
            }

            RoadtripDetailRoute(
                isDarkTheme = isDarkTheme,
                onToggleTheme = onToggleTheme,
                onBackClick = {
                    navController.popBackStack()
                },
            )
        }
    }
}
