package edu.bluejack24_2.actionknight.domain.repository

import android.util.Log
import com.google.firebase.auth.FirebaseUser
import edu.bluejack24_2.actionknight.data.model.Activity
import edu.bluejack24_2.actionknight.data.model.ActivityMembers
import edu.bluejack24_2.actionknight.data.model.Resource
import edu.bluejack24_2.actionknight.data.model.User
import edu.bluejack24_2.actionknight.data.model.ChatMessage
import edu.bluejack24_2.actionknight.data.model.ChatSummary
import kotlinx.coroutines.tasks.await

interface ChatRepository {
    suspend fun getChatList(userId: String): Resource<List<ChatSummary>>
    suspend fun getMessages(chatId: String): Resource<List<ChatMessage>>
    suspend fun sendMessage(chatId: String, message: ChatMessage): Resource<Unit>
    suspend fun getUserGroupChats(userId: String): Resource<List<ChatSummary>>
}

