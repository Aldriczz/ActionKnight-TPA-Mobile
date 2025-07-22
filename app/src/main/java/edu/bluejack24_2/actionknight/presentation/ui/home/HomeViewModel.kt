package edu.bluejack24_2.actionknight.presentation.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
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
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val userService: UserService,
    private val activityService: ActivityService
) : ViewModel() {

    fun signOut() {
        userService.signOut()
    }

    private val _user = MutableStateFlow<User?>(null)
    val user: StateFlow<User?> = _user.asStateFlow()

    private val _activities = MutableStateFlow<List<Activity>>(emptyList())
    val activities: StateFlow<List<Activity>> = _activities.asStateFlow()

    private val _userState = MutableStateFlow(UIState())
    val userState: StateFlow<UIState> = _userState.asStateFlow()


    private val _getActivitiesState = MutableStateFlow(UIState())
    val getActivitiesState: StateFlow<UIState> = _getActivitiesState.asStateFlow()

    fun getCurrentUserInfo(){
        viewModelScope.launch {
            _getActivitiesState.value = UIState(isLoading = true)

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
                    _activities.value = firestoreResult.data ?: emptyList()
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