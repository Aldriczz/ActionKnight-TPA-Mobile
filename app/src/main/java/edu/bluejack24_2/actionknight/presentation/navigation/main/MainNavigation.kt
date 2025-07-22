package edu.bluejack24_2.actionknight.presentation.navigation.main

import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import androidx.navigation.navigation
import androidx.navigation.toRoute
import edu.bluejack24_2.actionknight.presentation.navigation.graph.HomeGraph
import edu.bluejack24_2.actionknight.presentation.navigation.graph.ProfileGraph
import edu.bluejack24_2.actionknight.presentation.navigation.graph.calendarGraph
import edu.bluejack24_2.actionknight.presentation.navigation.graph.createActivityGraph
import edu.bluejack24_2.actionknight.presentation.navigation.graph.historyGraph
import edu.bluejack24_2.actionknight.presentation.navigation.graph.homeGraph
import edu.bluejack24_2.actionknight.presentation.navigation.graph.profileGraph
import edu.bluejack24_2.actionknight.presentation.ui.activity.ActivityScreen
import edu.bluejack24_2.actionknight.presentation.ui.chat.chat_list.ChatListScreen
import edu.bluejack24_2.actionknight.presentation.ui.chat.chat_page.ChatPageScreen
import kotlinx.serialization.Serializable

@Serializable object MainAppGraph

@Serializable data class ActivityRoute(val uid: String)
@Serializable object ChatListRoute
@Serializable data class ChatPageRoute(val uid: String)

fun NavGraphBuilder.mainAppGraph(navController: NavHostController,
                                 navigateToAuth: () -> Unit) {
    navigation<MainAppGraph>(startDestination = HomeGraph) {
        homeGraph(
            navController,
            navigateToAuth,
            navigateToActivity = { uid ->
                navController.navigate(ActivityRoute(uid))
            },
            navigateToProfile = {
                navController.navigate(ProfileGraph)
            }
            )
        createActivityGraph(navController)
        profileGraph(navController)
        calendarGraph(navController)
        historyGraph(navController)
        composable<ActivityRoute>{ entry ->
            val route = entry.toRoute<ActivityRoute>()
            ActivityScreen(route.uid,
                onNavigateToHome = {navController.navigate(HomeGraph)}
            )
        }
        composable<ChatListRoute> {
            ChatListScreen()
        }
        composable<ChatPageRoute>{ entry ->
            val route = entry.toRoute<ChatPageRoute>()
            ChatPageScreen(route.uid)
        }
    }
}