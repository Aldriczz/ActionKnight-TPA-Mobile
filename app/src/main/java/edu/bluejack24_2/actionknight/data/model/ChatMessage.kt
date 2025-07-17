package edu.bluejack24_2.actionknight.data.model

data class ChatMessage(
    val senderId: String = "",
    val message: String = "",
    val time: Long = System.currentTimeMillis(),
)
