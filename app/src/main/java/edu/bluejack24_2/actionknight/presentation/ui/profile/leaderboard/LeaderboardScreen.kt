package edu.bluejack24_2.actionknight.presentation.ui.profile.leaderboard

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import coil.request.ImageRequest
import edu.bluejack24_2.actionknight.data.model.User
import edu.bluejack24_2.actionknight.presentation.component.leaderboard.LeaderboardItem
import edu.bluejack24_2.actionknight.presentation.component.leaderboard.TopThreePodium

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LeaderboardScreen(
    viewModel: LeaderboardViewModel = hiltViewModel(),
    onNavigateToOtherProfile: (String) -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF87CEEB),
                        Color(0xFFE0F6FF)
                    )
                )
            )
            .padding(16.dp)
    ) {
        Text(
            text = "Leaderboard",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF2C5F7C),
            modifier = Modifier.padding(bottom = 24.dp)
        )

        when {
            uiState.isLoading -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            uiState.error != null -> {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.errorContainer
                    ),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "Error loading leaderboard",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onErrorContainer
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = uiState.error.toString(),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onErrorContainer
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(
                            onClick = {
                                viewModel.clearError()
                                viewModel.loadLeaderboard()
                            }
                        ) {
                            Icon(Icons.Default.Refresh, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Retry")
                        }
                    }
                }
            }

            uiState.users.isNotEmpty() -> {
                if (uiState.users.size >= 3) {
                    TopThreePodium(
                        users = uiState.users.take(3),
                        modifier = Modifier.padding(bottom = 24.dp),
                        onUserClick = { userId ->
                            if (userId != uiState.currentUser?.userId) {
                                onNavigateToOtherProfile(userId)
                            }
                        }
                    )
                }

                uiState.currentUser?.let { currentUser ->
                    val currentUserRank = uiState.users.indexOfFirst { it.userId == currentUser.userId } + 1
                    if (currentUserRank > 3) {
                        Text(
                            text = "Frame ${currentUserRank}",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(bottom = 8.dp)
                        )
                        
                        LeaderboardItem(
                            user = currentUser,
                            rank = currentUserRank,
                            isCurrentUser = true,
                            modifier = Modifier.padding(bottom = 16.dp),
                            onUserClick = onNavigateToOtherProfile
                        )
                    }
                }

                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val startIndex = if (uiState.users.size >= 3) 3 else 0
                    val remainingUsers = uiState.users.drop(startIndex)
                    
                    itemsIndexed(remainingUsers) { index, user ->
                        val actualRank = startIndex + index + 1
                        val isCurrentUser = uiState.currentUser?.userId == user.userId
                        
                        LeaderboardItem(
                            user = user,
                            rank = actualRank,
                            isCurrentUser = isCurrentUser,
                            onUserClick = { userId ->
                                if (userId != uiState.currentUser?.userId) {
                                    onNavigateToOtherProfile(userId)
                                }
                            }
                        )
                    }
                }
            }

            else -> {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = Color.White.copy(alpha = 0.9f)
                    ),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Default.Favorite,
                            contentDescription = null,
                            modifier = Modifier.size(64.dp),
                            tint = Color(0xFF2C5F7C)
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "No leaderboard data available",
                            style = MaterialTheme.typography.titleMedium,
                            color = Color(0xFF2C5F7C),
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
    }
}
