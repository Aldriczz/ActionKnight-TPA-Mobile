package edu.bluejack24_2.actionknight.presentation.ui.activity

import android.util.Log
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.rememberAsyncImagePainter
import edu.bluejack24_2.actionknight.presentation.component.activity.DetailTabContent
import edu.bluejack24_2.actionknight.presentation.component.activity.GroupsTabContent
import edu.bluejack24_2.actionknight.presentation.component.activity.MembersTabContent
import edu.bluejack24_2.actionknight.ui.theme.ActionKnightTheme
import androidx.compose.runtime.setValue
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

@Composable
fun ActivityScreen(
    uid: String,
    onNavigateToHome : () -> Unit
) {
    val activityViewModel: ActivityViewModel = hiltViewModel()
    val activity by activityViewModel.activity.collectAsState()
    val activityMembers by activityViewModel.activityMembers.collectAsState()
    val activityState = activityViewModel.activityState.collectAsState().value
    val joinActivityState = activityViewModel.activityState.collectAsState().value
    val leaveActivityState = activityViewModel.activityState.collectAsState().value
    val getActivityMembersState = activityViewModel.getActivityMembersState.collectAsState().value

    val tabTitles = listOf("Detail", "Members", "Groups")
    var selectedTabIndex by remember { mutableStateOf(0) }

    LaunchedEffect(Unit) {
        activityViewModel.getActivity(uid)
    }

    LaunchedEffect(activityState.isSuccess) {
        activityViewModel.getActivityMembers(uid)
    }

    Column (
        modifier = Modifier
            .fillMaxSize()
    ) {
        if (activityState.isSuccess) {
            IconButton(
                onClick = {onNavigateToHome()
                          activityViewModel.clearState()},
                modifier = Modifier
                    .align(Alignment.Start)
                    .padding(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.ArrowBack,
                    contentDescription = "Back",
                    tint = Color.Black
                )
            }

            Image(
                painter = rememberAsyncImagePainter(model = activity!!.pictureUrl),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.dp)
                    .clip(RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp))
            )

            Spacer(Modifier.height(16.dp))

            Text(
                activity!!.name,
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 0.dp),
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                "By ${activity!!.creator!!.username}",
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 0.dp),
                fontSize = 14.sp,
                color = Color.Gray
            )

            Spacer(Modifier.height(16.dp))

            TabRow(
                selectedTabIndex = selectedTabIndex,
                modifier = Modifier.fillMaxWidth()
            ) {
                tabTitles.forEachIndexed { index, title ->
                    Tab (
                        selected = selectedTabIndex == index,
                        onClick = { selectedTabIndex = index },
                        text = { Text(title) }
                    )
                }
            }
            when (selectedTabIndex) {
                0 -> DetailTabContent(activity = activity!!, activityViewModel = activityViewModel)
                1 -> MembersTabContent(activityId = uid, activityMembers = activityMembers)
                2 -> GroupsTabContent(activityId = uid)
            }


            Spacer(Modifier.height(16.dp))
        }
    }
    if (activityState.isLoading) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.3f)),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator(color = Color(0xFF00BCD4))
        }
    }
}

@Preview(showBackground = true)
@Composable
fun ActivityScreenPreview() {
    ActionKnightTheme {
        ActivityScreen("sampleUid", {})
    }
}