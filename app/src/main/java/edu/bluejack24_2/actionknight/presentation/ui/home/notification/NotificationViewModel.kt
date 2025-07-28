package edu.bluejack24_2.actionknight.presentation.ui.home.notification

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import dagger.hilt.android.lifecycle.HiltViewModel
import edu.bluejack24_2.actionknight.data.model.Activity
import edu.bluejack24_2.actionknight.data.model.Notification
import edu.bluejack24_2.actionknight.data.model.Resource
import edu.bluejack24_2.actionknight.domain.contract.NotificationService
import edu.bluejack24_2.actionknight.presentation.ui.state.UIState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class NotificationViewModel @Inject constructor(
    private val notificationService: NotificationService,
    private val firebaseAuth: FirebaseAuth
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
                    Log.d(TAG, "Loaded ${result.data.size} notifications. Read states: ${result.data.map { "${it.activityName}: ${it.isRead}" }}")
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
            
            val unreadNotifications = _notifications.value.filter { !it.isRead }
            Log.d(TAG, "markAllAsRead called. Unread notifications: ${unreadNotifications.size}")
            
            if (unreadNotifications.isEmpty() || hasMarkedAsRead) {
                Log.d(TAG, "No unread notifications or already marked as read. Skipping.")
                return@launch
            }

            hasMarkedAsRead = true

            // First update local state immediately for better UX
            val updatedNotifications = _notifications.value.map {
                it.copy(isRead = true)
            }
            _notifications.value = updatedNotifications
            Log.d(TAG, "Updated local state. All notifications now marked as read.")

            // Then update database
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
        Log.d(TAG, "refreshNotifications called")
        // Don't reset hasMarkedAsRead flag when just refreshing data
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