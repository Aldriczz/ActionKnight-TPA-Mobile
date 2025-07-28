package edu.bluejack24_2.actionknight.domain.contract

import edu.bluejack24_2.actionknight.data.model.Resource
import edu.bluejack24_2.actionknight.data.model.Notification
import kotlinx.coroutines.flow.Flow

interface NotificationService {
    suspend fun getNotifications(userId: String): Resource<List<Notification>>
    suspend fun createNotification(
        userId: String,
        message: String,
        type: String,
        activityName: String
    ): Resource<Unit>
    suspend fun markNotificationsAsRead(userId: String): Resource<Unit>
}