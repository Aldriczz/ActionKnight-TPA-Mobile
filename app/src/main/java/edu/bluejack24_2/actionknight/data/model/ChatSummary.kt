package edu.bluejack24_2.actionknight.data.model

data class ChatSummary(
    val chatId: String = "",
    val chatName: String = "",
    val lastMessage: String = "",
    val lastMessageTime: Long = 0L,
    val unread: Boolean = false,
    val avatarUrl: String = ""
)