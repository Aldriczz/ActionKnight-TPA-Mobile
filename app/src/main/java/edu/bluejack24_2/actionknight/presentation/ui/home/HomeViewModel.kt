package edu.bluejack24_2.actionknight.presentation.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.Timestamp
import dagger.hilt.android.lifecycle.HiltViewModel
import edu.bluejack24_2.actionknight.data.dto.UserDTO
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

    private val _user = MutableStateFlow<UserDTO?>(null)
    val user: StateFlow<UserDTO?> = _user.asStateFlow()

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

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _allUpcomingActivities = MutableStateFlow<List<Activity>>(emptyList())
    private val _allOngoingActivities = MutableStateFlow<List<Activity>>(emptyList())
    private val _allJoinedActivities = MutableStateFlow<List<Activity>>(emptyList())
    private val _allPendingActivities = MutableStateFlow<List<Activity>>(emptyList())

    private fun filterActivities(activities: List<Activity>) {
        val currentDate = Date()
        
        val upcomingList = activities.filter { activity ->
            currentDate.before(activity.startDatetime.toDate())
        }.sortedBy { it.startDatetime.toDate() }
        
        val ongoingList = activities.filter { activity ->
            currentDate.after(activity.startDatetime.toDate()) && currentDate.before(activity.endDatetime.toDate())
        }.sortedBy { it.startDatetime.toDate() }
        
        val joinedList = activities.filter { activity ->
            activity.joined && currentDate.before(activity.startDatetime.toDate())
        }.sortedBy { it.startDatetime.toDate() }
        
        val completedList = activities.filter { activity ->
            currentDate.after(activity.endDatetime.toDate())
        }.sortedByDescending { it.endDatetime.toDate() }

        _allUpcomingActivities.value = upcomingList
        _allOngoingActivities.value = ongoingList
        _allJoinedActivities.value = joinedList

        applySearchFilter()
        
        _completedActivities.value = completedList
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
                    val pendingList = result.data ?: emptyList()
                    _allPendingActivities.value = pendingList
                    _pendingActivities.value = pendingList
                }
                is Resource.Error -> {
                    _allPendingActivities.value = emptyList()
                    _pendingActivities.value = emptyList()
                }
                is Resource.Loading -> {
                }
            }
        }
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
        applySearchFilter()
    }

    private fun applySearchFilter() {
        val query = _searchQuery.value.lowercase()
        
        if (query.isEmpty()) {
            _upcomingActivities.value = _allUpcomingActivities.value
            _ongoingActivities.value = _allOngoingActivities.value
            _joinedActivities.value = _allJoinedActivities.value
            _pendingActivities.value = _allPendingActivities.value
        } else {
            _upcomingActivities.value = _allUpcomingActivities.value.filter { activity ->
                activity.name.lowercase().contains(query) || 
                activity.description.lowercase().contains(query) ||
                activity.location.lowercase().contains(query)
            }
            
            _ongoingActivities.value = _allOngoingActivities.value.filter { activity ->
                activity.name.lowercase().contains(query) || 
                activity.description.lowercase().contains(query) ||
                activity.location.lowercase().contains(query)
            }
            
            _joinedActivities.value = _allJoinedActivities.value.filter { activity ->
                activity.name.lowercase().contains(query) || 
                activity.description.lowercase().contains(query) ||
                activity.location.lowercase().contains(query)
            }
            
            _pendingActivities.value = _allPendingActivities.value.filter { activity ->
                activity.name.lowercase().contains(query) || 
                activity.description.lowercase().contains(query) ||
                activity.location.lowercase().contains(query)
            }
        }
    }

    fun clearState() {
        _getActivitiesState.value = UIState()
        _userState.value = UIState()
    }
}