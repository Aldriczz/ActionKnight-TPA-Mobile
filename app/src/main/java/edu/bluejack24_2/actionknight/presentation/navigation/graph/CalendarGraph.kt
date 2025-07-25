package edu.bluejack24_2.actionknight.presentation.navigation.graph

import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import androidx.navigation.navigation
import edu.bluejack24_2.actionknight.presentation.ui.calendar.CalendarScreen
import kotlinx.serialization.Serializable

@Serializable object CalendarGraph
@Serializable object Calendar

fun NavGraphBuilder.calendarGraph(
    navController: NavHostController,
    navigateToActivity: (uid: String) -> Unit
) {
    navigation<CalendarGraph>(startDestination = Calendar) {
        composable<Calendar> {
            CalendarScreen(
                onNavigateToActivity = navigateToActivity
            )
        }
    }
}