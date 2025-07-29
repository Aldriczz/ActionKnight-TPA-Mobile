package edu.bluejack24_2.actionknight.presentation.ui.profile.leaderboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import edu.bluejack24_2.actionknight.data.model.Resource
import edu.bluejack24_2.actionknight.data.model.User
import edu.bluejack24_2.actionknight.domain.contract.UserService
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

enum class LeaderboardFilter {
    ALL_TIME,
    MONTHLY,
    WEEKLY,
    DAILY
}

data class LeaderboardUiState(
    val isLoading: Boolean = false,
    val users: List<User> = emptyList(),
    val currentUser: User? = null,
    val error: String? = null,
    val selectedFilter: LeaderboardFilter = LeaderboardFilter.ALL_TIME
)

@HiltViewModel
class LeaderboardViewModel @Inject constructor(
    private val userService: UserService
) : ViewModel() {

    private val _uiState = MutableStateFlow(LeaderboardUiState())
    val uiState: StateFlow<LeaderboardUiState> = _uiState.asStateFlow()

    init {
        loadLeaderboard()
        loadCurrentUser()
    }

    fun loadLeaderboard(filter: LeaderboardFilter = _uiState.value.selectedFilter) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isLoading = true,
                error = null,
                selectedFilter = filter
            )

            val result = when (filter) {
                LeaderboardFilter.ALL_TIME -> userService.getAllUsersSortedByScore()
                LeaderboardFilter.MONTHLY -> userService.getMonthlyLeaderboard()
                LeaderboardFilter.WEEKLY -> userService.getWeeklyLeaderboard()
                LeaderboardFilter.DAILY -> userService.getDailyLeaderboard()
            }

            when (result) {
                is Resource.Success -> {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        users = result.data ?: emptyList()
                    )
                }
                is Resource.Error -> {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = result.message
                    )
                }
                is Resource.Loading -> {

                }
            }
        }
    }

    fun setFilter(filter: LeaderboardFilter) {
        if (filter != _uiState.value.selectedFilter) {
            loadLeaderboard(filter)
        }
    }

    private fun loadCurrentUser() {
        viewModelScope.launch {
            when (val result = userService.getCurrentUserInfo()) {
                is Resource.Success -> {
                    _uiState.value = _uiState.value.copy(currentUser = result.data)
                }
                is Resource.Error -> {

                }
                is Resource.Loading -> {

                }
            }
        }
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(error = null)
    }

    fun refreshLeaderboard() {
        loadLeaderboard(_uiState.value.selectedFilter)
    }
}