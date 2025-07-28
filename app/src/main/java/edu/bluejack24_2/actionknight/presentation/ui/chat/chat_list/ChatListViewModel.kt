package edu.bluejack24_2.actionknight.presentation.ui.chat.chat_list

import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import androidx.lifecycle.viewModelScope
import edu.bluejack24_2.actionknight.data.dto.UserDTO
import edu.bluejack24_2.actionknight.data.model.ChatSummary
import edu.bluejack24_2.actionknight.domain.contract.ChatService
import edu.bluejack24_2.actionknight.domain.contract.UserService
import edu.bluejack24_2.actionknight.data.model.Resource
import edu.bluejack24_2.actionknight.data.model.User
import edu.bluejack24_2.actionknight.presentation.ui.state.UIState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

@HiltViewModel
class ChatListViewModel @Inject constructor(
    private val chatService: ChatService,
    private val userService: UserService
) : ViewModel() {
    private val _chatList = MutableStateFlow<List<ChatSummary>>(emptyList())
    val chatList: StateFlow<List<ChatSummary>> = _chatList.asStateFlow()

    private val _chatListState = MutableStateFlow(UIState())
    val chatListState: StateFlow<UIState> = _chatListState.asStateFlow()

    private val _currentUser = MutableStateFlow<UserDTO?>(null)
    val currentUser: StateFlow<UserDTO?> = _currentUser.asStateFlow()

    fun loadUserAndChats() {
        viewModelScope.launch {
            _chatListState.value = UIState(isLoading = true)
            
            when (val userResult = userService.getCurrentUserInfo()) {
                is Resource.Success -> {
                    _currentUser.value = userResult.data
                    userResult.data?.let { user ->
                        getChatList(user.userId)
                    } ?: run {
                        _chatListState.value = UIState(errorMessage = "User not found")
                    }
                }
                is Resource.Error -> {
                    _chatListState.value = UIState(errorMessage = userResult.message ?: "Failed to get user info")
                }
                is Resource.Loading -> {
                    _chatListState.value = UIState(isLoading = true)
                }
            }
        }
    }

    private fun getChatList(userId: String) {
        viewModelScope.launch {
            when (val result = chatService.getUserGroupChats(userId)) {
                is Resource.Success -> {
                    _chatList.value = result.data ?: emptyList()
                    _chatListState.value = UIState(isSuccess = true)
                }
                is Resource.Error -> {
                    _chatListState.value = UIState(errorMessage = result.message)
                }
                is Resource.Loading -> {
                    _chatListState.value = UIState(isLoading = true)
                }
            }
        }
    }

    fun clearState() {
        _chatListState.value = UIState()
    }
}