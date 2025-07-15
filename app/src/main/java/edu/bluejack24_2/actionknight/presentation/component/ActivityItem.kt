package edu.bluejack24_2.actionknight.presentation.component

import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import edu.bluejack24_2.actionknight.data.model.Activity

@Composable
fun ActivityItem(activity : Activity){
    Text(activity.name)
}