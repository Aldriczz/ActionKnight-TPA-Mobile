package edu.bluejack24_2.actionknight.presentation.component.calendar

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import edu.bluejack24_2.actionknight.data.model.CalendarDay
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun CustomCalendar(
    selectedDate: Date,
    onDateSelected: (Date) -> Unit,
    modifier: Modifier = Modifier
) {
    var currentMonth by remember { mutableStateOf(Calendar.getInstance()) }
    
    LaunchedEffect(selectedDate) {
        val calendar = Calendar.getInstance()
        calendar.time = selectedDate
        currentMonth = calendar
    }
    
    val monthFormat = SimpleDateFormat("MMMM yyyy", Locale.getDefault())
    val daysOfWeek = listOf("Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat")
    
    Card(
        modifier = modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = {
                        val newMonth = Calendar.getInstance()
                        newMonth.time = currentMonth.time
                        newMonth.add(Calendar.MONTH, -1)
                        currentMonth = newMonth
                    }
                ) {
                    Icon(
                        imageVector = Icons.Default.KeyboardArrowLeft,
                        contentDescription = "Previous Month",
                        tint = Color(0xFF00BCD4)
                    )
                }
                
                Text(
                    text = monthFormat.format(currentMonth.time),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                
                IconButton(
                    onClick = {
                        val newMonth = Calendar.getInstance()
                        newMonth.time = currentMonth.time
                        newMonth.add(Calendar.MONTH, 1)
                        currentMonth = newMonth
                    }
                ) {
                    Icon(
                        imageVector = Icons.Default.KeyboardArrowRight,
                        contentDescription = "Next Month",
                        tint = Color(0xFF00BCD4)
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                daysOfWeek.forEach { day ->
                    Text(
                        text = day,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF00BCD4),
                        modifier = Modifier.weight(1f),
                        textAlign = TextAlign.Center
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            
            val calendarDays = getCalendarDays(currentMonth)
            
            Column(
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                calendarDays.chunked(7).forEach { week ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        week.forEach { dayInfo ->
                            Box(modifier = Modifier.weight(1f)) {
                                CalendarDayCell(
                                    dayInfo = dayInfo,
                                    selectedDate = selectedDate,
                                    onDateSelected = onDateSelected
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun getCalendarDays(currentMonth: Calendar): List<CalendarDay> {
    val calendar = Calendar.getInstance()
    calendar.time = currentMonth.time
    calendar.set(Calendar.DAY_OF_MONTH, 1)

    val firstDayOfWeek = calendar.get(Calendar.DAY_OF_WEEK) - 1
    val daysInMonth = calendar.getActualMaximum(Calendar.DAY_OF_MONTH)

    val days = mutableListOf<CalendarDay>()
    val today = Calendar.getInstance()

    val prevMonth = Calendar.getInstance()
    prevMonth.time = calendar.time
    prevMonth.add(Calendar.MONTH, -1)
    val daysInPrevMonth = prevMonth.getActualMaximum(Calendar.DAY_OF_MONTH)

    for (i in firstDayOfWeek - 1 downTo 0) {
        val day = daysInPrevMonth - i
        prevMonth.set(Calendar.DAY_OF_MONTH, day)
        days.add(
            CalendarDay(
                date = Date(prevMonth.timeInMillis),
                dayOfMonth = day,
                isCurrentMonth = false,
                isToday = isSameDay(prevMonth.time, today.time)
            )
        )
    }

    for (day in 1..daysInMonth) {
        calendar.set(Calendar.DAY_OF_MONTH, day)
        days.add(
            CalendarDay(
                date = Date(calendar.timeInMillis),
                dayOfMonth = day,
                isCurrentMonth = true,
                isToday = isSameDay(calendar.time, today.time)
            )
        )
    }

    val nextMonth = Calendar.getInstance()
    nextMonth.time = calendar.time
    nextMonth.add(Calendar.MONTH, 1)

    val totalCells = 42
    val remainingCells = totalCells - days.size

    for (day in 1..remainingCells) {
        nextMonth.set(Calendar.DAY_OF_MONTH, day)
        days.add(
            CalendarDay(
                date = Date(nextMonth.timeInMillis),
                dayOfMonth = day,
                isCurrentMonth = false,
                isToday = isSameDay(nextMonth.time, today.time)
            )
        )
    }
    return days
}


private fun isSameDay(date1: Date, date2: Date): Boolean {
    val cal1 = Calendar.getInstance()
    val cal2 = Calendar.getInstance()
    cal1.time = date1
    cal2.time = date2
    return cal1.get(Calendar.DAY_OF_YEAR) == cal2.get(Calendar.DAY_OF_YEAR) &&
            cal1.get(Calendar.YEAR) == cal2.get(Calendar.YEAR)
}