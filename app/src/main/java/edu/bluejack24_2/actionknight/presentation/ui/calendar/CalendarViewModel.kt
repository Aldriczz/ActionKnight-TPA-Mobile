package edu.bluejack24_2.actionknight.presentation.ui.calendar

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.Timestamp
import dagger.hilt.android.lifecycle.HiltViewModel
import edu.bluejack24_2.actionknight.data.model.Activity
import edu.bluejack24_2.actionknight.data.model.Resource
import edu.bluejack24_2.actionknight.domain.contract.ActivityService
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.Calendar
import java.util.Date
import javax.inject.Inject

data class CalendarUiState(
    val selectedDate: Date = Date(),
    val activities: List<Activity> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

@HiltViewModel
class CalendarViewModel @Inject constructor(
    private val activityService: ActivityService
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(CalendarUiState())
    val uiState: StateFlow<CalendarUiState> = _uiState.asStateFlow()
    
    fun selectDate(date: Date) {
        _uiState.value = _uiState.value.copy(selectedDate = date)
        loadActivitiesForDate(date)
    }
    
    fun loadActivitiesForDate(date: Date) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
            
            val timestamp = Timestamp(date)
            android.util.Log.d("CalendarViewModel", "Loading activities for date: $date")
            
            when (val result = activityService.getActivitiesByDate(timestamp)) {
                is Resource.Success -> {
                    android.util.Log.d("CalendarViewModel", "Successfully loaded ${result.data?.size ?: 0} activities")
                    _uiState.value = _uiState.value.copy(
                        activities = result.data ?: emptyList(),
                        isLoading = false,
                        errorMessage = null
                    )
                }
                is Resource.Error -> {
                    android.util.Log.e("CalendarViewModel", "Error loading activities: ${result.message}")
                    _uiState.value = _uiState.value.copy(
                        activities = emptyList(),
                        isLoading = false,
                        errorMessage = result.message
                    )
                }
                is Resource.Loading -> {
                    android.util.Log.d("CalendarViewModel", "Loading activities...")
                    _uiState.value = _uiState.value.copy(isLoading = true)
                }
            }
        }
    }
    
    fun retry() {
        loadActivitiesForDate(_uiState.value.selectedDate)
    }
}