package edu.bluejack24_2.actionknight.presentation.ui.chat.chat_page

import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import androidx.lifecycle.viewModelScope
import edu.bluejack24_2.actionknight.data.dto.UserDTO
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

    private val _currentUser = MutableStateFlow<UserDTO?>(null)
    val currentUser: StateFlow<UserDTO?> = _currentUser.asStateFlow()

    private val _messageUsers = MutableStateFlow<Map<String, UserDTO>>(emptyMap())
    val messageUsers: StateFlow<Map<String, UserDTO>> = _messageUsers.asStateFlow()

    fun load(chatId: String) {
        viewModelScope.launch {
            val activityId = chatId.substringBeforeLast("-")

            val (activityResult, _) = activityService.getActivityById(activityId)

            when (activityResult) {
                is Resource.Success -> _activity.value = activityResult.data
                else -> _activity.value = null
            }

            when (val currentResult = userService.getCurrentUserInfo()) {
                is Resource.Success -> _currentUser.value = currentResult.data
                else -> _currentUser.value = null
            }
        }
    }

    fun startListeningToMessages(chatId: String) {
        viewModelScope.launch {
            _messagesState.value = UIState(isLoading = true)
            
            chatService.getMessagesRealtime(chatId).collect { messages ->
                _messages.value = messages
                
                val uniqueSenderIds = messages.map { it.senderId }.toSet()
                val usersMap = _messageUsers.value.toMutableMap()
                
                val newSenderIds = uniqueSenderIds.filter { !usersMap.containsKey(it) }
                
                for (senderId in newSenderIds) {
                    when (val userResult = userService.getUserById(senderId)) {
                        is Resource.Success -> {
                            userResult.data?.let { user ->
                                usersMap[senderId] = user
                            }
                        }
                        else -> {
                            usersMap[senderId] = UserDTO(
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
        }
    }

    fun sendMessage(chatId: String, message: ChatMessage) {
        viewModelScope.launch {
            when (val result = chatService.sendMessage(chatId, message)) {
                is Resource.Success -> {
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