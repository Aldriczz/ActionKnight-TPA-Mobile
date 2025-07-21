package edu.bluejack24_2.actionknight.presentation.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.*
import androidx.compose.runtime.getValue
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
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
    val icon: ImageVector,
    val label: String,
)

@Composable
fun BottomNavigationBar(
    navController: NavController,
) {
    var stackCount by remember { mutableIntStateOf(1) }

    val navDestinations = listOf<BottomNavItem>(
        BottomNavItem(
            route = HomeGraph,
            icon = Icons.Default.Home,
            label = "Home"
        ),
        BottomNavItem(
            route = HistoryGraph,
            icon = Icons.Default.Info,
            label = "History"
        ),
        BottomNavItem(
            route = CreateActivityGraph,
            icon = Icons.Default.Add,
            label = "Create"
        ),
        BottomNavItem(
            route = CalendarGraph,
            icon = Icons.Default.DateRange,
            label = "Calendar"
        ),
        BottomNavItem(
            route = ProfileGraph,
            icon = Icons.Default.AccountCircle,
            label = "Profile"
        )
    )

    // Main container with proper system bar handling
    Column {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(
                    elevation = 8.dp,
                    shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)
                ),
            color = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)
        ) {
            NavigationBar(
                containerColor = Color.Transparent,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(72.dp) // Reduced from 80dp for better fit
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                windowInsets = WindowInsets(0) // Remove default insets
            ) {
                val entry by navController.currentBackStackEntryAsState()
                val currentDestination = entry?.destination

                navDestinations.forEach { destination ->
                    val isCurrentDestination = currentDestination?.hierarchy?.any {
                        it.hasRoute(destination.route::class)
                    } == true

                    NavigationBarItem(
                        modifier = Modifier
                            .clip(RoundedCornerShape(16.dp)),
                        selected = isCurrentDestination,
                        onClick = {
                            if (!isCurrentDestination) {
                                val maxStackSize = 5

                                if (stackCount >= maxStackSize) {
                                    navController.navigate(destination.route) {
                                        popUpTo(HomeGraph) {
                                            saveState = true
                                        }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                    stackCount = 2
                                } else {
                                    navController.navigate(destination.route) {
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                    stackCount++
                                }
                            }
                        },
                        icon = {
                            if (destination.route == CreateActivityGraph) {
                                // Special floating action button style for Create
                                Box(
                                    modifier = Modifier
                                        .size(44.dp) // Slightly reduced size
                                        .clip(CircleShape)
                                        .background(
                                            if (isCurrentDestination)
                                                MaterialTheme.colorScheme.primary
                                            else
                                                MaterialTheme.colorScheme.primary.copy(alpha = 0.8f)
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = destination.icon,
                                        contentDescription = destination.label,
                                        tint = MaterialTheme.colorScheme.onPrimary,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                            } else {
                                Icon(
                                    imageVector = destination.icon,
                                    contentDescription = destination.label,
                                    modifier = Modifier.size(22.dp) // Slightly reduced
                                )
                            }
                        },
                        label = {
                            if (destination.route != CreateActivityGraph) {
                                Text(
                                    text = destination.label,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (isCurrentDestination)
                                        MaterialTheme.colorScheme.primary
                                    else
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = if (destination.route == CreateActivityGraph)
                                Color.Transparent
                            else
                                MaterialTheme.colorScheme.primary,
                            unselectedIconColor = if (destination.route == CreateActivityGraph)
                                Color.Transparent
                            else
                                MaterialTheme.colorScheme.onSurfaceVariant,
                            indicatorColor = if (destination.route == CreateActivityGraph)
                                Color.Transparent
                            else
                                MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)
                        )
                    )
                }
            }
        }

        // Add system navigation bar spacer
        Spacer(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsBottomHeight(WindowInsets.navigationBars)
                .background(MaterialTheme.colorScheme.surface)
        )
    }
}