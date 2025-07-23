package edu.bluejack24_2.actionknight.domain.contract

import android.net.Uri
import com.google.firebase.Timestamp
import edu.bluejack24_2.actionknight.data.dto.ActivityMemberDTO
import edu.bluejack24_2.actionknight.data.model.Activity
import edu.bluejack24_2.actionknight.data.model.ActivityMembers
import edu.bluejack24_2.actionknight.data.model.Resource
import edu.bluejack24_2.actionknight.data.model.User
import edu.bluejack24_2.actionknight.data.model.ChatMessage
import edu.bluejack24_2.actionknight.data.model.ChatSummary

interface ChatService {
    suspend fun getChatList(userId: String): Resource<List<ChatSummary>>
    suspend fun getMessages(chatId: String): Resource<List<ChatMessage>>
    suspend fun sendMessage(chatId: String, message: ChatMessage): Resource<Unit>
    suspend fun getUserGroupChats(userId: String): Resource<List<ChatSummary>>
}