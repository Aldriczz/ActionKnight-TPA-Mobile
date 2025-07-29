package edu.bluejack24_2.actionknight.presentation.component

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Create
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import edu.bluejack24_2.actionknight.data.model.User
import kotlin.text.ifEmpty

@Composable
fun UserCard(
    user: User,
    isCreator: Boolean = false,
    isCurrentUser: Boolean = false,
    showKickButton: Boolean = false,
    modifier: Modifier = Modifier,
    onUserClick: (String) -> Unit = {},
    onKickUser: (String) -> Unit = {}
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable { onUserClick(user.userId) },
        colors = CardDefaults.cardColors(
            containerColor = when {
                isCreator -> MaterialTheme.colorScheme.tertiaryContainer
                isCurrentUser -> MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)
                else -> MaterialTheme.colorScheme.surface
            }
        ),
        shape = RoundedCornerShape(16.dp),
        border = if (isCurrentUser) {
            androidx.compose.foundation.BorderStroke(2.dp, MaterialTheme.colorScheme.primary)
        } else null,
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AsyncImage(
                model = ImageRequest.Builder(LocalContext.current)
                    .data(user.profilePicture.ifEmpty { "https://via.placeholder.com/50" })
                    .crossfade(true)
                    .build(),
                contentDescription = "Profile Picture",
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape),
                contentScale = ContentScale.Crop
            )

            Spacer(modifier = Modifier.width(16.dp))

            Column(
                modifier = Modifier.weight(1f)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = user.username.ifEmpty { "Unknown User" },
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = if (isCurrentUser) FontWeight.Bold else FontWeight.SemiBold,
                        fontSize = 16.sp,
                        color = when {
                            isCreator -> MaterialTheme.colorScheme.onTertiaryContainer
                            isCurrentUser -> MaterialTheme.colorScheme.primary
                            else -> MaterialTheme.colorScheme.onSurface
                        }
                    )

                    if (isCreator) {
                        Spacer(modifier = Modifier.width(8.dp))
                        Icon(
                            Icons.Default.Create,
                            contentDescription = "Creator",
                            tint = MaterialTheme.colorScheme.tertiary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                user.email?.let { email ->
                    Text(
                        text = email,
                        fontSize = 14.sp,
                        color = when {
                            isCreator -> MaterialTheme.colorScheme.onTertiaryContainer.copy(alpha = 0.7f)
                            isCurrentUser -> MaterialTheme.colorScheme.primary.copy(alpha = 0.7f)
                            else -> MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                        }
                    )
                }

                if (isCreator) {
                    Text(
                        text = "Activity Creator",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.tertiary
                    )
                }
            }

            if (showKickButton) {
                val isKickDisabled = isCreator || isCurrentUser

                    IconButton(
                        onClick = {
                            if (!isKickDisabled) {
                                onKickUser(user.userId)
                            }
                        },
                        enabled = !isKickDisabled,
                        modifier = Modifier
                            .size(40.dp)
                            .background(
                                if (isKickDisabled)
                                    MaterialTheme.colorScheme.surfaceVariant
                                else
                                    MaterialTheme.colorScheme.errorContainer,
                                CircleShape
                            )
                    ) {
                        Icon(
                            Icons.Default.Close,
                            contentDescription = if (isKickDisabled) "Cannot kick this user" else "Kick User",
                            tint = if (isKickDisabled)
                                MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                            else
                                MaterialTheme.colorScheme.onErrorContainer,
                            modifier = Modifier.size(20.dp)
                        )
                    }
            }

        }
    }
}
