package edu.bluejack24_2.actionknight.presentation.component.activity

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import edu.bluejack24_2.actionknight.data.dto.ActivityMemberDTO
import edu.bluejack24_2.actionknight.data.model.Activity
import edu.bluejack24_2.actionknight.data.model.ActivityGroup
import edu.bluejack24_2.actionknight.data.model.User
import java.util.Date
import kotlin.math.ceil

@Composable
fun GroupsTabContent(
    activity: Activity,
    activityId: String,
    currentUser: User,
    activityMembers: List<ActivityMemberDTO>,
    groupNumber: Int,
    activityGroups: List<ActivityGroup> = emptyList(),
    onJoinClick: (groupNumber: Int) -> Unit,
    onLeaveClick: (groupNumber: Int) -> Unit,
    onSubmitReportClick: (groupNumber: Int) -> Unit = {},
    onDownloadReportClick: (reportUrl: String) -> Unit = {},
    onAcceptReportClick: (groupNumber: Int) -> Unit = {},
    onNavigateToChat: (chatId: String) -> Unit = {}
) {
    val totalGroups = if (activity.maxGroup > 0) {
        ceil(activity.maxMember.toFloat() / activity.maxGroup).toInt()
    } else {
        1 // Default to 1 group if maxGroup is 0
    }
    val isCreator = activity.creatorId == currentUser.userId
    val isAfterStartDate = Date().after(activity.startDatetime.toDate())
    
    // Check if user is already in ANY group for this activity (excluding default group 0)
    val userCurrentGroup = activityMembers.find { 
        it.userId == currentUser.userId && it.groupNumber != null && it.groupNumber!! > 0 
    }
    val isUserAlreadyInAGroup = userCurrentGroup != null

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp)
    ) {
        Spacer(Modifier.height(20.dp))

        Text(
            text = "Activity Groups",
            fontWeight = FontWeight.Bold,
            fontSize = 20.sp,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        if(groupNumber == 0){
            repeat(totalGroups) { index ->
                val number = index + 1
                val activityGroup = activityGroups.find { it.groupNumber == number }
                val hasReport = !activityGroup?.reportUrl.isNullOrEmpty()
                val groupMembers = activityMembers.filter { it.groupNumber == number }
                
                // Check if current user is a member of this specific group
                val isUserMemberOfThisGroup = groupMembers.any { it.userId == currentUser.userId }
                
                // User can only join if they're not already in any group, or if they're already in this specific group
                val canJoinThisGroup = !isUserAlreadyInAGroup || isUserMemberOfThisGroup

                GroupCard(
                    groupName = "Group $number",
                    members = groupMembers,
                    isCreator = isCreator,
                    isMember = isUserMemberOfThisGroup,
                    canJoin = canJoinThisGroup,
                    maxGroup = activity.maxGroup,
                    isAfterStartDate = isAfterStartDate,
                    hasReport = hasReport,
                    reportUrl = activityGroup?.reportUrl ?: "",
                    onJoinClick = { onJoinClick(number) },
                    onLeaveClick = {onLeaveClick(number)},
                    onSubmitReportClick = { onSubmitReportClick(number) },
                    onDownloadReportClick = { onDownloadReportClick(activityGroup?.reportUrl ?: "") },
                    onAcceptReportClick = { onAcceptReportClick(number) },
                    onChatClick = { 
                        val chatId = "${activityId}-${String.format("%02d", number)}"
                        onNavigateToChat(chatId)
                    }
                )
                Spacer(Modifier.height(12.dp))
            }
        } else {
            val activityGroup = activityGroups.find { it.groupNumber == groupNumber }
            val hasReport = !activityGroup?.reportUrl.isNullOrEmpty()
            val groupMembers = activityMembers.filter { it.groupNumber == groupNumber }

            GroupCard(
                groupName = "Group $groupNumber",
                members = groupMembers,
                isCreator = isCreator,
                isMember = true,
                canJoin = true, // User is already in this group
                maxGroup = activity.maxGroup,
                isAfterStartDate = isAfterStartDate,
                hasReport = hasReport,
                reportUrl = activityGroup?.reportUrl ?: "",
                onJoinClick = { onJoinClick(groupNumber) },
                onLeaveClick = {onLeaveClick(groupNumber)},
                onSubmitReportClick = { onSubmitReportClick(groupNumber) },
                onDownloadReportClick = { onDownloadReportClick(activityGroup?.reportUrl ?: "") },
                onAcceptReportClick = { onAcceptReportClick(groupNumber) },
                onChatClick = { 
                    val chatId = "${activityId}-${String.format("%02d", groupNumber)}"
                    onNavigateToChat(chatId)
                }
            )
        }

        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun GroupCard(
    groupName: String,
    maxGroup: Int,
    isMember: Boolean,
    canJoin: Boolean,
    members: List<ActivityMemberDTO>,
    isCreator: Boolean,
    isAfterStartDate: Boolean,
    hasReport: Boolean,
    reportUrl: String,
    onJoinClick: () -> Unit,
    onLeaveClick: () -> Unit,
    onSubmitReportClick: () -> Unit,
    onDownloadReportClick: () -> Unit,
    onAcceptReportClick: () -> Unit,
    onChatClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Text(
                text = groupName,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(Modifier.height(12.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                members.forEach { member ->
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.surfaceVariant),
                        contentAlignment = Alignment.Center
                    ) {
                        AsyncImage(
                            model = member.user!!.profilePicture,
                            contentDescription = "Profile picture",
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(CircleShape),
                            contentScale = ContentScale.Crop,
                        )
                    }
                }
                repeat(maxGroup - members.size) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.surfaceVariant),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "✕",
                            color = MaterialTheme.colorScheme.error,
                            fontSize = 16.sp
                        )
                    }
                }
            }

            Spacer(Modifier.height(16.dp))

            if(isMember){
                Button(
                    onClick = onChatClick,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(
                        imageVector = Icons.Default.Email,
                        contentDescription = "Chat",
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "Group Messages",
                        fontWeight = FontWeight.Medium,
                        fontSize = 14.sp
                    )
                }
                
                Spacer(Modifier.height(8.dp))
            }

            if (isCreator) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = onDownloadReportClick,
                        enabled = hasReport,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.secondaryContainer,
                            contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                            disabledContainerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.3f),
                            disabledContentColor = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.3f)
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = "Download",
                            fontWeight = FontWeight.Medium,
                            fontSize = 12.sp
                        )
                    }

                    Button(
                        onClick = onAcceptReportClick,
                        enabled = hasReport,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                            contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
                            disabledContainerColor = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.3f),
                            disabledContentColor = MaterialTheme.colorScheme.onTertiaryContainer.copy(alpha = 0.3f)
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = "Accept",
                            fontWeight = FontWeight.Medium,
                            fontSize = 12.sp
                        )
                    }
                }
            } else {
                if (isMember) {
                    // Show Leave button for members
                    Button(
                        onClick = if (isAfterStartDate) onSubmitReportClick else onLeaveClick,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isAfterStartDate)
                                MaterialTheme.colorScheme.tertiaryContainer
                            else
                                MaterialTheme.colorScheme.errorContainer,
                            contentColor = if (isAfterStartDate)
                                MaterialTheme.colorScheme.onTertiaryContainer
                            else
                                MaterialTheme.colorScheme.onErrorContainer
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = if (isAfterStartDate) "Submit Report" else "Leave Group",
                            fontWeight = FontWeight.Medium,
                            fontSize = 14.sp
                        )
                    }
                } else {
                    // Show Join button for non-members (only if they can join and group is not full)
                    val isGroupFull = members.size >= maxGroup
                    val canActuallyJoin = canJoin && !isGroupFull
                    
                    Button(
                        onClick = onJoinClick,
                        enabled = canActuallyJoin,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                            contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                            disabledContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                            disabledContentColor = MaterialTheme.colorScheme.onSurfaceVariant
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = when {
                                isGroupFull -> "Group Full"
                                !canJoin -> "Already in a Group"
                                else -> "Join Group"
                            },
                            fontWeight = FontWeight.Medium,
                            fontSize = 14.sp
                        )
                    }
                }
            }
        }
    }
}