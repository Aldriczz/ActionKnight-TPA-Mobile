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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.rememberAsyncImagePainter
import edu.bluejack24_2.actionknight.presentation.component.SectionWithText
import edu.bluejack24_2.actionknight.ui.theme.ActionKnightTheme
import java.time.ZoneId
import java.time.format.DateTimeFormatter

@Composable
fun ActivityScreen(
    uid: String,
    onNavigateToHome : () -> Unit
) {
    val activityViewModel: ActivityViewModel = hiltViewModel()
    val activity by activityViewModel.activity.collectAsState()
    val activityState = activityViewModel.activityState.collectAsState().value
    val joinActivityState = activityViewModel.activityState.collectAsState().value
    val leaveActivityState = activityViewModel.activityState.collectAsState().value
    LaunchedEffect(Unit) {
        activityViewModel.getActivity(uid)
    }

    Column (
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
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

            Column(Modifier.padding(horizontal = 20.dp)) {
                Text(activity!!.name, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                Text("By ${activity!!.creatorId}", fontSize = 14.sp, color = Color.Gray)

                Spacer(Modifier.height(12.dp))

                Button(
                    onClick = {
                        if(!activity!!.joined){
                            activityViewModel.joinActivity(activity!!.activtyId)
                        }
                        else if(activity!!.joined){
                            activityViewModel.leaveActivity(activity!!.activtyId)
                        }
                              },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE0FFFA)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    if(!activity!!.joined){
                        Text("Join Activity", color = Color.Black)
                    }
                    else if(activity!!.joined){
                        Text("Leave Activity", color = Color.Black)
                    }
                }

                Spacer(Modifier.height(16.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color(0xFFF0FFFD))
                        .padding(16.dp).padding(15.dp, 0.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    val start = activity!!.startDatetime.toDate().toInstant()
                        .atZone(ZoneId.systemDefault())

                    val end = activity!!.endDatetime.toDate().toInstant()
                        .atZone(ZoneId.systemDefault())

                    val dateFormatter = DateTimeFormatter.ofPattern("dd")
                    val monthFormatter = DateTimeFormatter.ofPattern("MMM")
                    val timeOnlyFormatter = DateTimeFormatter.ofPattern("HH:mm")
                    val dayOfWeekFormatter = DateTimeFormatter.ofPattern("EEEE")

                    val dateRangeStr = "${start.format(timeOnlyFormatter)} - ${end.format(timeOnlyFormatter)}"
                    val dateFormatted = start.format(dateFormatter)
                    val monthFormatted = start.format(monthFormatter)
                    val dayFormatted = start.format(dayOfWeekFormatter)

                    Column {
                        Text(monthFormatted, fontWeight = FontWeight.Bold)
                        Text(dateFormatted)
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {

                        Text(dayFormatted, fontWeight = FontWeight.Bold)
                        Text(dateRangeStr)
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            activity!!.pointRewards.toString(),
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
                    Text(activity!!.location, color = Color.Gray, fontSize = 14.sp)
                }

                Spacer(Modifier.height(20.dp))

                SectionWithText("Activity Description", activity!!.description)
                SectionWithText("Activity Goals", activity!!.goals)
                SectionWithText("Qualifications", activity!!.qualifications)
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