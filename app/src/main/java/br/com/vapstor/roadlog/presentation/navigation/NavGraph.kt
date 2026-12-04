package br.com.vapstor.roadlog.presentation.navigation

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.tween
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import br.com.vapstor.roadlog.presentation.components.ConnectionStatusBar
import br.com.vapstor.roadlog.presentation.components.RoadLogTopAppBar
import br.com.vapstor.roadlog.presentation.home.HomeRoute
import br.com.vapstor.roadlog.presentation.main.MainViewModel
import br.com.vapstor.roadlog.presentation.roadtripdetail.RoadtripDetailRoute
import kotlinx.serialization.Serializable

@Serializable
object HomeDestination

@Serializable
data class RoadtripDetailDestination(
    val roadtripId: String,
)

/**
 * Grafo de navegação do aplicativo.
 * Estrutura o App Shell compartilhado com [RoadLogTopAppBar] e [ConnectionStatusBar] no nível raiz.
 */
@Composable
fun NavGraph(
    modifier: Modifier = Modifier,
    isDarkTheme: Boolean = false,
    onToggleTheme: () -> Unit = {},
    navController: NavHostController = rememberNavController(),
    mainViewModel: MainViewModel = hiltViewModel(),
) {
    val mainUiState by mainViewModel.uiState.collectAsStateWithLifecycle()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val canNavigateBack = navBackStackEntry != null && navController.previousBackStackEntry != null

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            RoadLogTopAppBar(
                isDarkTheme = isDarkTheme,
                onToggleTheme = onToggleTheme,
                canNavigateBack = canNavigateBack,
                onBackClick = { navController.popBackStack() },
            )
        },
        bottomBar = {
            ConnectionStatusBar(
                connectionStatus = mainUiState.connectionStatus,
                hasPendingSync = mainUiState.hasPendingSync,
            )
        },
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = HomeDestination,
            modifier = Modifier.padding(innerPadding),
        ) {
            composable<HomeDestination>(
                exitTransition = { slideOutHorizontally(animationSpec = tween(200)) { -it } },
                popEnterTransition = { slideInHorizontally(animationSpec = tween(200)) { -it } },
            ) {
                HomeRoute(
                    onRoadtripClick = { roadtripId ->
                        navController.navigate(RoadtripDetailDestination(roadtripId = roadtripId))
                    },
                )
            }

            composable<RoadtripDetailDestination>(
                enterTransition = { slideInHorizontally(animationSpec = tween(200)) { fullWidth -> fullWidth } },
                exitTransition = { slideOutHorizontally(animationSpec = tween(200)) { fullWidth -> fullWidth } },
                popEnterTransition = { slideInHorizontally(animationSpec = tween(200)) { -it } },
                popExitTransition = { slideOutHorizontally(animationSpec = tween(200)) { it } },
            ) {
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
}
