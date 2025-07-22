package edu.bluejack24_2.actionknight.presentation.navigation.graph

import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import androidx.navigation.navigation
import edu.bluejack24_2.actionknight.presentation.navigation.auth.Login
import edu.bluejack24_2.actionknight.presentation.navigation.auth.Register
import edu.bluejack24_2.actionknight.presentation.ui.home.HomeScreen
import edu.bluejack24_2.actionknight.presentation.ui.home.notification.NotificationScreen
import kotlinx.serialization.Serializable

@Serializable
object HomeGraph

@Serializable object Home
@Serializable object Notification

fun NavGraphBuilder.homeGraph(navController: NavHostController,
                              navigateToAuth: () -> Unit,
                              navigateToActivity: (uid: String) -> Unit,
                              navigateToProfile: () -> Unit){
    navigation<HomeGraph>(startDestination = Home){
        composable<Home> {
            HomeScreen(
                onNavigateToAuth = navigateToAuth,
                onNavigateToActivity = navigateToActivity,
                onProfileClick = navigateToProfile,
                onNotificationClick = {
                    navController.navigate(Notification)
                }
            )
        }
        composable<Notification> {
            NotificationScreen()
        }
    }
}