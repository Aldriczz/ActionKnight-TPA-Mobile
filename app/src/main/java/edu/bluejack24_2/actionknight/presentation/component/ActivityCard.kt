package edu.bluejack24_2.actionknight.presentation.component

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Icon
import androidx.compose.material.Text
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Place
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import edu.bluejack24_2.actionknight.data.model.Activity
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import edu.bluejack24_2.actionknight.R

@Composable
fun ActivityCard(activity: Activity,
                 onNavigateToActivity : (activityId : String) -> Unit
) {
    Box(
        modifier = Modifier
            .padding(12.dp)
            .clip(RoundedCornerShape(24.dp))
            .background(Color.White)
            .fillMaxWidth()
            .height(250.dp)
            .clickable(onClick = {onNavigateToActivity(activity.activtyId)})
    ) {
        AsyncImage(
            model = activity.pictureUrl,
            contentDescription = "Activity Image",
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(24.dp))
        )

        val localDateTime = activity.startDatetime.toDate().toInstant()
            .atZone(ZoneId.systemDefault()).toLocalDate()
        val day = localDateTime.dayOfMonth.toString()
        val month = localDateTime.month.name.take(3).capitalize()

        Box(
            modifier = Modifier
                .padding(12.dp)
                .background(Color.White, shape = RoundedCornerShape(16.dp))
                .padding(horizontal = 12.dp, vertical = 8.dp)
                .align(Alignment.TopStart)
        ) {
            Column (horizontalAlignment = Alignment.CenterHorizontally) {
                Text(month, style = MaterialTheme.typography.labelSmall)
                Text(day, style = MaterialTheme.typography.titleMedium, color = Color(0xFF1E88E5))
            }
        }

        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .background(Color.White.copy(alpha = 0.9f), shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
                .padding(16.dp)
        ) {
            Column {
                Text(activity.name, style = MaterialTheme.typography.titleMedium, color = Color.Black)
                Text("By Stellar Squad", style = MaterialTheme.typography.bodySmall, color = Color.Gray)

                Spacer(modifier = Modifier.height(8.dp))

                Row (
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Place, contentDescription = "Location", tint = Color.Gray, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(activity.location, style = MaterialTheme.typography.bodySmall)
                        }

                        Spacer(modifier = Modifier.height(4.dp))

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Default.DateRange,
                                contentDescription = "Time",
                                tint = Color.Gray,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(4.dp))

                            val start = activity.startDatetime.toDate().toInstant()
                                .atZone(ZoneId.systemDefault())

                            val end = activity.endDatetime.toDate().toInstant()
                                .atZone(ZoneId.systemDefault())

                            val fullDateFormatter = DateTimeFormatter.ofPattern("dd MMM yyyy, HH:mm")
                            val timeOnlyFormatter = DateTimeFormatter.ofPattern("HH:mm")

                            val dateRangeStr = "${start.format(fullDateFormatter)} - ${end.format(timeOnlyFormatter)}"

                            Text(dateRangeStr, style = MaterialTheme.typography.bodyMedium)
                        }
                    }

                    AsyncImage(
                        model = R.drawable.action_knight_logo,
                        contentDescription = "Logo",
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(Color.LightGray),
                        contentScale = ContentScale.Crop
                    )
                }
            }
        }
    }
}
