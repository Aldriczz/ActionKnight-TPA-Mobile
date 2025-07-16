package edu.bluejack24_2.actionknight.presentation.navigation.graph

import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import androidx.navigation.navigation
import edu.bluejack24_2.actionknight.presentation.ui.create_activity.CreateActivityScreen
import kotlinx.serialization.Serializable

@Serializable
object CreateActivityGraph

@Serializable object CreateActivity

fun NavGraphBuilder.createActivityGraph(navController: NavHostController){
    navigation<CreateActivityGraph>(startDestination = CreateActivity){
        composable<CreateActivity> {
            CreateActivityScreen(
                onNavigateToHome = {
                    navController.navigate(MainGraph)
                }
            )
        }
    }
}