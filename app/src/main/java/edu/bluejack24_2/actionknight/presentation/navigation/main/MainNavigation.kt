package edu.bluejack24_2.actionknight.presentation.navigation.main

import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import androidx.navigation.navigation
import androidx.navigation.toRoute
import edu.bluejack24_2.actionknight.presentation.navigation.graph.MainGraph
import edu.bluejack24_2.actionknight.presentation.navigation.graph.ProfileGraph
import edu.bluejack24_2.actionknight.presentation.navigation.graph.adminGraph
import edu.bluejack24_2.actionknight.presentation.navigation.graph.calendarGraph
import edu.bluejack24_2.actionknight.presentation.navigation.graph.createActivityGraph
import edu.bluejack24_2.actionknight.presentation.navigation.graph.historyGraph
import edu.bluejack24_2.actionknight.presentation.navigation.graph.mainGraph
import edu.bluejack24_2.actionknight.presentation.navigation.graph.profileGraph
import edu.bluejack24_2.actionknight.presentation.ui.activity.ActivityScreen
import kotlinx.serialization.Serializable

@Serializable object MainAppGraph

@Serializable data class ActivityRoute(val uid: String)

fun NavGraphBuilder.mainAppGraph(navController: NavHostController, navigateToAuth: () -> Unit) {
    navigation<MainAppGraph>(startDestination = MainGraph) {
        mainGraph(navController, navigateToAuth, navigateToActivity = { uid ->
            navController.navigate(ActivityRoute(uid))
        })
        createActivityGraph(navController)
        profileGraph(navController)
        calendarGraph(navController)
        historyGraph(navController)
        adminGraph(navController)
        composable<ActivityRoute>{ entry ->
            val route = entry.toRoute<ActivityRoute>()
            ActivityScreen(route.uid,
                onNavigateToHome = {navController.navigate(MainGraph)}
            )
        }
    }
}