package com.example.seriestrack.navigation

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.lifecycle.Lifecycle
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.seriestrack.ui.adaptive.ShowListDetailLayout
import com.example.seriestrack.ui.detail.ShowDetailRoute
import com.example.seriestrack.ui.list.ShowListRoute

/** Largeur (dp) à partir de laquelle liste et fiche s'affichent côte à côte. */
private const val TWO_PANE_MIN_WIDTH_DP = 720
private const val TRANSITION_MS = 350

/**
 * Graphe de navigation : deux destinations typées.
 * Les écrans ne reçoivent que des lambdas (`onShowClick`, `onBack`), jamais le NavController.
 */
@Composable
fun AppNavHost(
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController(),
) {
    NavHost(
        navController = navController,
        startDestination = ShowList,
        modifier = modifier,
        enterTransition = {
            slideIntoContainer(AnimatedContentTransitionScope.SlideDirection.Start, tween(TRANSITION_MS)) +
                fadeIn(tween(TRANSITION_MS))
        },
        exitTransition = {
            slideOutOfContainer(
                AnimatedContentTransitionScope.SlideDirection.Start,
                tween(TRANSITION_MS),
                targetOffset = { fullWidth -> fullWidth / 4 },
            ) + fadeOut(tween(TRANSITION_MS))
        },
        popEnterTransition = {
            slideIntoContainer(
                AnimatedContentTransitionScope.SlideDirection.End,
                tween(TRANSITION_MS),
                initialOffset = { fullWidth -> fullWidth / 4 },
            ) + fadeIn(tween(TRANSITION_MS))
        },
        popExitTransition = {
            slideOutOfContainer(AnimatedContentTransitionScope.SlideDirection.End, tween(TRANSITION_MS)) +
                fadeOut(tween(TRANSITION_MS))
        },
    ) {
        composable<ShowList> { backStackEntry ->
            val isWide = LocalConfiguration.current.screenWidthDp >= TWO_PANE_MIN_WIDTH_DP
            if (isWide) {
                // Tablette / paysage : la fiche s'ouvre à droite de la liste, sans navigation
                ShowListDetailLayout()
            } else {
                ShowListRoute(
                    onShowClick = { permalink ->
                        // Garde-fou contre le double appui pendant l'animation de transition
                        if (backStackEntry.lifecycle.currentState == Lifecycle.State.RESUMED) {
                            navController.navigate(ShowDetail(permalink))
                        }
                    },
                )
            }
        }
        composable<ShowDetail> { backStackEntry ->
            ShowDetailRoute(
                onBack = {
                    // Évite de dépiler deux fois (et d'afficher un écran vide) en cas de double appui
                    if (backStackEntry.lifecycle.currentState == Lifecycle.State.RESUMED) {
                        navController.popBackStack()
                    }
                },
            )
        }
    }
}
