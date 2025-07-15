package edu.bluejack24_2.actionknight.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import edu.bluejack24_2.actionknight.data.model.Activity
import edu.bluejack24_2.actionknight.data.model.Resource
import edu.bluejack24_2.actionknight.data.model.User
import edu.bluejack24_2.actionknight.domain.repository.ActivityRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ActivityState(
    val isLoading: Boolean = false,
    val isSuccess: Boolean = false,
    val errorMessage: String? = null
)

@HiltViewModel
class ActivityViewModel @Inject constructor(
    private val activityRepository: ActivityRepository
) : ViewModel() {

    private val _activities = MutableStateFlow<List<Activity>>(emptyList())
    val activities: StateFlow<List<Activity>> = _activities.asStateFlow()

    private val _createActivityState = MutableStateFlow(ActivityState())
    val createActivityState: StateFlow<ActivityState> = _createActivityState.asStateFlow()

    private val _getActivitiesState = MutableStateFlow(ActivityState())
    val getActivitiesState: StateFlow<ActivityState> = _getActivitiesState.asStateFlow()

    fun createActivity(activityName : String) {
        viewModelScope.launch {
            _createActivityState.value = ActivityState(isLoading = true)

            when (val result = activityRepository.createActivity(Activity(name = "tes"))) {
                is Resource.Success -> {
                    _createActivityState.value = ActivityState(isSuccess = true)
                }
                is Resource.Error -> {
                    _createActivityState.value = ActivityState(errorMessage = result.message)
                }
                is Resource.Loading -> {
                    _createActivityState.value = ActivityState(isLoading = true)
                }
            }
        }
    }

    suspend fun getActivities() {
        when (val firestoreResult = activityRepository.getActivities()) {
            is Resource.Success -> {
                _activities.value = firestoreResult.data ?: emptyList()
                _getActivitiesState.value = ActivityState(isSuccess = true)
            }
            is Resource.Error -> {
                _getActivitiesState.value = ActivityState(errorMessage = firestoreResult.message)
            }
            is Resource.Loading -> {
                _getActivitiesState.value = ActivityState(isLoading = true)
            }
        }
    }

    fun clearState() {
        _createActivityState.value = ActivityState()
        _getActivitiesState.value = ActivityState()
    }
}