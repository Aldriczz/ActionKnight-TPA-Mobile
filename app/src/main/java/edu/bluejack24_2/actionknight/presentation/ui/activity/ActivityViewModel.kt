package edu.bluejack24_2.actionknight.presentation.ui.activity

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.util.Log
import android.widget.Toast
import androidx.core.content.FileProvider
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import edu.bluejack24_2.actionknight.data.dto.ActivityMemberDTO
import edu.bluejack24_2.actionknight.data.model.Activity
import edu.bluejack24_2.actionknight.data.model.ActivityGroup
import edu.bluejack24_2.actionknight.data.model.Resource
import edu.bluejack24_2.actionknight.data.model.User
import edu.bluejack24_2.actionknight.domain.contract.ActivityService
import edu.bluejack24_2.actionknight.domain.contract.UserService
import edu.bluejack24_2.actionknight.presentation.ui.state.UIState
import edu.bluejack24_2.actionknight.domain.service.notification.ActivityNotificationScheduler
import edu.bluejack24_2.actionknight.domain.contract.NotificationService
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.BufferedInputStream
import java.io.File
import java.io.FileOutputStream
import java.net.URL

@HiltViewModel
class ActivityViewModel @Inject constructor(
    private val activityService: ActivityService,
    val userService: UserService,
    private val notificationService: NotificationService
) : ViewModel(){

    private val _activity = MutableStateFlow<Activity?>(null)
    val activity: StateFlow<Activity?> = _activity.asStateFlow()

    private val _activityMembers = MutableStateFlow<List<ActivityMemberDTO>>(emptyList())
    val activityMembers: StateFlow<List<ActivityMemberDTO>> = _activityMembers.asStateFlow()

    private val _activityGroups = MutableStateFlow<List<ActivityGroup>>(emptyList())
    val activityGroups: StateFlow<List<ActivityGroup>> = _activityGroups.asStateFlow()

    private val _activityState = MutableStateFlow(UIState())
    val activityState: StateFlow<UIState> = _activityState.asStateFlow()

    private val _joinActivityState = MutableStateFlow(UIState())
    val joinActivityState: StateFlow<UIState> = _joinActivityState.asStateFlow()

    private val _joinGroupState = MutableStateFlow(UIState())
    val joinGroupState: StateFlow<UIState> = _joinGroupState.asStateFlow()

    private val _leaveGroupState = MutableStateFlow(UIState())
    val leaveGroupState: StateFlow<UIState> = _leaveGroupState.asStateFlow()

    private val _leaveActivityState = MutableStateFlow(UIState())
    val leaveActivityState: StateFlow<UIState> = _leaveActivityState.asStateFlow()

    private val _kickUserState = MutableStateFlow(UIState())
    val kickUserState: StateFlow<UIState> = _kickUserState.asStateFlow()

    private val _getActivityMembersState = MutableStateFlow(UIState())
    val getActivityMembersState: StateFlow<UIState> = _getActivityMembersState.asStateFlow()

    private val _submitReportState = MutableStateFlow(UIState())
    val submitReportState: StateFlow<UIState> = _submitReportState.asStateFlow()

    private val _acceptReportState = MutableStateFlow(UIState())
    val acceptReportState: StateFlow<UIState> = _acceptReportState.asStateFlow()

    private val _user = MutableStateFlow<User?>(null)
    val user: StateFlow<User?> = _user.asStateFlow()

    private val _userState = MutableStateFlow(UIState())
    val userState: StateFlow<UIState> = _userState.asStateFlow()

    private val _userGroupNumber = MutableStateFlow(0)
    val userGroupNumber: StateFlow<Int> = _userGroupNumber.asStateFlow()

    private val _getUserGroupState = MutableStateFlow(UIState())
    val getUserGroupState: StateFlow<UIState> = _getUserGroupState.asStateFlow()

    private val _activityPhotos = MutableStateFlow<List<String>>(emptyList())
    val activityPhotos: StateFlow<List<String>> = _activityPhotos.asStateFlow()

    private val _getPhotosState = MutableStateFlow(UIState())
    val getPhotosState: StateFlow<UIState> = _getPhotosState.asStateFlow()

    fun joinActivityGroup(activityId:String, groupNumber: Int){
        viewModelScope.launch {
            _joinGroupState.value = UIState(isLoading = true)

            when (val groupResult = activityService.joinActivityGroup(activityId, groupNumber)) {
                is Resource.Success -> {
                    _joinGroupState.value = UIState(isSuccess = true)
                }
                is Resource.Error -> {
                    _joinGroupState.value = UIState(errorMessage = groupResult.message)
                }
                is Resource.Loading -> {
                    _joinGroupState.value = UIState(isLoading = true)
                }
            }
        }
    }

    fun getActivityPhotos(activityId: String) {
        viewModelScope.launch {
            _getPhotosState.value = UIState(isLoading = true)

            when (val photosResult = activityService.getActivityReportPhotosList(activityId)) {
                is Resource.Success -> {
                    _activityPhotos.value = photosResult.data ?: emptyList()
                    _getPhotosState.value = UIState(isSuccess = true)
                }
                is Resource.Error -> {
                    _getPhotosState.value = UIState(errorMessage = photosResult.message)
                }
                is Resource.Loading -> {
                    _getPhotosState.value = UIState(isLoading = true)
                }
            }
        }
    }

    fun leaveActivityGroup(activityId:String){
        viewModelScope.launch {
            _leaveGroupState.value = UIState(isLoading = true)

            when (val groupResult = activityService.leaveActivityGroup(activityId)) {
                is Resource.Success -> {
                    _leaveGroupState.value = UIState(isSuccess = true)
                }
                is Resource.Error -> {
                    _leaveGroupState.value = UIState(errorMessage = groupResult.message)
                }
                is Resource.Loading -> {
                    _leaveGroupState.value = UIState(isLoading = true)
                }
            }
        }
    }

    fun getUserGroup(activityId: String, userId: String) {
        viewModelScope.launch {
            _getUserGroupState.value = UIState(isLoading = true)
            when (val groupResult = activityService.getUserGroup(activityId, userId)) {
                is Resource.Success -> {
                    _userGroupNumber.value = groupResult.data ?: 0
                    _getUserGroupState.value = UIState(isSuccess = true)
                }
                is Resource.Error -> {
                    _userGroupNumber.value = 0
                    Log.v("Resource Error, ActivityViewModel", groupResult.message ?: "Unknown error")
                    _getUserGroupState.value = UIState(errorMessage = groupResult.message)
                }
                is Resource.Loading -> {
                    _getUserGroupState.value = UIState(isLoading = true)
                }
            }
        }
    }

    fun getCurrentUserInfo(){
        viewModelScope.launch {
            _userState.value = UIState(isLoading = true)

            when (val userResult = userService.getCurrentUserInfo()) {
                is Resource.Success -> {
                    _user.value = userResult.data
                    _userState.value = UIState(isSuccess = true)
                }
                is Resource.Error -> {
                    _userState.value = UIState(errorMessage = userResult.message)
                }
                is Resource.Loading -> {
                    _userState.value = UIState(isLoading = true)
                }
            }
        }
    }


    fun getActivity(uid: String) {
        viewModelScope.launch {
            _activityState.value = UIState(isLoading = true)

            val (activityResult, activityGroupsResult) = activityService.getActivityById(uid)

            if (activityResult is Resource.Success && activityGroupsResult is Resource.Success) {
                _activity.value = activityResult.data
                _activityGroups.value = activityGroupsResult.data ?: emptyList()
                _activityState.value = UIState(isSuccess = true)
            } else {
                val errorMessage = when {
                    activityResult is Resource.Error -> activityResult.message
                    activityGroupsResult is Resource.Error -> activityGroupsResult.message
                    else -> "Unknown error occurred"
                }
                _activityState.value = UIState(errorMessage = errorMessage)
            }
        }
    }

    fun submitReportGroup(activityId: String, groupNumber: Int, pdfUri: Uri, photoUri: Uri){
        viewModelScope.launch {
            _submitReportState.value = UIState(isLoading = true)

            when (val reportResult = activityService.uploadActivityReport(activityId, pdfUri, photoUri, groupNumber)) {
                is Resource.Success -> {
                    _submitReportState.value = UIState(isSuccess = true)
                }
                is Resource.Error -> {
                    _submitReportState.value = UIState(errorMessage = reportResult.message)
                }
                is Resource.Loading -> {
                    _submitReportState.value = UIState(isLoading = true)
                }
            }
        }
    }

    fun joinActivity(activityId : String, context: Context){
        viewModelScope.launch {
            _joinActivityState.value = UIState(isLoading = true)

            when (val activityResult = activityService.joinActivity(activityId)) {
                is Resource.Success -> {
                    _joinActivityState.value = UIState(isSuccess = true)
                    _activity.value?.let { oldActivity ->
                        val updatedActivity = oldActivity.copy(joined = true)
                        _activity.value = updatedActivity

                        ActivityNotificationScheduler.scheduleActivityReminder(context, updatedActivity)
                    }
                }
                is Resource.Error -> {
                    _joinActivityState.value = UIState(errorMessage = activityResult.message)
                }
                is Resource.Loading -> {
                    _joinActivityState.value = UIState(isLoading = true)
                }
            }
        }
    }

    fun leaveActivity(activityId : String, context: Context){
        viewModelScope.launch {
            _leaveActivityState.value = UIState(isLoading = true)

            when (val activityResult = activityService.leaveActivity(activityId)) {
                is Resource.Success -> {
                    _leaveActivityState.value = UIState(isSuccess = true)
                    _activity.value?.let { oldActivity ->
                        _activity.value = oldActivity.copy(joined = false)

                        ActivityNotificationScheduler.cancelActivityReminder(context, activityId)
                    }
                    val user = userService.getCurrentUser()
                    _activityMembers.value = _activityMembers.value.filter { it.userId != user!!.uid }
                }
                is Resource.Error -> {
                    _leaveActivityState.value = UIState(errorMessage = activityResult.message)
                }
                is Resource.Loading -> {
                    _leaveActivityState.value = UIState(isLoading = true)
                }
            }
        }
    }

    fun kickUser(activityId: String, userId: String) {
        viewModelScope.launch {
            _kickUserState.value = UIState(isLoading = true)
            
            when (val result = activityService.kickUserFromActivity(activityId, userId)) {
                is Resource.Success -> {
                    _kickUserState.value = UIState(isSuccess = true)
                    _activityMembers.value = _activityMembers.value.filter { it.userId != userId }
                }
                is Resource.Error -> {
                    _kickUserState.value = UIState(errorMessage = result.message)
                }
                is Resource.Loading -> {
                    _kickUserState.value = UIState(isLoading = true)
                }
            }
        }
    }

    fun acceptReport(activityId: String, groupNumber: Int){
        viewModelScope.launch {
            _acceptReportState.value = UIState(isLoading = true)

            when (val groupResult = activityService.acceptReport(activityId, groupNumber)) {
                is Resource.Success -> {
                    _acceptReportState.value = UIState(isSuccess = true)

                    getActivityGroups(activityId)
                    getActivityMembers(activityId)

                    try {
                        val activity = _activity.value
                        val groupMembers = _activityMembers.value.filter { it.groupNumber == groupNumber }

                        if (activity != null && groupMembers.isNotEmpty()) {
                            groupMembers.forEach { member ->
                                notificationService.createNotification(
                                    activityId = activityId,
                                    userId = member.userId,
                                    message = "Your group report for '${activity.name}' has been accepted!",
                                    type = "created_accepted",
                                    activityName = activity.name
                                )
                            }
                        }
                    } catch (e: Exception) {
                        Log.e("ActivityViewModel", "Error creating accepted notifications: ${e.message}", e)
                    }
                }
                is Resource.Error -> {
                    _acceptReportState.value = UIState(errorMessage = groupResult.message)
                }
                is Resource.Loading -> {
                    _acceptReportState.value = UIState(isLoading = true)
                }
            }
        }
    }

    @SuppressLint("UseKtx")
    fun viewReport(reportUrl: String, context: Context) {
        try {
            val fileName = "actionknight_report.pdf"
            val file = File(context.cacheDir, fileName)

            CoroutineScope(Dispatchers.IO).launch {
                try {
                    val url = URL(reportUrl)
                    val connection = url.openConnection()
                    connection.connect()

                    val inputStream = BufferedInputStream(url.openStream())
                    val outputStream = FileOutputStream(file)

                    val data = ByteArray(1024)
                    var count: Int

                    while (inputStream.read(data).also { count = it } != -1) {
                        outputStream.write(data, 0, count)
                    }

                    outputStream.flush()
                    outputStream.close()
                    inputStream.close()

                    withContext(Dispatchers.Main) {
                        openPdfFile(file, context)
                    }
                } catch (e: Exception) {
                    Log.e("ActivityViewModel", "Download error: ${e.message}")
                }
            }
        } catch (e: Exception) {
            Log.e("ActivityViewModel", "Unexpected error: ${e.message}")
        }
    }

    fun openPdfFile(file: File, context: Context) {
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.provider",
            file
        )

        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, "application/pdf")
            flags = Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK
        }

        if (intent.resolveActivity(context.packageManager) != null) {
            context.startActivity(intent)
        } else {
            Toast.makeText(context, "No PDF viewer found", Toast.LENGTH_SHORT).show()
        }
    }

    fun getActivityMembers(activityId : String){
        viewModelScope.launch {
            _getActivityMembersState.value = UIState(isLoading = true)

            when (val activityMembersResult = activityService.getActivityMembers(activityId)) {
                is Resource.Success -> {
                    _activityMembers.value = activityMembersResult.data ?: emptyList()
                    _getActivityMembersState.value = UIState(isSuccess = true)
                }
                is Resource.Error -> {
                    _getActivityMembersState.value = UIState(errorMessage = activityMembersResult.message)
                }
                is Resource.Loading -> {
                    _getActivityMembersState.value = UIState(isLoading = true)
                }
            }
        }
    }

    fun getActivityGroups(activityId: String) {
        viewModelScope.launch {
            when (val activityGroupsResult = activityService.getActivityGroups(activityId)) {
                is Resource.Success -> {
                    _activityGroups.value = activityGroupsResult.data ?: emptyList()
                }
                is Resource.Error -> {
                    Log.e("ActivityViewModel", "Error getting activity groups: ${activityGroupsResult.message}")
                }
                is Resource.Loading -> {
                }
            }
        }
    }

    fun clearSubmitReportState() {
        _submitReportState.value = UIState()
    }

    fun clearAcceptReportState() {
        _acceptReportState.value = UIState()
    }

    fun clearState() {
        _activityState.value = UIState()
        _joinActivityState.value = UIState()
        _joinGroupState.value = UIState()
        _leaveGroupState.value = UIState()
        _leaveActivityState.value = UIState()
        _kickUserState.value = UIState()
        _getActivityMembersState.value = UIState()
        _getUserGroupState.value = UIState()
        _userState.value = UIState()
        _submitReportState.value = UIState()
        _getPhotosState.value = UIState()
        _activityPhotos.value = emptyList()
        _acceptReportState.value = UIState()
    }
}