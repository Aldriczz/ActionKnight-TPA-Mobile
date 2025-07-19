package edu.bluejack24_2.actionknight.presentation.component

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import edu.bluejack24_2.actionknight.data.model.Activity
import edu.bluejack24_2.actionknight.presentation.ui.activity.ActivityViewModel
import edu.bluejack24_2.actionknight.presentation.ui.state.UIState


@Composable
fun ActivityListCard(
    activities: List<Activity>,
    activityState: UIState,
    modifier: Modifier = Modifier,
    onNavigateToActivity : (activityId : String) -> Unit,
    activityViewModel : ActivityViewModel
) {
    when {
        activityState.isLoading -> {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        }
        activityState.errorMessage != null -> {
            Text(
                text = "Error: ${activityState.errorMessage}",
                color = Color.Red,
                modifier = Modifier.padding(16.dp)
            )
        }
        else -> {
            LazyColumn (
                modifier = modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp)
            ) {
                items(activities) { activity ->
                    ActivityCard(activity, onNavigateToActivity, activityViewModel)
                }
            }
        }
    }
}
