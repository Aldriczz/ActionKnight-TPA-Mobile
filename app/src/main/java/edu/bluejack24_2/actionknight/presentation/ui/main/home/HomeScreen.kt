package edu.bluejack24_2.actionknight.presentation.ui.main.home

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.google.firebase.auth.FirebaseAuth
import edu.bluejack24_2.actionknight.data.model.Activity
import edu.bluejack24_2.actionknight.presentation.component.ActivityListCard
import edu.bluejack24_2.actionknight.presentation.component.BottomNavigationBar
import edu.bluejack24_2.actionknight.presentation.component.HomeHeaderSection
import edu.bluejack24_2.actionknight.presentation.ui.state.UIState
import edu.bluejack24_2.actionknight.presentation.ui.main.home.HomeViewModel
import edu.bluejack24_2.actionknight.ui.theme.ActionKnightTheme

@Composable
fun HomeScreen(
    onNavigateToAuth: () -> Unit,
    onNavigateToActivity : (activityId : String) -> Unit
) {
    val user = FirebaseAuth.getInstance().currentUser
    val userEmail = user?.email ?: "Guest"
    val homeViewModel: HomeViewModel = hiltViewModel()
    val activityList by homeViewModel.activities.collectAsState()
    val activityState by homeViewModel.getActivitiesState.collectAsState()
    LaunchedEffect(Unit) {
        homeViewModel.getActivities()
    }
    Scaffold(
        containerColor = Color(0xFFEFF6FF),
        contentWindowInsets = WindowInsets(0)
    ) { innerPadding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            HomeHeaderSection(userEmail, "", {
                homeViewModel.signOut()
                onNavigateToAuth()
            })
            Spacer(modifier = Modifier.height(12.dp))
            ActivityListCard(activityList, activityState, onNavigateToActivity = onNavigateToActivity)
        }
    }
}


@Preview(showBackground = true)
@Composable
fun MainScreenPreview() {
    ActionKnightTheme {
        HomeScreen(
            onNavigateToAuth = {},
            onNavigateToActivity = ({ uid -> {}})
        )
    }
}