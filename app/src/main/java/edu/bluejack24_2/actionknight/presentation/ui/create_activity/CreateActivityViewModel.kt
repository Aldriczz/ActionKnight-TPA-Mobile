package edu.bluejack24_2.actionknight.presentation.ui.create_activity

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.Timestamp
import dagger.hilt.android.lifecycle.HiltViewModel
import edu.bluejack24_2.actionknight.data.model.Resource
import edu.bluejack24_2.actionknight.domain.contract.ActivityService
import edu.bluejack24_2.actionknight.domain.service.notification.ActivityNotificationScheduler
import edu.bluejack24_2.actionknight.presentation.ui.state.UIState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject

@HiltViewModel
class CreateActivityViewModel @Inject constructor(
    private val activityService: ActivityService,
) : ViewModel() {

    private val _createActivityState = MutableStateFlow(UIState())
    val createActivityState: StateFlow<UIState> = _createActivityState.asStateFlow()

    fun createActivity(name : String, pictureUri : Uri,
                       location : String,
                       startDateTime: Timestamp,
                       endDateTime: Timestamp,
                       description : String,
                       briefDescription : String,
                       goals : String,
                       qualifications : String,
                       pointRewards : Int,
                       maxMember: Int,
                       maxGroup: Int,
                       context : Context
    ) {
        viewModelScope.launch {
            _createActivityState.value = UIState(isLoading = true)

            when (val result = activityService.createActivity(
                name = name,
                pictureUri = pictureUri,
                location,
                startDateTime,
                endDateTime,
                description,
                briefDescription,
                goals,
                qualifications,
                pointRewards,
                maxMember,
                maxGroup
            )) {
                is Resource.Success -> {
                    _createActivityState.value = UIState(isSuccess = true)

                    ActivityNotificationScheduler.createActivityReminder(context, result.data!!)
                }
                is Resource.Error -> {
                    _createActivityState.value = UIState(errorMessage = result.message)
                }
                is Resource.Loading -> {
                    _createActivityState.value = UIState(isLoading = true)
                }
            }
        }
    }

    fun clearState() {
        _createActivityState.value = UIState()
    }

    fun signOut() {
        _createActivityState.value = UIState(isSuccess = false)
    }
}