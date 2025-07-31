package edu.bluejack24_2.actionknight.domain.service

import android.net.Uri
import com.google.firebase.Timestamp
import edu.bluejack24_2.actionknight.data.dto.ActivityMemberDTO
import edu.bluejack24_2.actionknight.data.model.Activity
import edu.bluejack24_2.actionknight.data.model.ActivityGroup
import edu.bluejack24_2.actionknight.data.model.ActivityMembers
import edu.bluejack24_2.actionknight.data.model.Resource
import edu.bluejack24_2.actionknight.data.model.User
import edu.bluejack24_2.actionknight.domain.contract.ActivityService
import edu.bluejack24_2.actionknight.domain.contract.CloudinaryService
import edu.bluejack24_2.actionknight.domain.contract.NotificationService
import edu.bluejack24_2.actionknight.domain.contract.UserService
import edu.bluejack24_2.actionknight.domain.repository.ActivityRepository
import edu.bluejack24_2.actionknight.domain.repository.UserRepository
import edu.bluejack24_2.actionknight.domain.service.notification.ActivityNotificationScheduler
import kotlinx.coroutines.tasks.await
import java.util.UUID
import javax.inject.Inject

class ActivityServiceImpl @Inject constructor(
    private val userService: UserService,
    private val cloudinaryService: CloudinaryService,
    private val repository: ActivityRepository,
    private val userRepository: UserRepository,
    private val notificationService : NotificationService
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
        maxMember: Int,
        maxGroup: Int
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
            status = "pending",
            maxMember = maxMember,
            maxGroup = maxGroup
        )
        joinActivity(newActivity.activtyId)
        return repository.createActivity(newActivity)
    }

    override suspend fun getActivities(): Resource<List<Activity>> {
        val activitiesResource = repository.getActivities()

        return when (activitiesResource) {
            is Resource.Success -> {
                val activities = activitiesResource.data ?: emptyList()

                for (activity in activities) {
                    val userResource = userRepository.getUserById(activity.creatorId)

                    if (userResource is Resource.Success) {
                        activity.creator = userResource.data
                    } else {
                        activity.creator = null
                    }
                }
                Resource.Success(activities)
            }
            is Resource.Error -> {
                Resource.Error(activitiesResource.message ?: "Unknown error")
            }
            is Resource.Loading -> {
                Resource.Loading()
            }
        }
    }


    override suspend fun getActivityById(activityId: String): Pair<Resource<Activity>, Resource<List<ActivityGroup>>> {
        val activityResource = repository.getActivityById(activityId)
        val activityGroupsResource = repository.getActivityGroups(activityId)

        val processedActivityResource = when (activityResource) {
            is Resource.Success -> {
                val activity = activityResource.data

                if (activity != null) {
                    val userResource = userRepository.getUserById(activity.creatorId)

                    if (userResource is Resource.Success) {
                        activity.creator = userResource.data
                    } else {
                        activity.creator = null
                    }
                    Resource.Success(activity)
                } else {
                    Resource.Error("Activity not found")
                }
            }
            is Resource.Error -> {
                Resource.Error(activityResource.message ?: "Unknown error")
            }
            is Resource.Loading -> {
                Resource.Loading()
            }
        }

        return Pair(processedActivityResource, activityGroupsResource)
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

    override suspend fun kickUserFromActivity(activityId: String, userId: String): Resource<String> {
        return repository.kickUserFromActivity(activityId, userId)
    }

    override suspend fun getActivityMembers(activityId: String): Resource<List<ActivityMemberDTO>> {
        val activityMembers = repository.getActivityMembers(activityId)

        return when (activityMembers) {
            is Resource.Success -> {
                val activityMembersData = activityMembers.data ?: emptyList()

                val activityMembersUserData = mutableListOf<ActivityMemberDTO>()

                for (activityMemberData in activityMembersData) {
                    val userResource = userRepository.getUserById(activityMemberData.userId)

                    if (userResource is Resource.Success && userResource.data != null) {
                        activityMembersUserData.add(ActivityMemberDTO(
                            user = userResource.data,
                            activityMemberId = activityMemberData.activityMemberId,
                            activityId = activityMemberData.activityId,
                            groupNumber = activityMemberData.groupNumber,
                        ))
                    }
                }

                Resource.Success(activityMembersUserData)
            }
            is Resource.Error -> {
                Resource.Error(activityMembers.message ?: "Unknown error")
            }
            is Resource.Loading -> {
                Resource.Loading()
            }
        }
    }

    override suspend fun joinActivityGroup(
        activityId: String,
        groupNumber: Int
    ): Resource<String> {
        return repository.joinActivityGroup(activityId, groupNumber)
    }

    override suspend fun leaveActivityGroup(
        activityId: String,
    ): Resource<String> {
        return repository.leaveActivityGroup(activityId)
    }

    override suspend fun getUserGroup(activityId: String, userId: String): Resource<Int> {
        return repository.getUserGroup(activityId, userId)
    }

    override suspend fun ensureUserInDefaultGroup(activityId: String, userId: String): Resource<String> {
        return repository.ensureUserInDefaultGroup(activityId, userId)
    }

    override suspend fun uploadActivityReport(
        activityId: String,
        pdfUri: Uri,
        photoUri: Uri,
        groupNumber: Int
    ): Resource<String> {
        val reportUrl:String = cloudinaryService.uploadPdfToCloudinary(pdfUri) ?: ""
        val photoUrl:String = cloudinaryService.uploadImageToCloudinary(photoUri) ?: ""

        return repository.uploadReport(ActivityGroup(
            activtyId = activityId,
            groupNumber = groupNumber,
            reportUrl = reportUrl,
            photoUrl = photoUrl
        ))
    }

    override suspend fun getPendingActivities(): Resource<List<Activity>> {
        return repository.getPendingActivities()
    }

    override suspend fun getPendingActivitiesByCreatorId(): Resource<List<Activity>> {
        val currentUserId = userService.getCurrentUser()?.uid
        if(currentUserId == null){
            return Resource.Error("Must Login")
        }
        val activitiesResource = repository.getPendingActivitiesByCreatorId(currentUserId)

        return when (activitiesResource) {
            is Resource.Success -> {
                val activities = activitiesResource.data ?: emptyList()

                val userResource = userRepository.getUserById(currentUserId)

                for (activity in activities) {
                    if (userResource is Resource.Success) {
                        activity.creator = userResource.data
                    }
                }
                Resource.Success(activities)
            }
            is Resource.Error -> {
                Resource.Error(activitiesResource.message ?: "Unknown error")
            }
            is Resource.Loading -> {
                Resource.Loading()
            }
        }
    }

    override suspend fun approveActivity(activityId: String): Resource<Unit> {
        return when (val result = repository.approveActivity(activityId)) {
            is Resource.Success -> {
                val activityResult = getActivityById(activityId)
                val activity = activityResult.first.data
                
                if (activity == null) {
                    return Resource.Error("Activity not found")
                }
                
                val creatorUserResult = userRepository.getUserById(activity.creatorId)
                if (creatorUserResult !is Resource.Success || creatorUserResult.data == null) {
                    return Resource.Error("Creator user not found")
                }
                
                val creatorUser = creatorUserResult.data.copy()
                creatorUser.activitiesCreated += 1

                val updateResult = userService.updateUser(creatorUser)
                if (updateResult !is Resource.Success) {
                    return Resource.Error("Failed to update user: ${updateResult.message}")
                }
                
                notificationService.createNotification(
                    activityId = activityId,
                    creatorUser.userId,
                    "Your activity have been approved!",
                    "created_accepted",
                    activity.name
                )

                Resource.Success(Unit)
            }
            is Resource.Error -> result
            is Resource.Loading -> result
        }
    }

    override suspend fun rejectActivity(activityId: String): Resource<Unit> {
        return repository.rejectActivity(activityId)
    }

    override suspend fun getActivitiesByDate(date: Timestamp): Resource<List<Activity>> {
        val calendar = java.util.Calendar.getInstance()
        calendar.time = date.toDate()
        
        calendar.set(java.util.Calendar.HOUR_OF_DAY, 0)
        calendar.set(java.util.Calendar.MINUTE, 0)
        calendar.set(java.util.Calendar.SECOND, 0)
        calendar.set(java.util.Calendar.MILLISECOND, 0)
        val startOfDay = Timestamp(calendar.time)
        
        calendar.add(java.util.Calendar.DAY_OF_MONTH, 1)
        val startOfNextDay = Timestamp(calendar.time)

        val activitiesResource = repository.getActivitiesByDateRange(startOfDay, startOfNextDay)

        return when (activitiesResource) {
            is Resource.Success -> {
                val activities = activitiesResource.data ?: emptyList()

                for (activity in activities) {
                    val userResource = userRepository.getUserById(activity.creatorId)
                    if (userResource is Resource.Success) {
                        activity.creator = userResource.data
                    }
                }
                Resource.Success(activities)
            }
            is Resource.Error -> {
                Resource.Error(activitiesResource.message ?: "Unknown error")
            }
            is Resource.Loading -> {
                Resource.Loading()
            }
        }
    }

    override suspend fun acceptReport(activityId: String, groupNumber: Int): Resource<String> {
        return repository.approveReport(activityId, groupNumber)
    }

    override suspend fun getCompletedActivities(): Resource<List<Activity>> {
        val activitiesResource = repository.getCompletedActivities()

        return when (activitiesResource) {
            is Resource.Success -> {
                val activities = activitiesResource.data ?: emptyList()

                for (activity in activities) {
                    val userResource = userRepository.getUserById(activity.creatorId)
                    if (userResource is Resource.Success) {
                        activity.creator = userResource.data
                    }
                }
                Resource.Success(activities)
            }
            is Resource.Error -> {
                Resource.Error(activitiesResource.message ?: "Unknown error")
            }
            is Resource.Loading -> {
                Resource.Loading()
            }
        }
    }

    override suspend fun getActivityReportPhotosList(activityId: String): Resource<List<String>> {
        return repository.getActivityReportPhotosList(activityId)
    }

    override suspend fun getActivityGroups(activityId: String): Resource<List<ActivityGroup>> {
        return repository.getActivityGroups(activityId)
    }
}