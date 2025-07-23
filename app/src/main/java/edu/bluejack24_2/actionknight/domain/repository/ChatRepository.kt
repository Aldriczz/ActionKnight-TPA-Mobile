package edu.bluejack24_2.actionknight.domain.repository

import edu.bluejack24_2.actionknight.data.model.Resource
import edu.bluejack24_2.actionknight.data.model.ChatMessage
import edu.bluejack24_2.actionknight.data.model.ChatSummary
import kotlinx.coroutines.flow.Flow

interface ChatRepository {
    suspend fun getChatList(userId: String): Resource<List<ChatSummary>>
    suspend fun getMessages(chatId: String): Resource<List<ChatMessage>>
    suspend fun sendMessage(chatId: String, message: ChatMessage): Resource<Unit>
    suspend fun getUserGroupChats(userId: String): Resource<List<ChatSummary>>
    fun getMessagesRealtime(chatId: String): Flow<List<ChatMessage>>
}

