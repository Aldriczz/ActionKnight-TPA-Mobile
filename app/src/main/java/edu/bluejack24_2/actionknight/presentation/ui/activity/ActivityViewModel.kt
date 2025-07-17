package edu.bluejack24_2.actionknight.presentation.ui.activity

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import edu.bluejack24_2.actionknight.data.model.Activity
import edu.bluejack24_2.actionknight.data.model.Resource
import edu.bluejack24_2.actionknight.domain.contract.ActivityService
import edu.bluejack24_2.actionknight.presentation.ui.state.UIState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ActivityViewModel @Inject constructor(
    private val activityService: ActivityService
) : ViewModel(){

    private val _activity = MutableStateFlow<Activity?>(null)
    val activity: StateFlow<Activity?> = _activity.asStateFlow()

    private val _activityState = MutableStateFlow(UIState())
    val activityState: StateFlow<UIState> = _activityState.asStateFlow()

    fun getActivity(uid: String){
        viewModelScope.launch {
            _activityState.value = UIState(isLoading = true)

            when (val activityResult = activityService.getActivityById(uid)) {
                is Resource.Success -> {
                    _activity.value = activityResult.data
                    _activityState.value = UIState(isSuccess = true)
                }
                is Resource.Error -> {
                    _activityState.value = UIState(errorMessage = activityResult.message)
                }
                is Resource.Loading -> {
                    _activityState.value = UIState(isLoading = true)
                }
            }
        }
    }

    fun clearState() {
        _activityState.value = UIState()
    }
}