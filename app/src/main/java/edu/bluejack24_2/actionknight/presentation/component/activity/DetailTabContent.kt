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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import edu.bluejack24_2.actionknight.data.model.Activity
import edu.bluejack24_2.actionknight.presentation.component.SectionWithText
import edu.bluejack24_2.actionknight.presentation.ui.activity.ActivityViewModel
import java.time.ZoneId
import java.time.format.DateTimeFormatter


@Composable
fun DetailTabContent(activity: Activity, activityViewModel: ActivityViewModel) {
    Column(Modifier.padding(horizontal = 20.dp)) {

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
                androidx.compose.material3.Text("Join Activity", color = Color.Black)
            }
            else if(activity!!.joined){
                androidx.compose.material3.Text("Leave Activity", color = Color.Black)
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
                androidx.compose.material3.Text(monthFormatted, fontWeight = FontWeight.Bold)
                androidx.compose.material3.Text(dateFormatted)
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {

                androidx.compose.material3.Text(dayFormatted, fontWeight = FontWeight.Bold)
                androidx.compose.material3.Text(dateRangeStr)
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                androidx.compose.material3.Text(
                    activity!!.pointRewards.toString(),
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = Color(0xFF00BFA5)
                )
                androidx.compose.material3.Text("Pts", fontSize = 12.sp, color = Color.Gray)
            }
        }

        Spacer(Modifier.height(12.dp))

        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.LocationOn, contentDescription = null, tint = Color.Gray)
            Spacer(Modifier.width(4.dp))
            androidx.compose.material3.Text(
                activity!!.location,
                color = Color.Gray,
                fontSize = 14.sp
            )
        }

        Spacer(Modifier.height(20.dp))

        SectionWithText("Activity Description", activity!!.description)
        SectionWithText("Activity Goals", activity!!.goals)
        SectionWithText("Qualifications", activity!!.qualifications)
    }
}