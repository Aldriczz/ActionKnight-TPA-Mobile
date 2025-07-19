package edu.bluejack24_2.actionknight.presentation.component

import androidx.compose.foundation.Image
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.compose.rememberAsyncImagePainter
import edu.bluejack24_2.actionknight.data.model.Activity
import edu.bluejack24_2.actionknight.R
import edu.bluejack24_2.actionknight.presentation.ui.activity.ActivityViewModel
import java.time.ZoneId
import java.time.format.DateTimeFormatter
@Composable
fun ActivityCard(
    activity: Activity,
    onNavigateToActivity: (activityId: String) -> Unit,
    activityViewModel: ActivityViewModel
) {
    val startDateTime = activity.startDatetime.toDate().toInstant()
        .atZone(ZoneId.systemDefault())
    val endDateTime = activity.endDatetime.toDate().toInstant()
        .atZone(ZoneId.systemDefault())

    val fullDateFormatter = DateTimeFormatter.ofPattern("dd MMM yyyy, HH:mm")
    val timeOnlyFormatter = DateTimeFormatter.ofPattern("HH:mm")
    val dateRangeStr = "${startDateTime.format(fullDateFormatter)} - ${endDateTime.format(timeOnlyFormatter)}"

    val day = startDateTime.dayOfMonth.toString()
    val month = startDateTime.month.name.take(3).lowercase().replaceFirstChar { it.uppercase() }

    Box(
        modifier = Modifier
            .padding(12.dp)
            .clip(RoundedCornerShape(24.dp))
            .background(Color.White)
            .fillMaxWidth()
            .clickable { onNavigateToActivity(activity.activtyId) }
    ) {
        // Background image
        AsyncImage(
            model = activity.pictureUrl,
            contentDescription = "Activity Image",
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(24.dp))
        )

        // Date label
        Box(
            modifier = Modifier
                .padding(12.dp)
                .background(Color.White.copy(alpha = 0.85f), shape = RoundedCornerShape(12.dp))
                .padding(horizontal = 10.dp, vertical = 6.dp)
                .align(Alignment.TopStart)
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(month, style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                Text(day, style = MaterialTheme.typography.titleMedium, color = Color(0xFF00BFA5))
            }
        }

        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .background(
                    color = Color.White.copy(alpha = 0.95f),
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
                    text = "By " + activity.creator!!.username,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.Gray
                )

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Default.Place, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(16.dp))
                    Text(activity.location, style = MaterialTheme.typography.bodySmall, color = Color.DarkGray)
                }

                Spacer(modifier = Modifier.height(4.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Default.DateRange, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(16.dp))
                    Text(dateRangeStr, style = MaterialTheme.typography.bodySmall, color = Color.DarkGray)
                }

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (activity.joined) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(20.dp))
                                .background(Color(0xFFDCFCE7))
                                .padding(horizontal = 12.dp, vertical = 6.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Joined",
                                color = Color(0xFF15803D),
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp
                            )
                        }
                    }

                    Image(
                        painter = rememberAsyncImagePainter(activity.creator!!.profilePicture),
                        contentDescription = "Logo",
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape),
                        contentScale = ContentScale.Crop
                    )
                }
            }
        }
    }
}
