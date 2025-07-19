package edu.bluejack24_2.actionknight.presentation.component

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.runtime.getValue
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.compose.currentBackStackEntryAsState
import edu.bluejack24_2.actionknight.presentation.navigation.graph.CalendarGraph
import edu.bluejack24_2.actionknight.presentation.navigation.graph.CreateActivityGraph
import edu.bluejack24_2.actionknight.presentation.navigation.graph.HistoryGraph
import edu.bluejack24_2.actionknight.presentation.navigation.graph.HomeGraph
import edu.bluejack24_2.actionknight.presentation.navigation.graph.ProfileGraph

data class BottomNavItem(
    val route: Any,
    val icon: @Composable () -> Unit,
)

@Composable
fun BottomNavigationBar(
    navController: NavController,
) {
    val navDestinations = listOf<BottomNavItem>(
        BottomNavItem(
            route = HistoryGraph,
            icon =  { Icon(Icons.Default.Info, contentDescription = "History") },
        ),
        BottomNavItem(
            route = CreateActivityGraph,
            icon =  { Icon(Icons.Default.Home, contentDescription = "Add") },
        ),
        BottomNavItem(
            route = HomeGraph,
            icon =  { Icon(Icons.Default.Home, contentDescription = "Home") },
        ),
        BottomNavItem(
            route = CalendarGraph,
            icon = { Icon(Icons.Default.DateRange, contentDescription = "Calendar") },
        ),
        BottomNavItem(
            route = ProfileGraph,
            icon = { Icon(Icons.Default.AccountCircle, contentDescription = "Profile") },
        )
    )

    NavigationBar(containerColor = Color.White, modifier = Modifier.height(76.dp).fillMaxWidth()) {
        val entry by navController.currentBackStackEntryAsState()
        val currentDestination = entry?.destination
        navDestinations.forEach { destination ->
            val isCurrentDestination = currentDestination?.hierarchy?.any {
                it.hasRoute(destination.route::class)
            } == true
            NavigationBarItem(
                modifier = Modifier.height(24.dp).fillMaxWidth(),
                selected = isCurrentDestination,
                onClick = {
                    println("Destination: ${destination.route}, Current: ${currentDestination?.route}")
                    if(!isCurrentDestination){
                        if(!navController.popBackStack(route = destination.route, inclusive = false)){
                            navController.navigate(destination.route) {
                                popUpTo(destination.route::class) {
                                    inclusive = false
                                }
                            }
                        }
                    }
                },
                icon = {
                    destination.icon()
                },
            )
        }
    }
}
