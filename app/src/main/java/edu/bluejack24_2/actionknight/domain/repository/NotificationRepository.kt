package edu.bluejack24_2.actionknight.domain.repository

import android.util.Log
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseUser
import edu.bluejack24_2.actionknight.data.model.Activity
import edu.bluejack24_2.actionknight.data.model.ActivityGroup
import edu.bluejack24_2.actionknight.data.model.ActivityMembers
import edu.bluejack24_2.actionknight.data.model.Notification
import edu.bluejack24_2.actionknight.data.model.Resource
import edu.bluejack24_2.actionknight.data.model.User
import kotlinx.coroutines.tasks.await

interface NotificationRepository {
    suspend fun getNotifications(userId: String): Resource<List<Notification>>
    suspend fun createNotification(notification: Notification): Resource<Unit>
    suspend fun markNotificationsAsRead(userId: String): Resource<Unit>
}