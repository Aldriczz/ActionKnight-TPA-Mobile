package edu.bluejack24_2.actionknight.presentation.component.leaderboard

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import edu.bluejack24_2.actionknight.data.dto.UserDTO
import edu.bluejack24_2.actionknight.data.model.User


@Composable
fun TopThreePodium(
    users: List<UserDTO>,
    modifier: Modifier = Modifier,
    onUserClick: (String) -> Unit = {}
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.Bottom
    ) {
        if (users.size >= 2) {
            PodiumItem(
                user = users[1],
                rank = 2,
                height = 120.dp,
                crownEmoji = "🥈",
                onUserClick = onUserClick
            )
        }

        Spacer(modifier = Modifier.width(16.dp))

        if (users.isNotEmpty()) {
            PodiumItem(
                user = users[0],
                rank = 1,
                height = 160.dp,
                crownEmoji = "👑",
                onUserClick = onUserClick
            )
        }

        Spacer(modifier = Modifier.width(16.dp))

        // 3rd Place
        if (users.size >= 3) {
            PodiumItem(
                user = users[2],
                rank = 3,
                height = 100.dp,
                crownEmoji = "🥉",
                onUserClick = onUserClick
            )
        }
    }
}