package edu.bluejack24_2.actionknight.presentation.navigation.main

import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.navigation
import edu.bluejack24_2.actionknight.presentation.navigation.graph.CreateActivityGraph
import edu.bluejack24_2.actionknight.presentation.navigation.graph.MainGraph
import edu.bluejack24_2.actionknight.presentation.navigation.graph.createActivityGraph
import edu.bluejack24_2.actionknight.presentation.navigation.graph.mainGraph
import kotlinx.serialization.Serializable

@Serializable object MainAppGraph

fun NavGraphBuilder.mainAppGraph(navController: NavHostController, navigateToAuth: () -> Unit) {
    navigation<MainAppGraph>(startDestination = MainGraph) {
        mainGraph(navController, navigateToAuth)
        createActivityGraph(navController)
    }
}