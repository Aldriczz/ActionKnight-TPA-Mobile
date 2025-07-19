package edu.bluejack24_2.actionknight.presentation.component.activity

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import edu.bluejack24_2.actionknight.data.model.User
import edu.bluejack24_2.actionknight.presentation.component.ProfileCard

@Composable
fun MembersTabContent(activityId: String, activityMembers : List<User>) {
    LazyColumn (
        modifier = Modifier
            .fillMaxSize()
            .padding(top = 12.dp)
    ) {
        itemsIndexed (activityMembers) { index, member ->
            ProfileCard(index = index, member = member)
        }
    }
}