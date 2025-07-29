package edu.bluejack24_2.actionknight.presentation.ui.home.notification

import android.content.Context
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import edu.bluejack24_2.actionknight.data.model.Activity
import edu.bluejack24_2.actionknight.data.model.Notification
import edu.bluejack24_2.actionknight.data.model.Resource
import edu.bluejack24_2.actionknight.domain.contract.NotificationService
import edu.bluejack24_2.actionknight.domain.service.notification.ActivityNotificationScheduler
import edu.bluejack24_2.actionknight.presentation.ui.state.UIState
import edu.bluejack24_2.actionknight.worker.ActivityNotificationWorker
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class NotificationViewModel @Inject constructor(
    private val notificationService: NotificationService,
    private val firebaseAuth: FirebaseAuth,
    @ApplicationContext private val context: Context
) : ViewModel() {

    companion object {
        private const val TAG = "NotificationViewModel"
    }

    private val _notifications = MutableStateFlow<List<Notification>>(emptyList())
    val notifications: StateFlow<List<Notification>> = _notifications.asStateFlow()

    private val _notificationState = MutableStateFlow(UIState())
    val notificationState: StateFlow<UIState> = _notificationState.asStateFlow()

    private var hasMarkedAsRead = false

    init {
        loadNotifications()
    }

    fun loadNotifications() {
        viewModelScope.launch {
            val currentUser = firebaseAuth.currentUser
            if (currentUser == null) {
                _notificationState.value = _notificationState.value.copy(
                    errorMessage = "User not authenticated"
                )
                return@launch
            }

            _notificationState.value = _notificationState.value.copy(isLoading = true, errorMessage = null)

            when (val result = notificationService.getNotifications(currentUser.uid)) {
                is Resource.Success -> {
                    _notificationState.value = _notificationState.value.copy(
                        isLoading = false
                    )
                    _notifications.value = result.data!!
                    Log.d(TAG, "Loaded ${result.data.size} notifications. Read states: ${result.data.map { "${it.activityName}: ${it.read}" }}")
                }
                is Resource.Error -> {
                    _notificationState.value = _notificationState.value.copy(
                        errorMessage = result.message,
                        isLoading = false
                    )
                }

                is Resource.Loading<*> -> _notificationState.value.copy(isLoading = true)
            }
        }
    }

    fun markAllAsRead() {
        viewModelScope.launch {
            val currentUser = firebaseAuth.currentUser ?: return@launch
            
            val unreadNotifications = _notifications.value.filter { !it.read }

            if (unreadNotifications.isEmpty() || hasMarkedAsRead) {
                return@launch
            }

            hasMarkedAsRead = true

            try {
                unreadNotifications.forEach { notification ->
                    if (notification.type == ActivityNotificationWorker.NOTIFICATION_TYPE_CREATED_ACCEPTED) {
                        val activityStartTime = notification.timestamp.toDate().time

                        ActivityNotificationScheduler.createActivityAcceptedNotification(
                            context = context,
                            activityName = notification.activityName,
                            activityId = notification.notificationId,
                            activityStartTime = activityStartTime
                        )
                    }
                    else if (notification.type == ActivityNotificationWorker.NOTIFICATION_TYPE_REPORT_ACCEPTED) {
                        val activityStartTime = notification.timestamp.toDate().time

                        ActivityNotificationScheduler.createReportAcceptedNotification(
                            context = context,
                            activityName = notification.activityName,
                            activityId = notification.notificationId,
                            activityStartTime = activityStartTime
                        )
                    }
                }
            } catch (e: Exception) {
                Log.e(TAG, "Error processing created_accepted notifications: ${e.message}", e)
            }


            val updatedNotifications = _notifications.value.map {
                it.copy(read = true)
            }
            _notifications.value = updatedNotifications

            when (val result = notificationService.markNotificationsAsRead(currentUser.uid)) {
                is Resource.Success -> {
                    Log.d(TAG, "Successfully marked notifications as read in database")
                }
                is Resource.Error -> {
                    Log.e(TAG, "Failed to mark notifications as read: ${result.message}")
                    hasMarkedAsRead = false
                    loadNotifications()
                }
                is Resource.Loading<*> -> {}
            }
        }
    }

    fun refreshNotifications() {
        loadNotifications()
    }

    fun resetMarkAsReadFlag() {
        Log.d(TAG, "Resetting markAsRead flag")
        hasMarkedAsRead = false
    }

    fun clearError() {
        _notificationState.value = _notificationState.value.copy(errorMessage = null)
    }
}