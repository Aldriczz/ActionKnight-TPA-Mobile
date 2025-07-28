package edu.bluejack24_2.actionknight.presentation.navigation.main

import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import androidx.navigation.navigation
import androidx.navigation.toRoute
import edu.bluejack24_2.actionknight.presentation.navigation.graph.HomeGraph
import edu.bluejack24_2.actionknight.presentation.navigation.graph.OtherProfile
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
@Serializable data class ChatPageRoute(val chatId: String)

fun NavGraphBuilder.mainAppGraph(navController: NavHostController) {
    navigation<MainAppGraph>(startDestination = HomeGraph) {
        homeGraph(
            navController,
            navigateToActivity = { uid ->
                navController.navigate(ActivityRoute(uid))
            },
            navigateToProfile = {
                navController.navigate(ProfileGraph)
            },
            navigateToChat = {
                navController.navigate(ChatListRoute)
            }
            )
        createActivityGraph(navController)
        profileGraph(navController)
        calendarGraph(navController = navController, navigateToActivity = { activityId ->
            navController.navigate(ActivityRoute(activityId))
        })
        historyGraph(
            navController = navController,
            navigateToActivity = { uid ->
                navController.navigate(ActivityRoute(uid))
            }
        )

        composable<ActivityRoute>{ entry ->
            val route = entry.toRoute<ActivityRoute>()
            ActivityScreen(route.uid,
                onNavigateToHome = {navController.navigate(HomeGraph)},
                onNavigateToChat = { chatId ->
                    navController.navigate(ChatPageRoute(chatId))
                },
                onNavigateToProfile = { userId ->
                    navController.navigate(OtherProfile(userId))
                }
            )
        }
        composable<ChatListRoute> {
            ChatListScreen(navigateToChat = { chatId ->
                navController.navigate(ChatPageRoute(chatId))
            },
                navigateToHome = {navController.navigate(HomeGraph)})
        }
        composable<ChatPageRoute>{ entry ->
            val route = entry.toRoute<ChatPageRoute>()
            ChatPageScreen(chatId = route.chatId, onNavigateToChatList = {navController.popBackStack()})
        }
    }
}