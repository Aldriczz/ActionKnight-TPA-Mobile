package edu.bluejack24_2.actionknight.presentation.ui.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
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
import javax.inject.Inject

@HiltViewModel
class HistoryViewModel @Inject constructor(
    private val activityService: ActivityService,
    private val userService: UserService
) : ViewModel() {

    private val _user = MutableStateFlow<UserDTO?>(null)
    val user: StateFlow<UserDTO?> = _user.asStateFlow()

    private val _userState = MutableStateFlow(UIState())
    val userState: StateFlow<UIState> = _userState.asStateFlow()

    private val _allCompletedActivities = MutableStateFlow<List<Activity>>(emptyList())
    val allCompletedActivities: StateFlow<List<Activity>> = _allCompletedActivities.asStateFlow()

    private val _joinedCompletedActivities = MutableStateFlow<List<Activity>>(emptyList())
    val joinedCompletedActivities: StateFlow<List<Activity>> = _joinedCompletedActivities.asStateFlow()

    private val _getActivitiesState = MutableStateFlow(UIState())
    val getActivitiesState: StateFlow<UIState> = _getActivitiesState.asStateFlow()

    private fun filterJoinedActivities(activities: List<Activity>) {
        _allCompletedActivities.value = activities
        _joinedCompletedActivities.value = activities.filter { it.joined }
    }

    fun getCurrentUserInfo() {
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

    fun getCompletedActivities() {
        viewModelScope.launch {
            _getActivitiesState.value = UIState(isLoading = true)

            when (val firestoreResult = activityService.getCompletedActivities()) {
                is Resource.Success -> {
                    filterJoinedActivities(firestoreResult.data ?: emptyList())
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

    fun clearState() {
        _getActivitiesState.value = UIState()
        _userState.value = UIState()
    }
}