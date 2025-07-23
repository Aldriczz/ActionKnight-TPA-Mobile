package edu.bluejack24_2.actionknight.domain.service

import edu.bluejack24_2.actionknight.data.model.ChatMessage
import edu.bluejack24_2.actionknight.data.model.ChatSummary
import edu.bluejack24_2.actionknight.data.model.Resource
import edu.bluejack24_2.actionknight.domain.contract.ChatService
import edu.bluejack24_2.actionknight.domain.repository.ChatRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ChatServiceImpl @Inject constructor(
    private val chatRepository: ChatRepository
) : ChatService  {
    override suspend fun getChatList(userId: String): Resource<List<ChatSummary>> =
        chatRepository.getChatList(userId)

    override suspend fun getMessages(chatId: String): Resource<List<ChatMessage>> =
        chatRepository.getMessages(chatId)

    override suspend fun sendMessage(chatId: String, message: ChatMessage): Resource<Unit> =
        chatRepository.sendMessage(chatId, message)

    override suspend fun getUserGroupChats(userId: String): Resource<List<ChatSummary>> =
        chatRepository.getUserGroupChats(userId)

    override fun getMessagesRealtime(chatId: String): Flow<List<ChatMessage>> =
        chatRepository.getMessagesRealtime(chatId)
}