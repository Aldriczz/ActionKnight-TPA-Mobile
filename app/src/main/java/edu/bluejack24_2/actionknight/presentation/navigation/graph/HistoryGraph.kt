package edu.bluejack24_2.actionknight.presentation.navigation.graph

import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import androidx.navigation.navigation
import edu.bluejack24_2.actionknight.presentation.ui.history.HistoryScreen
import kotlinx.serialization.Serializable

@Serializable object HistoryGraph

@Serializable object History

fun NavGraphBuilder.historyGraph(
    navController: NavHostController,
    navigateToActivity: (uid: String) -> Unit
) {
    navigation<HistoryGraph>(startDestination = History) {
        composable<History> {
            HistoryScreen(
                onNavigateToActivity = navigateToActivity
            )
        }
    }
}