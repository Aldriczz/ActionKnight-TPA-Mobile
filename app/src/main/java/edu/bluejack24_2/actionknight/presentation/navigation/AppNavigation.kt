package edu.bluejack24_2.actionknight.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import edu.bluejack24_2.actionknight.presentation.navigation.graph.AuthGraph
import edu.bluejack24_2.actionknight.presentation.navigation.graph.MainGraph
import edu.bluejack24_2.actionknight.presentation.navigation.graph.authGraph
import edu.bluejack24_2.actionknight.presentation.ui.create_activity.CreateActivityScreen
import edu.bluejack24_2.actionknight.presentation.ui.main.home.HomeScreen
import kotlinx.serialization.Serializable

// Routes
@Serializable object Home
@Serializable object CreateActivity

@Composable
fun AppNavigation(
    navController: NavHostController,
    modifier: Modifier = Modifier,
) {
    NavHost(
        navController = navController,
        startDestination = AuthGraph,
        modifier = modifier
    ) {
        authGraph(navController, navigateToHome = {
            navController.navigate(MainGraph) {
                popUpTo(AuthGraph) { inclusive = true }
            }
        })
        composable<Home> {
            HomeScreen(
                onNavigateToLogin = {
                    navController.navigate(AuthGraph) {
                        popUpTo(Home) { inclusive = true }
                    }
                }
            )
        }

        composable<CreateActivity> {
            CreateActivityScreen(
                onNavigateToHome = {
                    navController.navigate(Home)
                }
            )
        }
    }
}