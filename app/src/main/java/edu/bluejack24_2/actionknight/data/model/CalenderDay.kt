package edu.bluejack24_2.actionknight.data.model

import java.util.Date

data class CalendarDay(
    val date: Date,
    val dayOfMonth: Int,
    val isCurrentMonth: Boolean,
    val isToday: Boolean
)
