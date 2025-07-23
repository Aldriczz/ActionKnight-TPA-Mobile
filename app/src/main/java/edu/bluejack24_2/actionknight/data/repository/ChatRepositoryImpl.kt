package edu.bluejack24_2.actionknight.data.repository

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.ValueEventListener
import com.google.firebase.firestore.FirebaseFirestore
import edu.bluejack24_2.actionknight.data.model.ChatMessage
import edu.bluejack24_2.actionknight.data.model.ChatSummary
import edu.bluejack24_2.actionknight.data.model.Resource
import edu.bluejack24_2.actionknight.domain.repository.ChatRepository
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.channels.awaitClose
import javax.inject.Inject

class ChatRepositoryImpl @Inject constructor(
    private val database: FirebaseDatabase,
    private val auth: FirebaseAuth,
    private val firestore: FirebaseFirestore
) : ChatRepository {
    override suspend fun getChatList(userId: String): Resource<List<ChatSummary>> {
        return try {
            val chatListRef = database.getReference("userChats").child(userId)
            val snapshot = chatListRef.get().await()
            val chatSummaries = mutableListOf<ChatSummary>()
            for (chatSnap in snapshot.children) {
                val chatId = chatSnap.key ?: continue
                val chatName = chatSnap.child("chatName").getValue(String::class.java) ?: ""
                val lastMessage = chatSnap.child("lastMessage").getValue(String::class.java) ?: ""
                val lastMessageTime = chatSnap.child("lastMessageTime").getValue(Long::class.java) ?: 0L
                val unread = chatSnap.child("unread").getValue(Boolean::class.java) ?: false
                val avatarUrl = chatSnap.child("avatarUrl").getValue(String::class.java) ?: ""
                chatSummaries.add(ChatSummary(chatId, chatName, lastMessage, lastMessageTime, unread, avatarUrl))
            }
            Resource.Success(chatSummaries)
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Error fetching chat list")
        }
    }

    override suspend fun getMessages(chatId: String): Resource<List<ChatMessage>> {
        return try {
            val messagesRef = database.getReference("chats").child(chatId).child("messages")
            val snapshot = messagesRef.get().await()
            val messages = mutableListOf<ChatMessage>()
            for (msgSnap in snapshot.children) {
                val msg = msgSnap.getValue(ChatMessage::class.java)
                if (msg != null) messages.add(msg)
            }
            Resource.Success(messages)
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Error fetching messages")
        }
    }

    override suspend fun sendMessage(chatId: String, message: ChatMessage): Resource<Unit> {
        return try {
            val messagesRef = database.getReference("chats").child(chatId).child("messages")
            val newMsgRef = messagesRef.push()
            newMsgRef.setValue(message).await()
            Resource.Success(Unit)
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Error sending message")
        }
    }

    override suspend fun getUserGroupChats(userId: String): Resource<List<ChatSummary>> {
        return try {
            val activityMembersSnapshot = firestore.collection("activityMembers")
                .whereEqualTo("userId", userId)
                .get()
                .await()

            val chatSummaries = mutableListOf<ChatSummary>()

            for (memberDoc in activityMembersSnapshot.documents) {
                val activityId = memberDoc.getString("activityId") ?: continue
                val userGroupNumber = memberDoc.getLong("groupNumber")?.toInt() ?: 0

                val activitySnapshot = firestore.collection("activities")
                    .document(activityId)
                    .get()
                    .await()

                val activityName = activitySnapshot.getString("name") ?: "Unknown Activity"
                val activityPictureUrl = activitySnapshot.getString("pictureUrl") ?: ""
                val maxGroup = activitySnapshot.getLong("maxGroup")?.toInt() ?: 1

                val defaultGroupChatId = "${activityId}-00"
                chatSummaries.add(createChatSummary(defaultGroupChatId, "$activityName - Default Group", activityPictureUrl))

                if (userGroupNumber > 0) {
                    val userGroupChatId = "${activityId}-${String.format("%02d", userGroupNumber)}"
                    chatSummaries.add(createChatSummary(userGroupChatId, "$activityName - Group $userGroupNumber", activityPictureUrl))
                }
            }

            Resource.Success(chatSummaries)
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Error fetching user group chats")
        }
    }

    override fun getMessagesRealtime(chatId: String): Flow<List<ChatMessage>> = callbackFlow {
        val messagesRef = database.getReference("chats").child(chatId).child("messages")
        
        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val messages = mutableListOf<ChatMessage>()
                for (msgSnap in snapshot.children) {
                    val msg = msgSnap.getValue(ChatMessage::class.java)
                    if (msg != null) {
                        messages.add(msg)
                    }
                }
                messages.sortBy { it.time }
                trySend(messages)
            }

            override fun onCancelled(error: DatabaseError) {
                trySend(emptyList())
            }
        }
        
        messagesRef.addValueEventListener(listener)
        
        awaitClose {
            messagesRef.removeEventListener(listener)
        }
    }

    private suspend fun createChatSummary(chatId: String, chatName: String, activityPictureUrl: String = ""): ChatSummary {
        return try {
            val messagesRef = database.getReference("chats").child(chatId).child("messages")
            val snapshot = messagesRef.limitToLast(1).get().await()
            
            var lastMessage = "No messages yet"
            var lastMessageTime = 0L
            
            if (snapshot.hasChildren()) {
                val lastMessageSnapshot = snapshot.children.first()
                val message = lastMessageSnapshot.getValue(ChatMessage::class.java)
                if (message != null) {
                    lastMessage = message.message
                    lastMessageTime = message.time
                }
            }

            ChatSummary(
                chatId = chatId,
                chatName = chatName,
                lastMessage = lastMessage,
                lastMessageTime = lastMessageTime,
                unread = false,
                avatarUrl = activityPictureUrl
            )
        } catch (e: Exception) {
            ChatSummary(
                chatId = chatId,
                chatName = chatName,
                lastMessage = "No messages yet",
                lastMessageTime = 0L,
                unread = false,
                avatarUrl = activityPictureUrl
            )
        }
    }
}