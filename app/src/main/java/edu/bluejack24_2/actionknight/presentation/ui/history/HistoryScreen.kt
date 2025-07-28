package edu.bluejack24_2.actionknight.presentation.ui.history

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material.TopAppBar
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import edu.bluejack24_2.actionknight.presentation.component.ActivityListCard
import edu.bluejack24_2.actionknight.presentation.ui.activity.ActivityViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistoryScreen(
    onNavigateToActivity: (activityId: String) -> Unit
) {
    val historyViewModel: HistoryViewModel = hiltViewModel()
    val activityViewModel: ActivityViewModel = hiltViewModel()
    
    val allCompletedActivities by historyViewModel.allCompletedActivities.collectAsState()
    val joinedCompletedActivities by historyViewModel.joinedCompletedActivities.collectAsState()
    val activityState by historyViewModel.getActivitiesState.collectAsState()

    val pagerState = rememberPagerState(pageCount = { 2 })
    val coroutineScope = rememberCoroutineScope()
    val tabTitles = listOf("All Completed", "My Completed")

    LaunchedEffect(Unit) {
        historyViewModel.getCurrentUserInfo()
        historyViewModel.getCompletedActivities()
    }

    DisposableEffect(Unit) {
        onDispose {
            historyViewModel.clearState()
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets.systemBars,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "History",
                        style = MaterialTheme.typography.headlineMedium
                    )
                },
                actions = {
                    IconButton(
                        onClick = {
                            historyViewModel.getCompletedActivities()
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Refresh"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            verticalArrangement = Arrangement.spacedBy(0.dp)
        ) {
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
                                        style = MaterialTheme.typography.titleMedium
                                    )
                                }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                    
                    HorizontalPager(
                        state = pagerState,
                        modifier = Modifier.fillMaxWidth()
                    ) { page ->
                        when (page) {
                            0 -> {
                                ActivityListCard(
                                    activities = allCompletedActivities,
                                    activityState = activityState,
                                    onNavigateToActivity = onNavigateToActivity,
                                    activityViewModel = activityViewModel,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 0.dp),
                                    isCalendarView = false
                                )
                            }
                            1 -> {
                                ActivityListCard(
                                    activities = joinedCompletedActivities,
                                    activityState = activityState,
                                    onNavigateToActivity = onNavigateToActivity,
                                    activityViewModel = activityViewModel,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 0.dp),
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