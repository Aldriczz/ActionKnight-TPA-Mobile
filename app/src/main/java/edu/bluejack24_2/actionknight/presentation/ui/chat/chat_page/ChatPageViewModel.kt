package edu.bluejack24_2.actionknight.presentation.ui.chat.chat_page

import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import androidx.lifecycle.viewModelScope
import edu.bluejack24_2.actionknight.domain.contract.ChatService
import edu.bluejack24_2.actionknight.data.model.ChatMessage
import edu.bluejack24_2.actionknight.data.model.Resource
import edu.bluejack24_2.actionknight.presentation.ui.state.UIState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import edu.bluejack24_2.actionknight.domain.contract.UserService
import edu.bluejack24_2.actionknight.data.model.User
import edu.bluejack24_2.actionknight.domain.contract.ActivityService
import edu.bluejack24_2.actionknight.data.model.Activity

@HiltViewModel
class ChatPageViewModel @Inject constructor(
    private val chatService: ChatService,
    private val userService: UserService,
    private val activityService: ActivityService
) : ViewModel() {
    private val _messages = MutableStateFlow<List<ChatMessage>>(emptyList())
    val messages: StateFlow<List<ChatMessage>> = _messages.asStateFlow()

    private val _messagesState = MutableStateFlow(UIState())
    val messagesState: StateFlow<UIState> = _messagesState.asStateFlow()

    private val _activity = MutableStateFlow<Activity?>(null)
    val activity: StateFlow<Activity?> = _activity.asStateFlow()

    private val _currentUser = MutableStateFlow<User?>(null)
    val currentUser: StateFlow<User?> = _currentUser.asStateFlow()

    // Map to store user data by userId for message display
    private val _messageUsers = MutableStateFlow<Map<String, User>>(emptyMap())
    val messageUsers: StateFlow<Map<String, User>> = _messageUsers.asStateFlow()

    fun load(chatId: String) {
        viewModelScope.launch {
            val activityId = chatId.substringBeforeLast("-")
            
            when (val activityResult = activityService.getActivityById(activityId)) {
                is Resource.Success -> _activity.value = activityResult.data
                else -> _activity.value = null
            }
            when (val currentResult = userService.getCurrentUserInfo()) {
                is Resource.Success -> _currentUser.value = currentResult.data
                else -> _currentUser.value = null
            }
        }
    }

    fun getMessages(chatId: String) {
        viewModelScope.launch {
            _messagesState.value = UIState(isLoading = true)
            when (val result = chatService.getMessages(chatId)) {
                is Resource.Success -> {
                    _messages.value = result.data ?: emptyList()
                    
                    // Fetch user data for all message senders
                    val uniqueSenderIds = _messages.value.map { it.senderId }.toSet()
                    val usersMap = mutableMapOf<String, User>()
                    
                    for (senderId in uniqueSenderIds) {
                        when (val userResult = userService.getUserById(senderId)) {
                            is Resource.Success -> {
                                userResult.data?.let { user ->
                                    usersMap[senderId] = user
                                }
                            }
                            else -> {
                                // Create fallback user data if fetch fails
                                usersMap[senderId] = User(
                                    userId = senderId,
                                    username = "User $senderId",
                                    profilePicture = ""
                                )
                            }
                        }
                    }
                    
                    _messageUsers.value = usersMap
                    _messagesState.value = UIState(isSuccess = true)
                }
                is Resource.Error -> {
                    _messagesState.value = UIState(errorMessage = result.message)
                }
                is Resource.Loading -> {
                    _messagesState.value = UIState(isLoading = true)
                }
            }
        }
    }

    fun sendMessage(chatId: String, message: ChatMessage) {
        viewModelScope.launch {
            _messagesState.value = UIState(isLoading = true)
            when (val result = chatService.sendMessage(chatId, message)) {
                is Resource.Success -> {
                    getMessages(chatId)
                    _messagesState.value = UIState(isSuccess = true)
                }
                is Resource.Error -> {
                    _messagesState.value = UIState(errorMessage = result.message)
                }
                is Resource.Loading -> {
                    _messagesState.value = UIState(isLoading = true)
                }
            }
        }
    }

    fun clearState() {
        _messagesState.value = UIState()
    }
}