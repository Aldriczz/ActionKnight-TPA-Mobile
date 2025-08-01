package edu.bluejack24_2.actionknight.presentation.ui.chat.chat_page

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.res.painterResource
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import edu.bluejack24_2.actionknight.presentation.ui.chat.chat_page.ChatPageViewModel
import edu.bluejack24_2.actionknight.data.model.ChatMessage
import androidx.compose.foundation.clickable
import edu.bluejack24_2.actionknight.data.model.Activity
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun ChatPageScreen(
    chatId: String,
    onNavigateToChatList : () -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    val chatPageViewModel: ChatPageViewModel = hiltViewModel()
    val messages by chatPageViewModel.messages.collectAsState()
    val activity by chatPageViewModel.activity.collectAsState()
    val currentUser by chatPageViewModel.currentUser.collectAsState()
    val messageUsers by chatPageViewModel.messageUsers.collectAsState()
    val messagesState = chatPageViewModel.messagesState.collectAsState().value

    var messageText by remember { mutableStateOf("") }

    val groupInfo = remember(chatId) {
        val parts = chatId.split("-")
        if (parts.size >= 2) {
            val groupNumber = parts.last()
            if (groupNumber == "00") "Default Group" else "Group ${groupNumber.toIntOrNull() ?: groupNumber}"
        } else {
            "Group Chat"
        }
    }

    LaunchedEffect(chatId) {
        chatPageViewModel.load(chatId)
        chatPageViewModel.startListeningToMessages(chatId)
    }

    Scaffold(
        contentWindowInsets = WindowInsets.systemBars,
        containerColor = MaterialTheme.colorScheme.surface
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(MaterialTheme.colorScheme.surface)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 16.dp, start = 8.dp, end = 8.dp, bottom = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onNavigateToChatList
                ){
                    Icon(
                        imageVector = Icons.Default.ArrowBack,
                        contentDescription = "Back",
                        tint = Color(0xFF2196F3),
                        modifier = Modifier.size(28.dp),
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                if (activity?.pictureUrl?.isNotBlank() == true) {
                    AsyncImage(
                        model = activity?.pictureUrl,
                        contentDescription = "Activity Image",
                        modifier = Modifier.size(40.dp).clip(CircleShape)
                    )
                } else {
                    Box(
                        modifier = Modifier.size(40.dp).clip(CircleShape).background(Color(0xFFFFE0B2)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(activity?.name?.take(1)?.uppercase() ?: "?", fontWeight = FontWeight.Bold, fontSize = 20.sp)
                    }
                }
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(activity?.name ?: "...", color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Text(groupInfo, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp)
                }
            }
            Divider(thickness = 2.dp, color = Color(0xFFE0E0E0))
        
        Box(
            modifier = Modifier.weight(1f).fillMaxWidth()
        ) {
            if (messagesState.isLoading) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            } else if (messages.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("No messages yet.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            } else {
                val listState = rememberLazyListState()
                
                LazyColumn(
                    state = listState,
                    modifier = Modifier.fillMaxSize().padding(horizontal = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(vertical = 8.dp)
                ) {
                    items(messages) { msg ->
                        val isMe = msg.senderId == currentUser?.userId
                        val senderUser = messageUsers[msg.senderId]
                        
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.Bottom,
                            horizontalArrangement = if (isMe) Arrangement.End else Arrangement.Start
                        ) {
                            if (!isMe) {
                                if (senderUser?.profilePicture?.isNotEmpty() == true) {
                                    AsyncImage(
                                        model = senderUser.profilePicture,
                                        contentDescription = "User Profile Picture",
                                        modifier = Modifier
                                            .size(32.dp)
                                            .clip(CircleShape),
                                        contentScale = ContentScale.Crop
                                    )
                                } else {
                                    Box(
                                        modifier = Modifier.size(32.dp).clip(CircleShape).background(Color(0xFFF6FAFC)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            senderUser?.username?.take(1)?.uppercase() ?: msg.senderId.take(1).uppercase(),
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 16.sp
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.width(4.dp))
                            }
                            Column(horizontalAlignment = if (isMe) Alignment.End else Alignment.Start) {
                                Text(
                                    if (isMe) currentUser?.username ?: "Me" else senderUser?.username ?: "Unknown User",
                                    fontSize = 12.sp,
                                    color = Color(0xFF2196F3),
                                    fontWeight = FontWeight.Bold
                                )
                                Box(
                                    modifier = Modifier.background(
                                        if (isMe) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                                        RoundedCornerShape(8.dp)
                                    ).padding(8.dp)
                                ) {
                                    Text(msg.message, color = MaterialTheme.colorScheme.onSurface, fontSize = 14.sp)
                                }
                                Text(
                                    text = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(msg.time)),
                                    fontSize = 10.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(top = 2.dp)
                                )
                            }
                            if (isMe) {
                                Spacer(modifier = Modifier.width(4.dp))
                                if (currentUser?.profilePicture?.isNotEmpty() == true) {
                                    AsyncImage(
                                        model = currentUser!!.profilePicture,
                                        contentDescription = "My Profile Picture",
                                        modifier = Modifier
                                            .size(32.dp)
                                            .clip(CircleShape),
                                        contentScale = ContentScale.Crop
                                    )
                                } else {
                                    Box(
                                        modifier = Modifier.size(32.dp).clip(CircleShape).background(Color(0xFFF6FAFC)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            currentUser?.username?.take(1)?.uppercase() ?: "?",
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 16.sp
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
                
                LaunchedEffect(messages.size) {
                    if (messages.isNotEmpty()) {
                        listState.animateScrollToItem(messages.size - 1)
                    }
                }
                }
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surface)
                    .padding(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextField(
                    value = messageText,
                    onValueChange = { messageText = it },
                    placeholder = { Text("Message") },
                    modifier = Modifier.weight(1f).background(Color(0xFFF6FAFC), RoundedCornerShape(12.dp)),
                    colors = TextFieldDefaults.colors(focusedIndicatorColor = colorScheme.primary,
                        unfocusedIndicatorColor = colorScheme.outline,
                        focusedContainerColor = colorScheme.surfaceVariant,
                        unfocusedContainerColor = colorScheme.surfaceVariant,
                        cursorColor = colorScheme.primary,
                        focusedLabelColor = colorScheme.primary,
                        unfocusedLabelColor = colorScheme.onSurfaceVariant),
                    singleLine = true
                )
                Spacer(modifier = Modifier.width(8.dp))
                Box(
                    modifier = Modifier.size(40.dp).clip(CircleShape).background(Color(0xFFF6FAFC)).clickable(enabled = messageText.isNotBlank()) {
                        if (messageText.isNotBlank() && currentUser != null) {
                            chatPageViewModel.sendMessage(
                                chatId,
                                ChatMessage(
                                    senderId = currentUser!!.userId,
                                    message = messageText,
                                    time = System.currentTimeMillis()
                                )
                            )
                            messageText = ""
                        }
                    },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(id = android.R.drawable.ic_menu_send),
                        contentDescription = "Send",
                        tint = if (messageText.isNotBlank()) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(28.dp)
                    )
                }
            }
        }
    }
}