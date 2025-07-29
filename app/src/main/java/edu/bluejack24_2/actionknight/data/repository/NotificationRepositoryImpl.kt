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

    override suspend fun getNotifications(userId: String): Resource<List<Notification>> {
        return try {
            val snapshot = firestore.collection("notifications")
                .whereEqualTo("userId", userId)
                .get()
                .await()

            val notifications = snapshot.documents.mapNotNull { doc ->
                doc.toObject(Notification::class.java)?.copy(
                    notificationId = doc.id
                )
            }.sortedByDescending { it.timestamp.toDate() }

            Resource.Success(notifications)
        } catch (e: Exception) {
            Resource.Error("Failed to load notifications: ${e.message}")
        }
    }

    override suspend fun createNotification(notification: Notification): Resource<Unit> {
        return try {
            firestore.collection("notifications")
                .add(notification)
                .await()

            Resource.Success(Unit)
        } catch (e: Exception) {
            Resource.Error("Failed to create notification: ${e.message}")
        }
    }

    override suspend fun markNotificationsAsRead(userId: String): Resource<Unit> {
        return try {
            val snapshot = firestore.collection("notifications")
                .whereEqualTo("userId", userId)
                .whereEqualTo("read", false)
                .get()
                .await()

            val batch = firestore.batch()
            snapshot.documents.forEach { doc ->
                batch.update(doc.reference, "read", true)
            }
            batch.commit().await()

            Resource.Success(Unit)

            Resource.Success(Unit)
        } catch (e: Exception) {
            Resource.Error("Failed to mark notifications as read: ${e.message}")
        }
    }
}