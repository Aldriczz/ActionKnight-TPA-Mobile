package edu.bluejack24_2.actionknight.presentation.admin

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import edu.bluejack24_2.actionknight.data.model.Activity
import edu.bluejack24_2.actionknight.data.model.Resource
import edu.bluejack24_2.actionknight.domain.repository.ActivityRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AdminViewModel @Inject constructor(
    private val activityRepository: ActivityRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(AdminUiState())
    val uiState: StateFlow<AdminUiState> = _uiState.asStateFlow()

    init {
        loadPendingActivities()
    }

    fun loadPendingActivities() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)

            when (val result = activityRepository.getPendingActivities()) {
                is Resource.Success -> {
                    _uiState.value = _uiState.value.copy(
                        pendingActivities = result.data ?: emptyList(),
                        isLoading = false,
                        error = null
                    )
                }
                is Resource.Error -> {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = result.message
                    )
                }
                is Resource.Loading -> {
                    _uiState.value = _uiState.value.copy(isLoading = true)
                }
            }
        }
    }

    fun approveActivity(activityId: String) {
        viewModelScope.launch {
            when (val result = activityRepository.approveActivity(activityId)) {
                is Resource.Success -> {
                    // Remove the activity from pending list
                    val updatedActivities = _uiState.value.pendingActivities.filter {
                        it.activtyId != activityId
                    }
                    _uiState.value = _uiState.value.copy(
                        pendingActivities = updatedActivities,
                        error = null
                    )
                }
                is Resource.Error -> {
                    _uiState.value = _uiState.value.copy(
                        error = result.message
                    )
                }
                is Resource.Loading -> {
                    // Show loading state if needed
                }
            }
        }
    }

    fun rejectActivity(activityId: String) {
        viewModelScope.launch {
            when (val result = activityRepository.rejectActivity(activityId)) {
                is Resource.Success -> {
                    // Remove the activity from pending list
                    val updatedActivities = _uiState.value.pendingActivities.filter {
                        it.activtyId != activityId
                    }
                    _uiState.value = _uiState.value.copy(
                        pendingActivities = updatedActivities,
                        error = null
                    )
                }
                is Resource.Error -> {
                    _uiState.value = _uiState.value.copy(
                        error = result.message
                    )
                }
                is Resource.Loading -> {
                    // Show loading state if needed
                }
            }
        }
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(error = null)
    }
}

data class AdminUiState(
    val pendingActivities: List<Activity> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null
)
