package edu.bluejack24_2.actionknight.presentation.navigation.main

import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import androidx.navigation.navigation
import androidx.navigation.toRoute
import edu.bluejack24_2.actionknight.presentation.navigation.graph.ProfileGraph
import edu.bluejack24_2.actionknight.presentation.navigation.graph.createActivityGraph
import edu.bluejack24_2.actionknight.presentation.navigation.graph.mainGraph
import edu.bluejack24_2.actionknight.presentation.navigation.graph.profileGraph
import edu.bluejack24_2.actionknight.presentation.ui.activity.ActivityScreen
import kotlinx.serialization.Serializable

@Serializable object MainAppGraph

@Serializable data class Activity(val uid: String)

fun NavGraphBuilder.mainAppGraph(navController: NavHostController, navigateToAuth: () -> Unit) {
    navigation<MainAppGraph>(startDestination = ProfileGraph) {
        mainGraph(navController, navigateToAuth, navigateToActivity = { activity ->
            navController.navigate(Activity(activity))
        })
        createActivityGraph(navController)
        profileGraph(navController)
        composable<Activity>{ entry ->
            val activity = entry.toRoute<Activity>()
            ActivityScreen(activity.uid)
        }
    }
}