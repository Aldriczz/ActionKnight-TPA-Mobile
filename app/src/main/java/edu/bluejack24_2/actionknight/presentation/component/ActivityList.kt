package edu.bluejack24_2.actionknight.presentation.component

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import edu.bluejack24_2.actionknight.data.model.Activity


@Composable
fun ActivityList(activities : List<Activity>){
    Column(modifier = Modifier.fillMaxWidth()) {
        activities.map { activity ->
            ActivityItem(activity)
        }
    }
}