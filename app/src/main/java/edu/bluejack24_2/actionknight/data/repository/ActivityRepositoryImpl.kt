package edu.bluejack24_2.actionknight.data.repository

import android.util.Log
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import edu.bluejack24_2.actionknight.data.model.Activity
import edu.bluejack24_2.actionknight.data.model.ActivityGroup
import edu.bluejack24_2.actionknight.data.model.ActivityMembers
import edu.bluejack24_2.actionknight.data.model.Resource
import edu.bluejack24_2.actionknight.data.model.ScoreRecord
import edu.bluejack24_2.actionknight.data.model.User
import edu.bluejack24_2.actionknight.domain.contract.NotificationService
import edu.bluejack24_2.actionknight.domain.repository.ActivityRepository
import edu.bluejack24_2.actionknight.domain.repository.UserRepository
import edu.bluejack24_2.actionknight.domain.service.notification.ActivityNotificationScheduler
import edu.bluejack24_2.actionknight.worker.ActivityNotificationWorker
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

class ActivityRepositoryImpl @Inject constructor(
    private val firestore: FirebaseFirestore,
    private val auth: FirebaseAuth,
    private val userRepository: UserRepository,
    private val notificationService: NotificationService
) : ActivityRepository{

    override suspend fun createActivity(activity : Activity): Resource<Activity> {
        return try {
            firestore.collection("activities")
                .document(activity.activtyId)
                .set(activity)
                .await()
            notificationService.createNotification(activityId = activity.activtyId,
                auth.currentUser!!.uid,
                "Successfully request new activity '${activity.name}'!",
                ActivityNotificationWorker.NOTIFICATION_TYPE_CREATED,
                activity.name)
            Resource.Success(activity)
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Error creating user profile")
        }
    }

    override suspend fun updateActivity(activity: Activity): Resource<Unit> {
        return try {
            firestore.collection("activities")
                .document(activity.activtyId)
                .set(activity)
                .await()
            Resource.Success(Unit)
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Error updating user profile")
        }
    }

    override suspend fun getActivities(): Resource<List<Activity>> {
        return try {
            val documents = firestore.collection("activities").whereEqualTo("status", "approved")
                .get()
                .await()

            var activities = documents.map { document ->
                document.toObject(Activity::class.java)
            }

            val userId = auth.currentUser?.uid
            if (userId != null) {
                activities = activities.map { activity ->
                    val hasJoined = isCurrentUserActivityMember(activity.activtyId, userId)
                    activity.copy(joined = hasJoined)
                }
            }

            Resource.Success(activities)
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Error fetching activities")
        }
    }

    override suspend fun getActivityById(uid: String): Resource<Activity> {
        return try {
            val document = firestore.collection("activities")
                .document(uid)
                .get()
                .await()

            val userId = auth.currentUser?.uid
            if (userId == null) {
                Resource.Error<String>("User unauthorized!")
            }

            if (document.exists()) {
                val activity = document.toObject(Activity::class.java)
                activity?.let {
                    it.joined = isCurrentUserActivityMember(it.activtyId, userId!!)
                    Resource.Success(it)
                } ?: Resource.Error("Failed to parse activity data")
            } else {
                Resource.Error("Activity not found")
            }
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Error fetching activities")
        }
    }

    override suspend fun joinActivity(activityMembers : ActivityMembers): Resource<ActivityMembers> {
        return try {
            val userId = auth.currentUser?.uid
            if(userId == null){
                Resource.Error<String>("Unauthorized user!")
            }
            activityMembers.userId = userId!!

            firestore.collection("activityMembers")
                .document(activityMembers.activityMemberId)
                .set(activityMembers)
                .await()
            Resource.Success(activityMembers)
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Error creating user profile")
        }
    }

    override suspend fun leaveActivity(activityId: String): Resource<String> {
        return try {
            val userId = auth.currentUser?.uid
            if(userId == null){
                Resource.Error<String>("Unauthorized user!")
            }
            val snapshot = firestore.collection("activityMembers")
                .whereEqualTo("activityId", activityId)
                .whereEqualTo("userId", userId)
                .get()
                .await()

            for (document in snapshot.documents) {
                document.reference.delete().await()
            }

            Resource.Success("User removed from activity.")
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Error removing user from activity")
        }
    }

        override suspend fun kickUserFromActivity(activityId: String, userId: String): Resource<String> {
        return try {
            val currentUserId = auth.currentUser?.uid
            if(currentUserId == null){
                return Resource.Error("Unauthorized user!")
            }

            if (currentUserId == userId) {
                return Resource.Error("You cannot kick yourself from the activity")
            }

            val activityDoc = firestore.collection("activities").document(activityId).get().await()
            if (!activityDoc.exists()) {
                return Resource.Error("Activity not found")
            }

            val activity = activityDoc.toObject(Activity::class.java)
            if (activity?.creatorId != currentUserId) {
                return Resource.Error("Only activity creator can kick users")
            }
            val snapshot = firestore.collection("activityMembers")
                .whereEqualTo("activityId", activityId)
                .whereEqualTo("userId", userId)
                .get()
                .await()

            if (snapshot.isEmpty) {
                return Resource.Error("User is not a member of this activity")
            }

            for (document in snapshot.documents) {
                document.reference.delete().await()
            }

            Resource.Success("User kicked from activity successfully")
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Error kicking user from activity")
        }
    }

    override suspend fun getActivityMembers(activityId: String): Resource<List<ActivityMembers>> {
        return try {
            val activityMembersSnapshot = firestore.collection("activityMembers")
                .whereEqualTo("activityId", activityId)
                .get()
                .await()

            if (!activityMembersSnapshot.isEmpty) {
                val members = activityMembersSnapshot.documents.mapNotNull { document ->
                    document.toObject(ActivityMembers::class.java)
                }
                Resource.Success(members)
            } else {
                Resource.Error("No members found for this activity")
            }
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Error getting activity members")
        }
    }

    override suspend fun joinActivityGroup(activityId: String, groupNumber: Int): Resource<String> {
        return try {
            val userId = auth.currentUser?.uid
            if (userId == null) {
                return Resource.Error("Unauthorized user!")
            }

            val snapshot = firestore.collection("activityMembers")
                .whereEqualTo("activityId", activityId)
                .whereEqualTo("userId", userId)
                .get().await()

            if(snapshot.isEmpty){
                return Resource.Error("User is not a member")
            }

            val document = snapshot.documents.first()
            document.reference.update("groupNumber", groupNumber).await()

            Resource.Success("Joined group successfully")

        } catch (e: Exception) {
            Resource.Error(e.message ?: "Error joining activity group")
        }
    }


    override suspend fun uploadReport(activityGroup: ActivityGroup): Resource<String> {
        return try {
            val userId = auth.currentUser?.uid
            if (userId == null) {
                return Resource.Error("Unauthorized user!")
            }

            val documentId = "${activityGroup.activtyId}_${activityGroup.groupNumber}"

            firestore.collection("activityGroups")
                .document(documentId)
                .set(activityGroup)
                .await()

            Resource.Success("Created activity group report successfully")
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Error uploading report")
        }
    }

    override suspend fun leaveActivityGroup(activityId: String): Resource<String> {
        return try {
            val userId = auth.currentUser?.uid
            if (userId == null) {
                return Resource.Error("Unauthorized user!")
            }

            val snapshot = firestore.collection("activityMembers")
                .whereEqualTo("activityId", activityId)
                .whereEqualTo("userId", userId)
                .get().await()

            if(snapshot.isEmpty){
                return Resource.Error("User is not a member")
            }

            val document = snapshot.documents.first()
            document.reference.update("groupNumber", 0).await()

            Resource.Success("Left group successfully")

        } catch (e: Exception) {
            Resource.Error(e.message ?: "Error leaving activity group")
        }
    }

    override suspend fun getUserGroup(activityId: String, userId: String): Resource<Int> {
        return try {
            val snapshot = firestore.collection("activityMembers")
                .whereEqualTo("activityId", activityId)
                .whereEqualTo("userId", userId)
                .get()
                .await()

            if(snapshot.isEmpty){
                return Resource.Error("User is not a member")
            }

            val document = snapshot.documents.first()
            val groupNumber = document.get("groupNumber") as Long
            Resource.Success(groupNumber.toInt())
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Error getting user group")
        }
    }

    override suspend fun ensureUserInDefaultGroup(activityId: String, userId: String): Resource<String> {
        return try {
            val snapshot = firestore.collection("activityMembers")
                .whereEqualTo("activityId", activityId)
                .whereEqualTo("userId", userId)
                .get()
                .await()

            if(snapshot.isEmpty){
                return Resource.Error("User is not a member")
            }

            val document = snapshot.documents.first()
            val currentGroupNumber = document.getLong("groupNumber")?.toInt() ?: 0
            
            if (currentGroupNumber == 0) {
                Resource.Success("User is already in default group")
            } else {
                Resource.Success("User has specific group assignment")
            }
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Error ensuring user in default group")
        }
    }

    override suspend fun getPendingActivities(): Resource<List<Activity>> {
        return try {
            val snapshot = firestore.collection("activities")
                .whereEqualTo("status", "pending")
                .get()
                .await()

            val activities = snapshot.documents.mapNotNull { doc ->
                doc.toObject(Activity::class.java)?.copy(activtyId = doc.id)
            }

            Resource.Success(activities)
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Failed to fetch pending activities")
        }
    }

    override suspend fun getPendingActivitiesByCreatorId(creatorId : String): Resource<List<Activity>> {
        return try {
            val snapshot = firestore.collection("activities")
                .whereEqualTo("status", "pending")
                .whereEqualTo("creatorId", creatorId)
                .get()
                .await()

            val activities = snapshot.documents.mapNotNull { doc ->
                doc.toObject(Activity::class.java)?.copy(activtyId = doc.id)
            }

            Resource.Success(activities)
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Failed to fetch pending activities")
        }
    }

    override suspend fun approveActivity(activityId: String): Resource<Unit> {
        return try {
            firestore.collection("activities")
                .document(activityId)
                .update("status", "approved")
                .await()

            Resource.Success(Unit)
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Failed to approve activity")
        }
    }

    override suspend fun rejectActivity(activityId: String): Resource<Unit> {
        return try {
            firestore.collection("activities")
                .document(activityId)
                .update("status", "rejected")
                .await()

            Resource.Success(Unit)
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Failed to reject activity")
        }
    }

    override suspend fun getActivitiesByDateRange(
        startDate: Timestamp,
        endDate: Timestamp
    ): Resource<List<Activity>> {
        return try {
            Log.d("ActivityRepository", "Querying activities between ${startDate.toDate()} and ${endDate.toDate()}")

            val querySnapshot = firestore.collection("activities")
                .whereEqualTo("status", "approved")
                .get()
                .await()

            val activities = querySnapshot.mapNotNull { document ->
                try {
                    val activity = document.toObject(Activity::class.java)
                    val activityWithId = activity.copy(activtyId = document.id)
                    
                    val activityDate = activityWithId.startDatetime
                    if (activityDate != null && 
                        activityDate.seconds >= startDate.seconds && 
                        activityDate.seconds < endDate.seconds) {
                        activityWithId
                    } else {
                        null
                    }
                } catch (e: Exception) {
                    Log.w("ActivityRepository", "Failed to parse activity: ${document.id}", e)
                    null
                }
            }

            val userId = auth.currentUser?.uid
            if (userId != null) {
                activities.forEach { activity ->
                    activity.joined = isCurrentUserActivityMember(activity.activtyId, userId)
                }
            }

            Resource.Success(activities)
        } catch (e: Exception) {
            Log.e("ActivityRepository", "Error fetching activities by date range", e)
            Resource.Error(e.message ?: "Error fetching activities for date range")
        }
    }


    private suspend fun isCurrentUserActivityMember(activityId : String, userId : String) : Boolean{
        val queryResult = firestore.collection("activityMembers")
            .whereEqualTo("activityId", activityId)
            .whereEqualTo("userId", userId)
            .get()
            .await()
        return !queryResult.isEmpty
    }

    override suspend fun getActivityGroups(activityId: String): Resource<List<ActivityGroup>> {
        return try {
            val snapshot = firestore.collection("activityGroups")
                .whereEqualTo("activtyId", activityId)
                .get()
                .await()

            val activityGroups = snapshot.documents.mapNotNull { doc ->
                doc.toObject(ActivityGroup::class.java)
            }

            Resource.Success(activityGroups)
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Failed to fetch activity groups")
        }
    }

    override suspend fun approveReport(activityId: String, groupNumber: Int): Resource<String> {
        return try {
            val activityGroupsSnapshot = firestore.collection("activityGroups")
                .whereEqualTo("activtyId", activityId)
                .whereEqualTo("groupNumber", groupNumber)
                .get().await()

            if (activityGroupsSnapshot.isEmpty) {
                return Resource.Error("No report found")
            }

            val document = activityGroupsSnapshot.documents.first()
            document.reference.update("accepted", true).await()

            val activityMembersResult = getActivityMembers(activityId)
            if (activityMembersResult !is Resource.Success) {
                return Resource.Error("Failed to get activity members")
            }

            val groupMembers = activityMembersResult.data?.filter { member ->
                member.groupNumber == groupNumber
            }

            if (groupMembers!!.isEmpty()) {
                return Resource.Error("No members found in group $groupNumber")
            }

            val activitySnapshot = getActivityById(activityId).data
            val pointRewards = activitySnapshot?.pointRewards ?: 0

            var successCount = 0
            val currentTimestamp = System.currentTimeMillis()
            groupMembers.forEach { member ->
                val userId = member.userId

                when(val userResult = userRepository.getUserById(userId)) {
                    is Resource.Success -> {
                        val user = userResult.data
                        if (user != null) {
                            user.score += pointRewards
                            user.points += pointRewards
                            user.activitiesCompleted += 1

                            when(userRepository.updateUser(user)) {
                                is Resource.Success -> {
                                    try {
                                        val scoreRecord = ScoreRecord(
                                            userId = userId,
                                            pointsObtained = pointRewards,
                                            timestamp = currentTimestamp
                                        )

                                        firestore.collection("scoreRecords")
                                            .document(scoreRecord.recordId)
                                            .set(scoreRecord)
                                            .await()

                                        successCount++
                                        Log.d("debug", "Created ScoreRecord for user $userId: +$pointRewards points")
                                    } catch (e: Exception) {
                                        Log.e("debug", "Failed to create ScoreRecord for user $userId", e)
                                    }
                                }
                                is Resource.Error -> {
                                }
                                else -> {
                                }
                            }
                            notificationService.createNotification(activityId = activityId, user.userId, "Your report have been accepted!",
                                ActivityNotificationWorker.NOTIFICATION_TYPE_REPORT_ACCEPTED, activitySnapshot!!.name)
                        } else {
                            Log.e("debug", "User data is null for userId: $userId")
                        }
                    }
                    is Resource.Error -> {
                        Log.e("debug", "Failed to get user for userId: $userId - ${userResult.message}")
                    }
                    else -> {
                        Log.w("debug", "Unexpected result when getting user for userId: $userId")
                    }
                }
            }
            Log.d("debug","awarded points to $successCount users")

            Resource.Success("Accepted report and awarded $pointRewards points to $successCount out of ${groupMembers.size} users")
        } catch (e: Exception) {
            Log.e("debug", "Error approving report and awarding points", e)
            Resource.Error(e.message ?: "Error approving report and awarding points")
        }
    }

    override suspend fun getCompletedActivities(): Resource<List<Activity>> {
        return try {
            val currentTime = Timestamp.now()

            val documents = firestore.collection("activities")
                .whereEqualTo("status", "approved")
                .get()
                .await()

            val allActivities = documents.map { document ->
                document.toObject(Activity::class.java)
            }
            

            var activities = allActivities.filter { activity ->
                
                if (activity.endDatetime == null || activity.startDatetime == null) {
                    return@filter false
                }
                
                val currentTimeMillis = currentTime.toDate().time
                val startTimeMillis = activity.startDatetime.toDate().time
                val endTimeMillis = activity.endDatetime.toDate().time
                
                val isCompleted = currentTimeMillis > endTimeMillis
                val isOngoing = currentTimeMillis >= startTimeMillis && currentTimeMillis <= endTimeMillis
                val isFuture = currentTimeMillis < startTimeMillis

                isCompleted
            }.sortedByDescending { activity ->
                activity.endDatetime.seconds
            }
            
            val userId = auth.currentUser?.uid
            if (userId != null) {
                activities = activities.map { activity ->
                    val hasJoined = isCurrentUserActivityMember(activity.activtyId, userId)
                    activity.copy(joined = hasJoined)
                }
            }

            Resource.Success(activities)
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Error fetching completed activities")
        }
    }

    override suspend fun getActivityReportPhotosList(activityId: String): Resource<List<String>> {
        return try {
            val snapshot = firestore.collection("activityGroups")
                .whereEqualTo("activtyId", activityId)
                .get()
                .await()

            if (snapshot.isEmpty) {
                return Resource.Success(emptyList())
            }

            val photoUrls = snapshot.documents.mapNotNull { doc ->
                doc.toObject(ActivityGroup::class.java)?.photoUrl?.takeIf { it.isNotEmpty() }
            }

            Resource.Success(photoUrls)
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Error retrieving activity report photos list")
        }
    }
}