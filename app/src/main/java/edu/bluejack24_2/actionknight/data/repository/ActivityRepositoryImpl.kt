package edu.bluejack24_2.actionknight.data.repository

import com.google.firebase.firestore.FirebaseFirestore
import edu.bluejack24_2.actionknight.data.model.Activity
import edu.bluejack24_2.actionknight.data.model.Resource
import edu.bluejack24_2.actionknight.data.model.User
import edu.bluejack24_2.actionknight.domain.repository.ActivityRepository
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

class ActivtiyRepositoryImpl @Inject constructor(
    private val firestore: FirebaseFirestore
) : ActivityRepository{

    override suspend fun createActivity(activity : Activity): Resource<Activity> {
        return try {
            firestore.collection("activities")
                .document(activity.activtyId)
                .set(activity)
                .await()
            Resource.Success(activity)
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Error creating user profile")
        }
    }

    override suspend fun getActivities(): Resource<List<Activity>> {
        return try {
            val documents = firestore.collection("activities")
                .get()
                .await()

            val activities = documents.map { document ->
                document.toObject(Activity::class.java)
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


            if (document.exists()) {
                val activity = document.toObject(Activity::class.java)
                activity?.let {
                    Resource.Success(it)
                } ?: Resource.Error("Failed to parse activity data")
            } else {
                Resource.Error("Activity not found")
            }
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Error fetching activities")
        }
    }

}