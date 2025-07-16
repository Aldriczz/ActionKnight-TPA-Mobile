package edu.bluejack24_2.actionknight.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import edu.bluejack24_2.actionknight.presentation.navigation.auth.AuthGraph
import edu.bluejack24_2.actionknight.presentation.navigation.auth.Login
import edu.bluejack24_2.actionknight.presentation.navigation.auth.Splash
import edu.bluejack24_2.actionknight.presentation.navigation.auth.authGraph
import edu.bluejack24_2.actionknight.presentation.navigation.main.MainAppGraph
import edu.bluejack24_2.actionknight.presentation.navigation.main.mainAppGraph
import edu.bluejack24_2.actionknight.presentation.ui.auth.splash.SplashScreen

@Composable
fun AppNavigation(
    navController: NavHostController,
    modifier: Modifier = Modifier,
) {
    NavHost(
        navController = navController,
        startDestination = Splash,
        modifier = modifier
    ) {
        composable<Splash> {
            SplashScreen(
                onNavigateToNext = {
                    navController.navigate(AuthGraph){
                        popUpTo(Splash) { inclusive = true }
                    }
                }
            )
        }
        authGraph(navController, navigateToMain = {
            navController.navigate(MainAppGraph) {
                popUpTo(AuthGraph) { inclusive = true }
            }
        })
        mainAppGraph(navController, navigateToAuth = {
            navController.navigate(AuthGraph){
                popUpTo(MainAppGraph) { inclusive = true }
            }
        })
    }
}