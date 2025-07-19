package edu.bluejack24_2.actionknight.presentation.navigation.graph

import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import androidx.navigation.navigation
import edu.bluejack24_2.actionknight.presentation.ui.calendar.CalendarScreen
import kotlinx.serialization.Serializable

@Serializable object AdminGraph
@Serializable object Admin

fun NavGraphBuilder.adminGraph(navController: NavHostController){
    navigation<AdminGraph>(startDestination = Admin) {
        composable<Admin> {
            CalendarScreen()
        }
    }
}