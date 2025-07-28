package edu.bluejack24_2.actionknight.data.model

import com.google.firebase.Timestamp

data class Notification(
    val notificationId: String = "",
    val message: String = "",
    val userId: String = "",
    val type: String = "",
    val activityName: String = "",
    val timestamp: Timestamp = Timestamp.now(),
    var isRead: Boolean = false
)