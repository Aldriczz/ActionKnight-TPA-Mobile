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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Text
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.firebase.auth.FirebaseUser
import edu.bluejack24_2.actionknight.data.model.Activity
import edu.bluejack24_2.actionknight.data.model.User
import edu.bluejack24_2.actionknight.domain.contract.UserService
import edu.bluejack24_2.actionknight.presentation.component.SectionWithText
import edu.bluejack24_2.actionknight.presentation.ui.activity.ActivityViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.time.ZoneId
import java.time.format.DateTimeFormatter

@Composable
fun DetailTabContent(
    activity: Activity,
    activityViewModel: ActivityViewModel,
) {
    val currentUserState = remember { mutableStateOf<User?>(null) }

    LaunchedEffect(Unit) {
        currentUserState.value = activityViewModel.userService.getCurrentUserInfo().data
    }

    val currentUser = currentUserState.value

    if (currentUser != null) {
        Column(Modifier.padding(horizontal = 20.dp)) {
            Spacer(Modifier.height(12.dp))

            val isCreator = activity.creatorId == currentUser.userId
            val isJoined = activity.joined

            Button(
                onClick = {
                    if (!isJoined) {
                        activityViewModel.joinActivity(activity.activtyId)
                    } else {
                        activityViewModel.leaveActivity(activity.activtyId)
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE0FFFA)),
                modifier = Modifier.fillMaxWidth(),
                enabled = !isCreator
            ) {
                Text(
                    when {
                        isCreator -> "You are the creator"
                        !isJoined -> "Join Activity"
                        else -> "Leave Activity"
                    },
                    color = Color.Black
                )
            }

            Spacer(Modifier.height(16.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color(0xFFF0FFFD))
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                val start = activity.startDatetime.toDate().toInstant().atZone(ZoneId.systemDefault())
                val end = activity.endDatetime.toDate().toInstant().atZone(ZoneId.systemDefault())

                val dateFormatter = DateTimeFormatter.ofPattern("dd")
                val monthFormatter = DateTimeFormatter.ofPattern("MMM")
                val timeFormatter = DateTimeFormatter.ofPattern("HH:mm")
                val dayFormatter = DateTimeFormatter.ofPattern("EEEE")

                Column {
                    Text(monthFormatter.format(start), fontWeight = FontWeight.Bold)
                    Text(dateFormatter.format(start))
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(dayFormatter.format(start), fontWeight = FontWeight.Bold)
                    Text("${timeFormatter.format(start)} - ${timeFormatter.format(end)}")
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = activity.pointRewards.toString(),
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = Color(0xFF00BFA5)
                    )
                    Text("Pts", fontSize = 12.sp, color = Color.Gray)
                }
            }

            Spacer(Modifier.height(12.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.LocationOn, contentDescription = null, tint = Color.Gray)
                Spacer(Modifier.width(4.dp))
                Text(
                    activity.location,
                    color = Color.Gray,
                    fontSize = 14.sp
                )
            }

            Spacer(Modifier.height(20.dp))

            SectionWithText("Activity Description", activity.description)
            SectionWithText("Activity Goals", activity.goals)
            SectionWithText("Qualifications", activity.qualifications)
        }
    }
}
