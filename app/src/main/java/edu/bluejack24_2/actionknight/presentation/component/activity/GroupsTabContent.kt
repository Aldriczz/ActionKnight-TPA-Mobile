package edu.bluejack24_2.actionknight.presentation.component.activity

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Email
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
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
    activityGroups: List<ActivityGroup>,
    isSubmittingReport: Boolean = false,
    isAcceptingReport: Boolean = false,
    onJoinClick: (groupNumber: Int) -> Unit,
    onLeaveClick: (groupNumber: Int) -> Unit,
    onSubmitReportClick: (groupNumber: Int, pdfUri: Uri, imageUri: Uri) -> Unit,
    onDownloadReportClick: (reportUrl: String) -> Unit,
    onAcceptReportClick: (groupNumber: Int) -> Unit,
    onNavigateToChat: (chatId: String) -> Unit = {}
) {
    val totalGroups = if (activity.maxGroup > 0) {
        ceil(activity.maxMember.toFloat() / activity.maxGroup).toInt()
    } else {
        1
    }
    val isCreator = activity.creatorId == currentUser.userId
    val isAfterStartDate = Date().after(activity.startDatetime.toDate())
    val isAfterEndDate = Date().after(activity.endDatetime.toDate())

    val userCurrentGroup = activityMembers.find {
        it.userId == currentUser.userId && it.groupNumber > 0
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

        if (groupNumber == 0) {
            repeat(totalGroups) { index ->
                val number = index + 1
                val activityGroup = activityGroups.find { it.groupNumber == number }
                val hasReport = !activityGroup?.reportUrl.isNullOrEmpty()
                val isAccepted = activityGroup?.accepted == true
                val groupMembers = activityMembers.filter { it.groupNumber == number }

                val isUserMemberOfThisGroup = groupMembers.any { it.userId == currentUser.userId }

                val canJoinThisGroup = !isUserAlreadyInAGroup || isUserMemberOfThisGroup

                GroupCard(
                    groupName = "Group $number",
                    groupNumber = number,
                    members = groupMembers,
                    isCreator = isCreator,
                    isMember = isUserMemberOfThisGroup,
                    canJoin = canJoinThisGroup,
                    maxGroup = activity.maxGroup,
                    onJoinClick = { onJoinClick(number) },
                    onLeaveClick = { onLeaveClick(number) },
                    isAfterStartDate = isAfterStartDate,
                    isAfterEndDate = isAfterEndDate,
                    hasReport = hasReport,
                    isAccepted = isAccepted,
                    isSubmittingReport = isSubmittingReport,
                    isAcceptingReport = isAcceptingReport,
                    onSubmitReportClick = onSubmitReportClick,
                    onDownloadReportClick = {
                        onDownloadReportClick(
                            activityGroup?.reportUrl ?: ""
                        )
                    },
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
            val isAccepted = activityGroup?.accepted == true
            val groupMembers = activityMembers.filter { it.groupNumber == groupNumber }

            GroupCard(
                groupName = "Group $groupNumber",
                groupNumber = groupNumber,
                members = groupMembers,
                isCreator = isCreator,
                isMember = true,
                canJoin = true,
                maxGroup = activity.maxGroup,
                isAfterStartDate = isAfterStartDate,
                isAfterEndDate = isAfterEndDate,
                hasReport = hasReport,
                isAccepted = isAccepted,
                isSubmittingReport = isSubmittingReport,
                isAcceptingReport = isAcceptingReport,
                onJoinClick = { onJoinClick(groupNumber) },
                onLeaveClick = { onLeaveClick(groupNumber) },
                onSubmitReportClick = onSubmitReportClick,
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
    groupNumber: Int,
    maxGroup: Int,
    isMember: Boolean,
    isAfterStartDate: Boolean,
    canJoin: Boolean,
    members: List<ActivityMemberDTO>,
    isCreator: Boolean,
    isAfterEndDate: Boolean,
    hasReport: Boolean,
    isAccepted: Boolean,
    isSubmittingReport: Boolean,
    isAcceptingReport: Boolean,
    onJoinClick: () -> Unit,
    onLeaveClick: () -> Unit,
    onSubmitReportClick: (groupNumber: Int, pdfUri: Uri, imageUri: Uri) -> Unit,
    onDownloadReportClick: () -> Unit,
    onAcceptReportClick: () -> Unit,
    onChatClick: () -> Unit
) {
    var showUploadModal by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isAccepted) 
                MaterialTheme.colorScheme.primaryContainer
            else 
                MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = if (isAccepted) 0.dp else 2.dp
        )
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = groupName,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
                
                if (isAccepted) {
                    Text(
                        text = "✓ Completed",
                        fontWeight = FontWeight.Medium,
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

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

            if (isMember) {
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
                            containerColor = if (isAccepted)
                                MaterialTheme.colorScheme.primary
                            else
                                MaterialTheme.colorScheme.secondaryContainer,
                            contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                            disabledContainerColor = MaterialTheme.colorScheme.secondaryContainer.copy(
                                alpha = 0.3f
                            ),
                            disabledContentColor = MaterialTheme.colorScheme.onSecondaryContainer.copy(
                                alpha = 0.3f
                            )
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
                        enabled = hasReport && !isAccepted && !isAcceptingReport,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isAccepted)
                                MaterialTheme.colorScheme.primary
                            else
                                MaterialTheme.colorScheme.tertiaryContainer,
                            contentColor = if (isAccepted)
                                MaterialTheme.colorScheme.onPrimary
                            else
                                MaterialTheme.colorScheme.onTertiaryContainer,
                            disabledContainerColor = if (isAccepted)
                                MaterialTheme.colorScheme.primary.copy(alpha = 0.8f)
                            else
                                MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.3f),
                            disabledContentColor = if (isAccepted)
                                MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.8f)
                            else
                                MaterialTheme.colorScheme.onTertiaryContainer.copy(alpha = 0.3f)
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        if (isAcceptingReport) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(16.dp),
                                strokeWidth = 2.dp,
                                color = MaterialTheme.colorScheme.onTertiaryContainer
                            )
                        } else {
                            Text(
                                text = if (isAccepted) "✓ Accepted" else "Accept Report",
                                fontWeight = FontWeight.Medium,
                                fontSize = 12.sp
                            )
                        }
                    }
                }
            } else {
                if (isMember) {
                    val isOngoing = isAfterStartDate && !isAfterEndDate
                    Button(
                        onClick = if (isAccepted) {
                            { }
                        } else if (isAfterStartDate && !hasReport) {
                            { showUploadModal = true }
                        } else if (isOngoing) {
                            { }
                        } else if (hasReport && !isAccepted) {
                            { }
                        } else {
                            onLeaveClick
                        },
                        enabled = !isSubmittingReport && !isAccepted && !isOngoing && !(hasReport && !isAccepted),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = when {
                                isAccepted -> MaterialTheme.colorScheme.primary
                                isAfterStartDate && !hasReport -> MaterialTheme.colorScheme.tertiaryContainer
                                isOngoing -> MaterialTheme.colorScheme.surfaceVariant
                                hasReport && !isAccepted -> MaterialTheme.colorScheme.secondaryContainer
                                else -> MaterialTheme.colorScheme.errorContainer
                            },
                            contentColor = when {
                                isAccepted -> MaterialTheme.colorScheme.onPrimary
                                isAfterStartDate && !hasReport -> MaterialTheme.colorScheme.onTertiaryContainer
                                isOngoing -> MaterialTheme.colorScheme.onSurfaceVariant
                                hasReport && !isAccepted -> MaterialTheme.colorScheme.onSecondaryContainer
                                else -> MaterialTheme.colorScheme.onErrorContainer
                            },
                            disabledContainerColor = when {
                                isAccepted -> MaterialTheme.colorScheme.primary.copy(alpha = 0.8f)
                                isOngoing -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
                                hasReport && !isAccepted -> MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.6f)
                                else -> MaterialTheme.colorScheme.tertiary.copy(alpha = 0.3f)
                            },
                            disabledContentColor = when {
                                isAccepted -> MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.8f)
                                isOngoing -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                                hasReport && !isAccepted -> MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.6f)
                                else -> MaterialTheme.colorScheme.onTertiary.copy(alpha = 0.3f)
                            }
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        if (isSubmittingReport && isAfterStartDate && !hasReport) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(16.dp),
                                strokeWidth = 2.dp,
                                color = MaterialTheme.colorScheme.onTertiaryContainer
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "Submitting...",
                                fontWeight = FontWeight.Medium,
                                fontSize = 14.sp
                            )
                        } else {
                            Text(
                                text = when {
                                    isAccepted -> "Completed ✓"
                                    hasReport && !isAccepted -> "Report Submitted"
                                    isAfterStartDate && !hasReport -> "Submit Report"
                                    isOngoing -> "Activity Ongoing"
                                    else -> "Leave Group"
                                },
                                fontWeight = FontWeight.Medium,
                                fontSize = 14.sp
                            )
                        }
                    }
                } else if(!isAfterEndDate) {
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

    if (showUploadModal && !hasReport) {
        UploadReportModal(
            onDismiss = { showUploadModal = false },
            onSubmit = { pdfUri, imageUri ->
                onSubmitReportClick(groupNumber, pdfUri, imageUri)
                showUploadModal = false
            },
            isSubmitting = isSubmittingReport
        )
    }
}

@Composable
public fun UploadReportModal(
    onDismiss: () -> Unit,
    onSubmit: (pdfUri: Uri, imageUri: Uri) -> Unit,
    isSubmitting: Boolean = false
) {
    var pdfUri by remember { mutableStateOf<Uri?>(null) }
    var imageUri by remember { mutableStateOf<Uri?>(null) }

    val pdfLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        pdfUri = uri
    }

    val imageLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        imageUri = uri
    }

    Dialog(onDismissRequest = if (isSubmitting) { {} } else onDismiss) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Submit Report",
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    if (!isSubmitting) {
                        IconButton(onClick = onDismiss) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Close",
                                tint = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }

                Text(
                    text = "Upload PDF Report",
                    fontWeight = FontWeight.Medium,
                    fontSize = 16.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )

                OutlinedButton(
                    onClick = { pdfLauncher.launch("application/pdf") },
                    enabled = !isSubmitting,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = if (pdfUri != null)
                            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.1f)
                        else
                            Color.Transparent
                    )
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Add PDF",
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = if (pdfUri != null) "PDF Selected ✓" else "Select PDF File",
                        fontWeight = FontWeight.Medium
                    )
                }

                Text(
                    text = "Upload Supporting Image",
                    fontWeight = FontWeight.Medium,
                    fontSize = 16.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )

                OutlinedButton(
                    onClick = { imageLauncher.launch("image/*") },
                    enabled = !isSubmitting,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = if (imageUri != null)
                            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.1f)
                        else
                            Color.Transparent
                    )
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Add Image",
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = if (imageUri != null) "Image Selected ✓" else "Select Image File",
                        fontWeight = FontWeight.Medium
                    )
                }

                Spacer(Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (!isSubmitting) {
                        TextButton(
                            onClick = onDismiss,
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(
                                text = "Cancel",
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }

                    Button(
                        onClick = { onSubmit(pdfUri!!, imageUri!!) },
                        enabled = pdfUri != null && imageUri != null && !isSubmitting,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        )
                    ) {
                        if (isSubmitting) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(16.dp),
                                strokeWidth = 2.dp,
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "Submitting...",
                                fontWeight = FontWeight.Medium
                            )
                        } else {
                            Text(
                                text = "Submit",
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }

                Text(
                    text = if (isSubmitting)
                        "Please wait while your report is being submitted..."
                    else
                        "Both PDF report and supporting image are required to submit.",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}