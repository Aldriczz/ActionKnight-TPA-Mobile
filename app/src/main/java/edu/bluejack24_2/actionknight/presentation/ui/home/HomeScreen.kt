package edu.bluejack24_2.actionknight.presentation.ui.home

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import edu.bluejack24_2.actionknight.presentation.component.ActivityListCard
import edu.bluejack24_2.actionknight.presentation.component.HomeHeaderSection
import edu.bluejack24_2.actionknight.presentation.ui.activity.ActivityViewModel
import edu.bluejack24_2.actionknight.presentation.ui.components.NotificationPermissionCard
import edu.bluejack24_2.actionknight.ui.theme.ActionKnightTheme
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.launch

@Composable
fun HomeScreen(
    onNavigateToActivity: (activityId: String) -> Unit,
    onProfileClick: () -> Unit,
    onNotificationClick: () -> Unit,
    onChatClick : () -> Unit
) {
    val homeViewModel: HomeViewModel = hiltViewModel()
    val user by homeViewModel.user.collectAsState()
    val searchQuery by homeViewModel.searchQuery.collectAsState()
    val context = LocalContext.current

    val activityViewModel: ActivityViewModel = hiltViewModel()
    val upcomingActivities by homeViewModel.upcomingActivities.collectAsState()
    val ongoingActivities by homeViewModel.ongoingActivities.collectAsState()
    val joinedActivities by homeViewModel.joinedActivities.collectAsState()
    val pendingActivities by homeViewModel.pendingActivities.collectAsState()
    val completedActivities by homeViewModel.joinedActivities.collectAsState()
    val activityState by homeViewModel.getActivitiesState.collectAsState()

    val pagerState = rememberPagerState (pageCount = { 4 })
    val coroutineScope = rememberCoroutineScope()
    val tabTitles = listOf("Upcoming", "Ongoing", "Joined", "Pending")

    LaunchedEffect(Unit) {
        homeViewModel.getCurrentUserInfo()
        homeViewModel.getActivities()
        homeViewModel.getPendingActivities()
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
                    email = user?.email ?: "guest@gmail.com",
                    name = user?.username ?: "Guest",
                    imageUrl = user?.profilePicture ?: "",
                    onProfileClick = onProfileClick,
                    onNotificationClick = onNotificationClick,
                    onChatClick = onChatClick
                )
            }
            
            item {
                NotificationPermissionCard(
                    onPermissionGranted = {},
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                )
            }
            item {
                Column(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    TabRow(
                        selectedTabIndex = pagerState.currentPage,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        tabTitles.forEachIndexed { index, title ->
                            Tab(
                                selected = pagerState.currentPage == index,
                                onClick = {
                                    coroutineScope.launch {
                                        pagerState.animateScrollToPage(index)
                                    }
                                },
                                text = {
                                    Text(
                                        text = title,
                                        style = MaterialTheme.typography.labelSmall
                                    )
                                }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { homeViewModel.updateSearchQuery(it) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 6.dp),
                        placeholder = { Text("Search activities...", style = MaterialTheme.typography.labelSmall) },
                        shape = RoundedCornerShape(12.dp),
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Search,
                                contentDescription = "Search"
                            )
                        },
                        trailingIcon = {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(
                                    onClick = { homeViewModel.updateSearchQuery("") }
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Clear,
                                        contentDescription = "Clear search"
                                    )
                                }
                            }
                        },
                        singleLine = true
                    )

                    Spacer(modifier = Modifier.height(16.dp))
                    HorizontalPager(
                        state = pagerState,
                        modifier = Modifier.fillMaxWidth()
                    ) { page ->
                        when (page) {
                            0 -> {
                                ActivityListCard(
                                    activities = upcomingActivities,
                                    activityState = activityState,
                                    onNavigateToActivity = onNavigateToActivity,
                                    activityViewModel = activityViewModel,
                                    modifier = Modifier.fillMaxWidth(),
                                    isCalendarView = false
                                )
                            }
                            1 -> {
                                ActivityListCard(
                                    activities = ongoingActivities,
                                    activityState = activityState,
                                    onNavigateToActivity = onNavigateToActivity,
                                    activityViewModel = activityViewModel,
                                    modifier = Modifier.fillMaxWidth(),
                                    isCalendarView = false
                                )
                            }
                            2 -> {
                                ActivityListCard(
                                    activities = joinedActivities,
                                    activityState = activityState,
                                    onNavigateToActivity = onNavigateToActivity,
                                    activityViewModel = activityViewModel,
                                    modifier = Modifier.fillMaxWidth(),
                                    isCalendarView = false
                                )
                            }
                            3 -> {
                                ActivityListCard(
                                    activities = pendingActivities,
                                    activityState = activityState,
                                    onNavigateToActivity = onNavigateToActivity,
                                    activityViewModel = activityViewModel,
                                    modifier = Modifier.fillMaxWidth(),
                                    isCalendarView = false
                                )
                            }
                        }
                    }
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
            onNavigateToActivity = ({ uid -> {}}),
            onProfileClick = {},
            onNotificationClick = {},
            onChatClick = {}
        )
    }
}