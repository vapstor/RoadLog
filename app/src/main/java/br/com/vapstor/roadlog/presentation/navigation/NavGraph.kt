package br.com.vapstor.roadlog.presentation.navigation

import androidx.activity.compose.BackHandler
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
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
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController(),
) {
    NavHost(
        navController = navController,
        startDestination = HomeDestination,
        modifier = modifier,
    ) {
        composable<HomeDestination>(
            exitTransition = { fadeOut() },
            popEnterTransition = { fadeIn() },
        ) {
            HomeRoute(
                onRoadtripClick = { roadtripId ->
                    navController.navigate(RoadtripDetailDestination(roadtripId = roadtripId))
                },
            )
        }

        composable<RoadtripDetailDestination>(
            enterTransition = { slideInHorizontally { fullWidth -> fullWidth } + fadeIn() },
            exitTransition = { fadeOut() },
            popEnterTransition = { fadeIn() },
            popExitTransition = { fadeOut() },
        )
        {
            BackHandler {
                navController.popBackStack()
            }

            RoadtripDetailRoute(
                onBackClick = {
                    navController.popBackStack()
                },
            )
        }
    }
}
