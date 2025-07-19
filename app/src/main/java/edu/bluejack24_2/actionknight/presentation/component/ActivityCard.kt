package edu.bluejack24_2.actionknight.presentation.component

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Icon
import androidx.compose.material.Text
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Place
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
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
import edu.bluejack24_2.actionknight.R
import java.time.ZoneId
import java.time.format.DateTimeFormatter

@Composable
fun ActivityCard(
    activity: Activity,
    onNavigateToActivity: (activityId: String) -> Unit
) {
    val localDate = activity.startDatetime.toDate().toInstant()
        .atZone(ZoneId.systemDefault()).toLocalDate()
    val day = localDate.dayOfMonth.toString()
    val month = localDate.month.name.take(3).lowercase().replaceFirstChar { it.uppercase() }

    val startDateTime = activity.startDatetime.toDate().toInstant()
        .atZone(ZoneId.systemDefault())
    val endDateTime = activity.endDatetime.toDate().toInstant()
        .atZone(ZoneId.systemDefault())

    val fullDateFormatter = DateTimeFormatter.ofPattern("dd MMM yyyy, HH:mm")
    val timeOnlyFormatter = DateTimeFormatter.ofPattern("HH:mm")
    val dateRangeStr = "${startDateTime.format(fullDateFormatter)} - ${endDateTime.format(timeOnlyFormatter)}"

    Box(
        modifier = Modifier
            .padding(12.dp)
            .clip(RoundedCornerShape(24.dp))
            .background(Color.White)
            .fillMaxWidth()
            .height(250.dp)
            .clickable { onNavigateToActivity(activity.activtyId) }
    ) {
        AsyncImage(
            model = activity.pictureUrl,
            contentDescription = "Activity Image",
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(24.dp))
        )

        Box(
            modifier = Modifier
                .padding(12.dp)
                .background(Color.White, shape = RoundedCornerShape(12.dp))
                .padding(horizontal = 10.dp, vertical = 6.dp)
                .align(Alignment.TopStart)
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(month, style = MaterialTheme.typography.labelSmall)
                Text(day, style = MaterialTheme.typography.titleMedium, color = Color(0xFF1E88E5))
            }
        }

        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .background(
                    color = Color.White.copy(alpha = 0.92f),
                    shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
                )
                .padding(16.dp)
        ) {
            Column {
                Text(
                    text = activity.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.Black
                )
                Text(
                    text = "By Stellar Squad",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.Gray
                )

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Place,
                                contentDescription = "Location",
                                tint = Color.Gray,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = activity.location,
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.Black
                            )
                        }

                        Spacer(modifier = Modifier.height(4.dp))

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.DateRange,
                                contentDescription = "Time",
                                tint = Color.Gray,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = dateRangeStr,
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color.Black
                            )

                            Button(
                                onClick = { },
                                modifier = Modifier.fillMaxWidth(),
//                                enabled = ,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color(0xFF7DC7FF)
                                ),
                                shape = RoundedCornerShape(16.dp)
                            ) {
    //                        if (state.isLoading) {
    //                            CircularProgressIndicator(
    //                                modifier = Modifier.size(20.dp),
    //                                color = Color.White
    //                            )
    //                        } else {
                                androidx.compose.material3.Text("Join")
//                          }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.width(12.dp))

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
