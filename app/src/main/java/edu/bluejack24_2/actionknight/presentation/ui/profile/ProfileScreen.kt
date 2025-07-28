package edu.bluejack24_2.actionknight.presentation.ui.profile

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Person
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
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.rememberAsyncImagePainter
import edu.bluejack24_2.actionknight.presentation.component.StatCircle

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    onNavigateToEditProfile : () -> Unit,
    onNavigateToAuth : () -> Unit,
    onNavigateToAdmin : () -> Unit,
    onNavigateToLeaderboard : () -> Unit,
    onNavigateToShop: () -> Unit,
) {
    val profileViewModel : ProfileViewModel = hiltViewModel()
    val user by profileViewModel.user.collectAsState()
    val state = profileViewModel.profileState.collectAsState().value

    var username by remember { mutableStateOf("Dummy") }
    var photoProfileUrl by remember { mutableStateOf("") }
    var age by remember { mutableStateOf("-") }
    var score by remember { mutableStateOf(0) }
    var points by remember { mutableStateOf(0) }

    LaunchedEffect(Unit) {
        profileViewModel.getCurrentUserInfo()
    }

    LaunchedEffect(user) {
        if(user?.role == "admin"){
            onNavigateToAdmin()
        }
    }

    LaunchedEffect(state.isSuccess) {
        username = user?.username ?: ""
        photoProfileUrl = user?.profilePicture ?: ""
        age = user?.age.toString()
        score = user?.score ?: 0
        points = user?.points ?: 0
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                if (user?.role == "admin") {
                    IconButton(onClick = { onNavigateToAdmin() }) {
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = "Admin Panel",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                } else {
                    Spacer(modifier = Modifier.width(48.dp))
                }

                IconButton(onClick = {
                    profileViewModel.signOut()
                    onNavigateToAuth()
                }) {
                    Icon(
                        imageVector = Icons.Default.ExitToApp,
                        contentDescription = "Logout",
                        tint = MaterialTheme.colorScheme.error
                    )
                }
                IconButton(onClick = {
                    onNavigateToLeaderboard()
                }) {
                    Icon(
                        imageVector = Icons.Default.List,
                        contentDescription = "Leaderboard",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Box(
                modifier = Modifier
                    .size(160.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .border(2.dp, Color(0xFF64B5F6), RoundedCornerShape(20.dp)),
                contentAlignment = Alignment.TopEnd
            ) {
                Image(
                    painter = rememberAsyncImagePainter(photoProfileUrl),
                    contentDescription = "Profile Picture",
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(RoundedCornerShape(20.dp)),
                    contentScale = ContentScale.Crop
                )

                IconButton(onClick = { onNavigateToEditProfile() }) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = "Edit",
                        tint = Color(0xFF00BCD4),
                        modifier = Modifier
                            .padding(6.dp)
                            .size(20.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(username, fontSize = 26.sp, fontWeight = FontWeight.Bold)
            Text(age, color = Color.Gray, fontSize = 18.sp)

            Spacer(modifier = Modifier.height(24.dp))

            Card(
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier.fillMaxWidth(),
                elevation = CardDefaults.cardElevation(6.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        "${user?.activitiesCompleted ?: 0} Completed Activities",
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(top = 12.dp)
                    )
                    Divider(
                        modifier = Modifier
                            .fillMaxWidth(0.8f)
                            .padding(vertical = 8.dp),
                        color = Color(0xFFB3E5FC)
                    )
                    Text(
                        "${user?.activitiesCreated ?: 0} Created Activities",
                        color = Color.Gray,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                StatCircle("$score", "Score")
                StatCircle("$points", "Total Points")
            }

            Spacer(modifier = Modifier.height(24.dp))
        }

        if (state.isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.3f)),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = Color(0xFF00BCD4))
            }
        }
    }
}


