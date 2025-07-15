package edu.bluejack24_2.actionknight.presentation.ui.home

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.google.firebase.auth.FirebaseAuth
import edu.bluejack24_2.actionknight.data.model.Activity
import edu.bluejack24_2.actionknight.presentation.component.ActivityListCard
import edu.bluejack24_2.actionknight.presentation.component.BottomNavigationBar
import edu.bluejack24_2.actionknight.presentation.component.HomeHeaderSection
import edu.bluejack24_2.actionknight.presentation.viewmodel.ActivityState
import edu.bluejack24_2.actionknight.ui.theme.ActionKnightTheme

@Composable
fun HomeScreen(
    activityList: List<Activity>,
    activityState: ActivityState,
    onLogout: () -> Unit,
    modifier: Modifier = Modifier
) {
    val user = FirebaseAuth.getInstance().currentUser
    val userEmail = user?.email ?: "Guest"

    Scaffold(
        bottomBar = {
            BottomNavigationBar()
        },
        containerColor = Color(0xFFEFF6FF),
        contentWindowInsets = WindowInsets(0)
    ) { innerPadding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            HomeHeaderSection(userEmail, "", onLogout)
            Spacer(modifier = Modifier.height(12.dp))
            ActivityListCard(activityList, activityState)
        }
    }
}


@Preview(showBackground = true)
@Composable
fun MainScreenPreview() {
    ActionKnightTheme {
        HomeScreen(
            activityList = emptyList(),
            activityState = ActivityState(),
            onLogout = { },
        )
    }
}