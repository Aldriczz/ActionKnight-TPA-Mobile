package edu.bluejack24_2.actionknight.domain.service

import com.google.firebase.Timestamp
import edu.bluejack24_2.actionknight.data.model.Notification
import edu.bluejack24_2.actionknight.data.model.Resource
import edu.bluejack24_2.actionknight.domain.contract.NotificationService
import edu.bluejack24_2.actionknight.domain.repository.NotificationRepository
import javax.inject.Inject

class NotificationServiceImpl @Inject constructor(
    private val notificationRepository: NotificationRepository
) : NotificationService {

    override suspend fun getNotifications(userId: String): Resource<List<Notification>> {
        return notificationRepository.getNotifications(userId)
    }

    override suspend fun createNotification(
        activityId : String,
        userId: String,
        message: String,
        type: String,
        activityName: String,
    ): Resource<Unit> {
        val notification = Notification(
            activityId = activityId,
            message = message,
            userId = userId,
            type = type,
            activityName = activityName,
            timestamp = Timestamp.now(),
            read = false
        )
        return notificationRepository.createNotification(notification)
    }

    override suspend fun markNotificationsAsRead(userId: String): Resource<Unit> {
        return notificationRepository.markNotificationsAsRead(userId)
    }
}