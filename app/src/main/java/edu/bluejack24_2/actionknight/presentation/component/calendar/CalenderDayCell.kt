package edu.bluejack24_2.actionknight.presentation.component.calendar

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import edu.bluejack24_2.actionknight.data.model.CalendarDay
import java.util.Calendar
import java.util.Date

@Composable
fun CalendarDayCell(
    dayInfo: CalendarDay,
    selectedDate: Date,
    onDateSelected: (Date) -> Unit
) {
    val isSelected = isSameDay(dayInfo.date, selectedDate)

    Box(
        modifier = Modifier
            .aspectRatio(1f)
            .clip(CircleShape)
            .background(
                when {
                    isSelected -> Color(0xFF00BCD4)
                    dayInfo.isToday -> Color(0xFF00BCD4).copy(alpha = 0.2f)
                    else -> Color.Transparent
                }
            )
            .clickable { onDateSelected(dayInfo.date) },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = dayInfo.dayOfMonth.toString(),
            style = MaterialTheme.typography.bodyMedium,
            color = when {
                isSelected -> Color.White
                !dayInfo.isCurrentMonth -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                dayInfo.isToday -> Color(0xFF00BCD4)
                else -> MaterialTheme.colorScheme.onSurface
            },
            fontWeight = if (isSelected || dayInfo.isToday) FontWeight.Bold else FontWeight.Normal
        )
    }
}

private fun isSameDay(date1: Date, date2: Date): Boolean {
    val cal1 = Calendar.getInstance()
    val cal2 = Calendar.getInstance()
    cal1.time = date1
    cal2.time = date2
    return cal1.get(Calendar.DAY_OF_YEAR) == cal2.get(Calendar.DAY_OF_YEAR) &&
            cal1.get(Calendar.YEAR) == cal2.get(Calendar.YEAR)
}

