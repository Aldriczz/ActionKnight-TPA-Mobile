package edu.bluejack24_2.actionknight.presentation.ui.main.home

import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import edu.bluejack24_2.actionknight.data.model.Activity
import edu.bluejack24_2.actionknight.data.model.Resource
import edu.bluejack24_2.actionknight.domain.repository.ActivityRepository
import edu.bluejack24_2.actionknight.domain.repository.UserRepository
import edu.bluejack24_2.actionknight.presentation.ui.state.UIState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val userRepository: UserRepository,
    private val activityRepository: ActivityRepository
) : ViewModel() {

    fun signOut() {
        userRepository.signOut()
    }

    private val _activities = MutableStateFlow<List<Activity>>(emptyList())
    val activities: StateFlow<List<Activity>> = _activities.asStateFlow()

    private val _getActivitiesState = MutableStateFlow(UIState())
    val getActivitiesState: StateFlow<UIState> = _getActivitiesState.asStateFlow()

    suspend fun getActivities() {
        when (val firestoreResult = activityRepository.getActivities()) {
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

    fun clearState() {
        _getActivitiesState.value = UIState()
    }
}