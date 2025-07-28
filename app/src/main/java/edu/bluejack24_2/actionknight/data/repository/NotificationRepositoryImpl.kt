package edu.bluejack24_2.actionknight.data.repository

import android.util.Log
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import edu.bluejack24_2.actionknight.data.model.Notification
import edu.bluejack24_2.actionknight.data.model.Resource
import edu.bluejack24_2.actionknight.domain.repository.NotificationRepository
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

class NotificationRepositoryImpl @Inject constructor(
    private val firestore: FirebaseFirestore
): NotificationRepository {

    companion object {
        private const val NOTIFICATIONS_COLLECTION = "notifications"
        private const val TAG = "NotificationRepository"
    }

    override suspend fun getNotifications(userId: String): Resource<List<Notification>> {
        return try {
            val snapshot = firestore.collection(NOTIFICATIONS_COLLECTION)
                .whereEqualTo("userId", userId)
                .orderBy("timestamp", Query.Direction.DESCENDING)
                .get()
                .await()

            val notifications = snapshot.documents.mapNotNull { doc ->
                doc.toObject(Notification::class.java)?.copy(
                    notificationId = doc.id
                )
            }

            Log.d(TAG, "Loaded ${notifications.size} notifications for user $userId. Read states: ${notifications.map { "${it.activityName}: ${it.isRead}" }}")
            Resource.Success(notifications)
        } catch (e: Exception) {
            Resource.Error("Failed to load notifications: ${e.message}")
        }
    }

    override suspend fun createNotification(notification: Notification): Resource<Unit> {
        return try {
            firestore.collection(NOTIFICATIONS_COLLECTION)
                .add(notification)
                .await()

            Log.d(TAG, "Created notification for user ${notification.userId}: ${notification.activityName}")
            Resource.Success(Unit)
        } catch (e: Exception) {
            Resource.Error("Failed to create notification: ${e.message}")
        }
    }

    override suspend fun markNotificationsAsRead(userId: String): Resource<Unit> {
        return try {
            val snapshot = firestore.collection(NOTIFICATIONS_COLLECTION)
                .whereEqualTo("userId", userId)
                .whereEqualTo("isRead", false)
                .get()
                .await()

            val batch = firestore.batch()
            snapshot.documents.forEach { doc ->
                batch.update(doc.reference, "isRead", true)
            }
            batch.commit().await()

            Log.d(TAG, "Marked ${snapshot.documents.size} notifications as read for user $userId")
            Resource.Success(Unit)

            Resource.Success(Unit)
        } catch (e: Exception) {
            Resource.Error("Failed to mark notifications as read: ${e.message}")
        }
    }
}