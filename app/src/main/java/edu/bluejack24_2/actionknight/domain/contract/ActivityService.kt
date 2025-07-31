package edu.bluejack24_2.actionknight.domain.contract

import android.net.Uri
import com.google.firebase.Timestamp
import edu.bluejack24_2.actionknight.data.dto.ActivityMemberDTO
import edu.bluejack24_2.actionknight.data.model.Activity
import edu.bluejack24_2.actionknight.data.model.ActivityGroup
import edu.bluejack24_2.actionknight.data.model.ActivityMembers
import edu.bluejack24_2.actionknight.data.model.Resource

interface ActivityService {
    suspend fun createActivity(
        name : String, pictureUri : Uri,
        location : String,
        startDateTime: Timestamp,
        endDateTime: Timestamp,
        description : String,
        briefDescription : String,
        goals : String,
        qualifications : String,
        pointRewards : Int,
        maxMember: Int,
        maxGroup: Int
    ) : Resource<Activity>

    suspend fun getActivities(): Resource<List<Activity>>
    suspend fun getActivityById(activityId: String): Pair<Resource<Activity>, Resource<List<ActivityGroup>>>

    suspend fun joinActivity(activityId: String): Resource<ActivityMembers>
    suspend fun leaveActivity(activityid : String): Resource<String>
    suspend fun kickUserFromActivity(activityId: String, userId: String): Resource<String>

    suspend fun getActivityMembers(activityid : String): Resource<List<ActivityMemberDTO>>
    suspend fun joinActivityGroup(activityId : String, groupNumber: Int): Resource<String>
    suspend fun leaveActivityGroup(activityId: String) : Resource<String>
    suspend fun getUserGroup(activityId: String, userId: String): Resource<Int>
    suspend fun ensureUserInDefaultGroup(activityId: String, userId: String): Resource<String>

    suspend fun uploadActivityReport(activityId: String, pdfUri:Uri, photoUri: Uri, groupNumber: Int): Resource<String>
    suspend fun acceptReport(activityId: String, groupNumber: Int): Resource<String>

    suspend fun getPendingActivities(): Resource<List<Activity>>
    suspend fun getPendingActivitiesByCreatorId(): Resource<List<Activity>>
    suspend fun approveActivity(activityId: String): Resource<Unit>
    suspend fun rejectActivity(activityId: String): Resource<Unit>
    
    suspend fun getActivitiesByDate(date: com.google.firebase.Timestamp): Resource<List<Activity>>
    
    suspend fun getCompletedActivities(): Resource<List<Activity>>
    suspend fun getActivityReportPhotosList(activityId: String): Resource<List<String>>
    suspend fun getActivityGroups(activityId: String): Resource<List<ActivityGroup>>
}