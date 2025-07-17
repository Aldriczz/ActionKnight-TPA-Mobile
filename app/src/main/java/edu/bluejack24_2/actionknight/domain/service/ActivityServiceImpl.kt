package edu.bluejack24_2.actionknight.domain.service

import android.net.Uri
import com.google.firebase.Timestamp
import edu.bluejack24_2.actionknight.data.model.Activity
import edu.bluejack24_2.actionknight.data.model.ActivityMembers
import edu.bluejack24_2.actionknight.data.model.Resource
import edu.bluejack24_2.actionknight.domain.contract.ActivityService
import edu.bluejack24_2.actionknight.domain.contract.CloudinaryService
import edu.bluejack24_2.actionknight.domain.contract.UserService
import edu.bluejack24_2.actionknight.domain.repository.ActivityRepository
import kotlinx.coroutines.tasks.await
import java.util.UUID
import javax.inject.Inject

class ActivityServiceImpl @Inject constructor(
    private val userService: UserService,
    private val cloudinaryService: CloudinaryService,
    private val repository: ActivityRepository
) : ActivityService {

    override suspend fun createActivity(
        name: String,
        pictureUri: Uri,
        location: String,
        startDateTime: Timestamp,
        endDateTime: Timestamp,
        description: String,
        briefDescription: String,
        goals: String,
        qualifications: String,
        pointRewards: Int,
    ): Resource<Activity> {
        var creatorId =  userService.getCurrentUserInfo().data?.userId
        if(creatorId == null){
            creatorId = "anonymous"
        }
        val pictureUrl = cloudinaryService.uploadImageToCloudinary(pictureUri) ?: ""
        val newActivity = Activity(
            activtyId = UUID.randomUUID().toString(),
            name = name,
            creatorId = creatorId,
            pictureUrl = pictureUrl,
            location = location,
            startDatetime = startDateTime,
            endDatetime = endDateTime,
            description = description,
            briefDescription = briefDescription,
            goals = goals,
            qualifications = qualifications,
            pointRewards = pointRewards,
            score = pointRewards,
            status = "pending"
        )
        return repository.createActivity(newActivity)
    }

    override suspend fun getActivities(): Resource<List<Activity>> {
        return repository.getActivities()
    }

    override suspend fun getActivityById(activityId: String): Resource<Activity> {
        return repository.getActivityById(activityId)
    }

    override suspend fun joinActivity(activityId : String): Resource<ActivityMembers> {
        val activityMember = ActivityMembers(
            activityMemberId = UUID.randomUUID().toString(),
            activityId = activityId
        )
        return repository.joinActivity(activityMember)
    }

    override suspend fun leaveActivity(
        activityid: String
    ): Resource<String> {
        return repository.leaveActivity(activityid)
    }
}