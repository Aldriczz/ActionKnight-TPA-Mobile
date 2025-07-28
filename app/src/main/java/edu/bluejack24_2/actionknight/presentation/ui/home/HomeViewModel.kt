package edu.bluejack24_2.actionknight.presentation.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.Timestamp
import dagger.hilt.android.lifecycle.HiltViewModel
import edu.bluejack24_2.actionknight.data.model.Activity
import edu.bluejack24_2.actionknight.data.model.Resource
import edu.bluejack24_2.actionknight.data.model.User
import edu.bluejack24_2.actionknight.domain.contract.ActivityService
import edu.bluejack24_2.actionknight.domain.contract.UserService
import edu.bluejack24_2.actionknight.presentation.ui.state.UIState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.Date
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val userService: UserService,
    private val activityService: ActivityService
) : ViewModel() {

    private val _user = MutableStateFlow<User?>(null)
    val user: StateFlow<User?> = _user.asStateFlow()

    private val _userState = MutableStateFlow(UIState())
    val userState: StateFlow<UIState> = _userState.asStateFlow()

    private val _upcomingActivities = MutableStateFlow<List<Activity>>(emptyList())
    val upcomingActivities: StateFlow<List<Activity>> = _upcomingActivities.asStateFlow()

    private val _ongoingActivities = MutableStateFlow<List<Activity>>(emptyList())
    val ongoingActivities: StateFlow<List<Activity>> = _ongoingActivities.asStateFlow()

    private val _completedActivities = MutableStateFlow<List<Activity>>(emptyList())
    val completedActivities: StateFlow<List<Activity>> = _completedActivities.asStateFlow()

    private val _pendingActivities = MutableStateFlow<List<Activity>>(emptyList())
    val pendingActivities: StateFlow<List<Activity>> = _pendingActivities.asStateFlow()

    private val _joinedActivities = MutableStateFlow<List<Activity>>(emptyList())
    val joinedActivities: StateFlow<List<Activity>> = _joinedActivities.asStateFlow()

    private fun filterActivities(activities: List<Activity>) {
        _upcomingActivities.value = activities.filter { activity ->
            Date().before(activity.startDatetime.toDate())
        }.sortedByDescending { it.startDatetime.toDate() }
        _ongoingActivities.value = activities.filter { activity ->
            Date().after(activity.startDatetime.toDate()) && Date().before(activity.endDatetime.toDate())
        }.sortedByDescending { it.startDatetime.toDate() }
        _joinedActivities.value = activities.filter { activity ->
            activity.joined
        }.sortedByDescending { it.startDatetime.toDate() }
        _completedActivities.value = activities.filter { activity ->
            Date().after(activity.endDatetime.toDate())
        }.sortedByDescending { it.startDatetime.toDate() }
    }

    private val _getActivitiesState = MutableStateFlow(UIState())
    val getActivitiesState: StateFlow<UIState> = _getActivitiesState.asStateFlow()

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
    fun getActivities() {
        viewModelScope.launch {
            _getActivitiesState.value = UIState(isLoading = true)

            when (val firestoreResult = activityService.getActivities()) {
                is Resource.Success -> {
                    filterActivities(firestoreResult.data ?: emptyList())
                    _getActivitiesState.value = UIState(isSuccess = true)
                }
                is Resource.Error -> {
                    _getActivitiesState.value = UIState(errorMessage = firestoreResult.message)
                }
                is Resource.Loading -> {
                    _getActivitiesState.value = UIState(isLoading = true)
                }
            }
        }
    }

    fun getPendingActivities() {
        viewModelScope.launch {
            when (val result = activityService.getPendingActivitiesByCreatorId()) {
                is Resource.Success -> {
                    _pendingActivities.value = result.data ?: emptyList()
                }
                is Resource.Error -> {
                    _pendingActivities.value = emptyList()
                }
                is Resource.Loading -> {
                }
            }
        }
    }

    fun clearState() {
        _getActivitiesState.value = UIState()
        _userState.value = UIState()
    }
}