package edu.bluejack24_2.actionknight.domain.repository

import android.util.Log
import com.google.firebase.auth.FirebaseUser
import edu.bluejack24_2.actionknight.data.model.Activity
import edu.bluejack24_2.actionknight.data.model.ActivityGroup
import edu.bluejack24_2.actionknight.data.model.ActivityMembers
import edu.bluejack24_2.actionknight.data.model.Resource
import edu.bluejack24_2.actionknight.data.model.User
import kotlinx.coroutines.tasks.await

interface ActivityRepository {

    suspend fun createActivity(activity : Activity): Resource<Activity>

    suspend fun updateActivity(activity: Activity): Resource<Unit>

    suspend fun getActivities(): Resource<List<Activity>>

    suspend fun getActivityById(uid: String): Resource<Activity>

    suspend fun joinActivity(activityMember : ActivityMembers): Resource<ActivityMembers>

    suspend fun leaveActivity(activityid : String): Resource<String>

    suspend fun kickUserFromActivity(activityId: String, userId: String): Resource<String>

    suspend fun getActivityMembers(activityId : String): Resource<List<ActivityMembers>>

    suspend fun joinActivityGroup(activityId : String, groupNumber: Int): Resource<String>

    suspend fun leaveActivityGroup(activityId: String) : Resource<String>

    suspend fun getUserGroup(activityId: String, userId: String): Resource<Int>

    suspend fun ensureUserInDefaultGroup(activityId: String, userId: String): Resource<String>

    suspend fun uploadReport(activityGroup: ActivityGroup): Resource<String>
    suspend fun approveReport(activityId: String, groupNumber: Int): Resource<String>
    suspend fun getPendingActivities(): Resource<List<Activity>>
    suspend fun getPendingActivitiesByCreatorId(creatorId : String): Resource<List<Activity>>
    suspend fun approveActivity(activityId: String): Resource<Unit>
    suspend fun rejectActivity(activityId: String): Resource<Unit>

    suspend fun getActivitiesByDateRange(startDate: com.google.firebase.Timestamp, endDate: com.google.firebase.Timestamp): Resource<List<Activity>>

    suspend fun getCompletedActivities(): Resource<List<Activity>>

    suspend fun getActivityGroups(activityId: String): Resource<List<ActivityGroup>>
    suspend fun getActivityReportPhotosList(activityId: String): Resource<List<String>>
}