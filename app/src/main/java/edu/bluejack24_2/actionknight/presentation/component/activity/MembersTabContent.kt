package edu.bluejack24_2.actionknight.presentation.component.activity

import android.net.Uri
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Create
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import edu.bluejack24_2.actionknight.data.dto.ActivityMemberDTO
import edu.bluejack24_2.actionknight.data.model.Activity
import edu.bluejack24_2.actionknight.data.model.ActivityGroup
import edu.bluejack24_2.actionknight.data.model.User
import java.util.Date

@Composable
fun MembersTabContent(
    activity: Activity,
    currentUser: User,
    activityMembers: List<ActivityMemberDTO>,
    creatorId: String,
    activityGroup: ActivityGroup?,
    shouldShowAction: Boolean,
    onSubmitReportClick: (groupNumber: Int, pdfUri: Uri, imageUri: Uri) -> Unit,
    onDownloadReportClick: (reportUrl: String) -> Unit,
    onAcceptReportClick: (groupNumber: Int) -> Unit,
    isSubmittingReport: Boolean,
) {

    val isCreator = activity.creatorId == currentUser.userId
    val isAfterStartDate = Date().after(activity.startDatetime.toDate())
    var showUploadModal by remember { mutableStateOf(false) }
    val hasReport = !activityGroup?.reportUrl.isNullOrEmpty()
    val isAccepted = activityGroup?.accepted == true

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Spacer(Modifier.height(8.dp))
        }

        item {
            MembersHeader(memberCount = activityMembers.size)
        }

        if (shouldShowAction && activity.joined) {
            if(isCreator){
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                onDownloadReportClick(
                                    activityGroup?.reportUrl ?: ""
                                )
                            },
                            enabled = hasReport,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.secondaryContainer,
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
                            onClick = { onAcceptReportClick(0) },
                            enabled = hasReport && !isAccepted,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isAccepted)
                                    MaterialTheme.colorScheme.tertiary
                                else
                                    MaterialTheme.colorScheme.tertiaryContainer,
                                contentColor = if (isAccepted)
                                    MaterialTheme.colorScheme.onTertiary
                                else
                                    MaterialTheme.colorScheme.onTertiaryContainer,
                                disabledContainerColor = MaterialTheme.colorScheme.tertiaryContainer.copy(
                                    alpha = 0.3f
                                ),
                                disabledContentColor = MaterialTheme.colorScheme.onTertiaryContainer.copy(
                                    alpha = 0.3f
                                )
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                text = if (isAccepted) "Accepted" else "Accept",
                                fontWeight = FontWeight.Medium,
                                fontSize = 12.sp
                            )
                        }
                    }
                }
            } else if(isAfterStartDate) {
                item {
                    Button(
                        onClick = { showUploadModal = true },
                        enabled = !isSubmittingReport && !isAccepted,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = when {
                                isAccepted -> MaterialTheme.colorScheme.tertiary
                                else -> MaterialTheme.colorScheme.tertiaryContainer
                            },
                            contentColor = when {
                                isAccepted -> MaterialTheme.colorScheme.onTertiary
                                else -> MaterialTheme.colorScheme.onTertiaryContainer
                            },
                            disabledContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                            disabledContentColor = MaterialTheme.colorScheme.onSurfaceVariant
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        if (isSubmittingReport && !isAccepted) {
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
                                    isAccepted -> "Report Accepted"
                                    else -> "Submit Report"
                                },
                                fontWeight = FontWeight.Medium,
                                fontSize = 14.sp
                            )
                        }
                    }
                }
            }
        }

        if (activityMembers.isEmpty()) {
            item {
                EmptyMembersState()
            }
        } else {
            itemsIndexed(activityMembers) { index, member ->
                EnhancedProfileCard(
                    member = member,
                    isCreator = member.userId == creatorId,
                    index = index
                )
            }
        }

        item {
            Spacer(Modifier.height(16.dp))
        }
    }

    if (showUploadModal) {
        UploadReportModal(
            onDismiss = { showUploadModal = false },
            onSubmit = { pdfUri, imageUri ->
                onSubmitReportClick(0, pdfUri, imageUri)
                showUploadModal = false
            },
            isSubmitting = isSubmittingReport
        )
    }
}

@Composable
private fun MembersHeader(
    memberCount: Int
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "Activity Members",
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
                Text(
                    text = "Total participants",
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f)
                )
            }

            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = memberCount.toString(),
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                    color = MaterialTheme.colorScheme.onPrimary
                )
            }
        }
    }
}

@Composable
private fun EnhancedProfileCard(
    member: ActivityMemberDTO?,
    isCreator: Boolean,
    index: Int
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isCreator)
                MaterialTheme.colorScheme.tertiaryContainer
            else
                MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surfaceVariant),
                contentAlignment = Alignment.Center
            ) {
                AsyncImage(
                    model = member!!.user!!.profilePicture,
                    contentDescription = "Profile picture",
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(CircleShape),
                    contentScale = ContentScale.Crop,
                )
            }

            Spacer(Modifier.width(16.dp))

            Column(
                modifier = Modifier.weight(1f)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = member!!.user!!.username,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 16.sp,
                        color = if (isCreator)
                            MaterialTheme.colorScheme.onTertiaryContainer
                        else
                            MaterialTheme.colorScheme.onSurface
                    )

                    if (isCreator) {
                        Spacer(Modifier.width(8.dp))
                        Icon(
                            Icons.Default.Create,
                            contentDescription = "Creator",
                            tint = MaterialTheme.colorScheme.tertiary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                member!!.user!!.email?.let { email ->
                    Text(
                        text = email,
                        fontSize = 14.sp,
                        color = if (isCreator)
                            MaterialTheme.colorScheme.onTertiaryContainer.copy(alpha = 0.7f)
                        else
                            MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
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
        }
    }
}

@Composable
private fun EmptyMembersState() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(200.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.error.copy(alpha = 0.1f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Default.Person,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.error,
                    modifier = Modifier.size(32.dp)
                )
            }
            Spacer(Modifier.height(16.dp))
            Text(
                text = "No Members Yet",
                fontWeight = FontWeight.SemiBold,
                fontSize = 18.sp,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "Members will appear here once they join",
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
            )
        }
    }
}