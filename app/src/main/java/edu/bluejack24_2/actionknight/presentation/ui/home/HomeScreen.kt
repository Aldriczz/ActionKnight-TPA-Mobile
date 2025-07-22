package edu.bluejack24_2.actionknight.presentation.ui.home

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import edu.bluejack24_2.actionknight.presentation.component.ActivityListCard
import edu.bluejack24_2.actionknight.presentation.component.HomeHeaderSection
import edu.bluejack24_2.actionknight.presentation.ui.activity.ActivityViewModel
import edu.bluejack24_2.actionknight.ui.theme.ActionKnightTheme

@Composable
fun HomeScreen(
    onNavigateToAuth: () -> Unit,
    onNavigateToActivity: (activityId: String) -> Unit,
    onProfileClick: () -> Unit,
    onNotificationClick: () -> Unit
) {
    val homeViewModel: HomeViewModel = hiltViewModel()
    val user by homeViewModel.user.collectAsState()

    val activityViewModel: ActivityViewModel = hiltViewModel()
    val activityList by homeViewModel.activities.collectAsState()
    val activityState by homeViewModel.getActivitiesState.collectAsState()

    LaunchedEffect(Unit) {
        homeViewModel.getCurrentUserInfo()
        homeViewModel.getActivities()
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets.systemBars
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            verticalArrangement = Arrangement.spacedBy(0.dp)
        ) {
            item {
                HomeHeaderSection(
                    name = user?.username ?: "Guest",
                    imageUrl = user?.profilePicture ?: "",
                    onLogout = {
                        homeViewModel.signOut()
                        onNavigateToAuth()
                    },
                    onProfileClick,
                    onNotificationClick
                )
            }

            item {
                Spacer(modifier = Modifier.height(24.dp))
            }

            item {
                Column(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Upcoming Activities",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.padding(bottom = 16.dp)
                    )

                    ActivityListCard(
                        activities = activityList,
                        activityState = activityState,
                        onNavigateToActivity = onNavigateToActivity,
                        activityViewModel = activityViewModel,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun MainScreenPreview() {
    ActionKnightTheme {
        HomeScreen(
            onNavigateToAuth = {},
            onNavigateToActivity = ({ uid -> {}}),
            onProfileClick = {},
            onNotificationClick = {}
        )
    }
}