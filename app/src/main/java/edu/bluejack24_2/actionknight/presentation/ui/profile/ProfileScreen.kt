package edu.bluejack24_2.actionknight.presentation.ui.profile

import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.rememberAsyncImagePainter
import edu.bluejack24_2.actionknight.R

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen() {
    val profileViewModel : ProfileViewModel = hiltViewModel()
    val user by profileViewModel.user.collectAsState()
    val state = profileViewModel.profileState.collectAsState().value

    var showEditDialog by remember { mutableStateOf(false) }

    var name by remember { mutableStateOf("Dummy") }
    var photoProfileUrl by remember { mutableStateOf("") }
    var age by remember { mutableStateOf("69") }
    var score by remember { mutableStateOf(0) }
    var points by remember { mutableStateOf(0) }

    LaunchedEffect(Unit) {
        profileViewModel.getCurrentUserInfo()
    }

    LaunchedEffect(state.isSuccess) {
        name = user?.username ?: ""
        photoProfileUrl = user?.profilePicture ?: ""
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

                IconButton(onClick = { showEditDialog = true }) {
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

            Text(name, fontSize = 26.sp, fontWeight = FontWeight.Bold)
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
                        "15 Activities Joined",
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
                        "1 Activities Created",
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

        if (showEditDialog) {
            EditProfileDialog(
                name = name,
                age = age,
                onDismiss = { showEditDialog = false },
                onSave = { newName, newAge ->
                    name = newName
                    age = newAge
                    showEditDialog = false
                }
            )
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

@Composable
fun StatCircle(value: String, label: String) {
    Card(
        shape = CircleShape,
        colors = CardDefaults.cardColors(containerColor = Color(0xFFE0F7FA)),
        modifier = Modifier.size(120.dp),
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Column(
            Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(value, color = Color(0xFF00BCD4), fontSize = 20.sp, fontWeight = FontWeight.Bold)
            Text(label, fontWeight = FontWeight.Medium)
        }
    }
}

@Composable
fun EditProfileDialog(
    name: String,
    age: String,
    onDismiss: () -> Unit,
    onSave: (String, String) -> Unit
) {
    var newName by remember { mutableStateOf(name) }
    var newAge by remember { mutableStateOf(age) }

    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(onClick = { onSave(newName, newAge) }) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        },
        title = { Text("Edit Profile") },
        text = {
            Column {
                OutlinedTextField(
                    value = newName,
                    onValueChange = { newName = it },
                    label = { Text("Name") },
                    singleLine = true
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = newAge,
                    onValueChange = { newAge = it },
                    label = { Text("Age") },
                    singleLine = true
                )
            }
        }
    )
}
