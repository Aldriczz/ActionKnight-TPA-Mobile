package edu.bluejack24_2.actionknight.presentation.main

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.google.firebase.auth.FirebaseAuth
import edu.bluejack24_2.actionknight.data.model.Activity
import edu.bluejack24_2.actionknight.presentation.component.ActivityList
import edu.bluejack24_2.actionknight.presentation.viewmodel.ActivityState
import edu.bluejack24_2.actionknight.presentation.viewmodel.ActivityViewModel
import edu.bluejack24_2.actionknight.ui.theme.ActionKnightTheme

@Composable
fun MainScreen(
    activityList: List<Activity>,
    activityState: ActivityState,
    onLogout: () -> Unit,
    modifier: Modifier = Modifier
) {
    val user = FirebaseAuth.getInstance().currentUser
    val userEmail = user?.email ?: "Guest"

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFEFF6FF)),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(24.dp)
        ) {
            Text(
                text = "Welcome to Action Knight!",
                style = MaterialTheme.typography.headlineMedium,
                color = Color(0xFF1976D2)
            )
            
            Spacer(Modifier.height(16.dp))
            
            Text(
                text = "Hello, $userEmail",
                style = MaterialTheme.typography.bodyLarge
            )
            
            Spacer(Modifier.height(32.dp))
            
            Button(
                onClick = onLogout,
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFFFF5722)
                )
            ) {
                Text("Logout", color = Color.White)
            }
        }
        if (activityState.isLoading) {
            CircularProgressIndicator()
        } else if (activityState.errorMessage != null) {
            Text("Error: ${activityState.errorMessage}", color = Color.Red)
        } else {
            ActivityList(activities = activityList)
        }
    }
}

@Preview(showBackground = true)
@Composable
fun MainScreenPreview() {
    ActionKnightTheme {
        MainScreen(
            activityList = emptyList(),
            activityState = ActivityState(),
            onLogout = { },
        )
    }
}