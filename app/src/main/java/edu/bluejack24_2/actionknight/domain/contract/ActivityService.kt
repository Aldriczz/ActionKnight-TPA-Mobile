package edu.bluejack24_2.actionknight.domain.contract

import android.net.Uri
import com.google.firebase.Timestamp
import edu.bluejack24_2.actionknight.data.model.Activity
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
        pointRewards : Int
    ) : Resource<Activity>

    suspend fun getActivities(): Resource<List<Activity>>
    suspend fun getActivityById(activityId: String): Resource<Activity>
}