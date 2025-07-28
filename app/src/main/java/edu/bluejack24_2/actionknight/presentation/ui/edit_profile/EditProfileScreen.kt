package edu.bluejack24_2.actionknight.presentation.ui.profile

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import edu.bluejack24_2.actionknight.data.model.AvatarItem
import edu.bluejack24_2.actionknight.data.model.BannerItem

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditProfileScreen(
    onNavigateToProfile: () -> Unit,
    onNavigateToShop: () -> Unit
) {
    val viewModel: ProfileViewModel = hiltViewModel()
    val user by viewModel.user.collectAsState()
    val profileState by viewModel.profileState.collectAsState()
    val editState by viewModel.editProfileState.collectAsState()
    val ownedAvatars by viewModel.ownedAvatars.collectAsState()
    val ownedBanners by viewModel.ownedBanners.collectAsState()

    var username by remember { mutableStateOf("") }
    var selectedProfilePictureUri by remember { mutableStateOf<Uri?>(null) }
    var selectedBannerId by remember { mutableStateOf("") }
    var selectedAvatarId by remember { mutableStateOf("") }

    val bannerModalOpen = remember { mutableStateOf(false) }
    val avatarModalOpen = remember { mutableStateOf(false) }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri -> selectedProfilePictureUri = uri }

    LaunchedEffect(Unit) {
        viewModel.getCurrentUserInfo()
        viewModel.loadOwnedItems()
    }

    LaunchedEffect(user) {
        user?.let {
            username = it.username
            selectedAvatarId = it.avatarId
            selectedBannerId = it.bannerId
        }
    }

    LaunchedEffect(editState.isSuccess) {
        if (editState.isSuccess) {
            onNavigateToProfile()
        }
    }

    if (profileState.isLoading) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }

    if (profileState.errorMessage != null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text(
                text = "Error: ${profileState.errorMessage}",
                color = MaterialTheme.colorScheme.error
            )
        }
        return
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .verticalScroll(rememberScrollState())
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
                    .background(MaterialTheme.colorScheme.surfaceVariant)
            ) {
                val selectedBanner = ownedBanners.find { it.bannerId == selectedBannerId }
                selectedBanner?.let {
                    AsyncImage(
                        model = it.pictureUrl,
                        contentDescription = "Banner",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }

                IconButton(
                    onClick = onNavigateToProfile,
                    modifier = Modifier
                        .padding(12.dp)
                        .align(Alignment.TopStart)
                        .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.9f), CircleShape)
                ) {
                    Icon(
                        Icons.Default.ArrowBack,
                        contentDescription = "Back",
                        tint = MaterialTheme.colorScheme.onSurface
                    )
                }

                IconButton(
                    onClick = { bannerModalOpen.value = true },
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(12.dp)
                        .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.9f), CircleShape)
                ) {
                    Icon(
                        Icons.Default.Edit,
                        contentDescription = "Change Banner",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }

                Box(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(start = 20.dp, bottom = 16.dp)
                        .size(90.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surface)
                        .clickable {
                            photoPickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                    contentAlignment = Alignment.Center
                ) {
                    if (selectedProfilePictureUri != null) {
                        AsyncImage(
                            model = selectedProfilePictureUri,
                            contentDescription = "Selected Profile Picture",
                            modifier = Modifier
                                .size(90.dp)
                                .clip(CircleShape)
                                .border(6.dp, MaterialTheme.colorScheme.surface, CircleShape),
                            contentScale = ContentScale.Crop
                        )
                    } else {
                        AsyncImage(
                            model = user?.profilePicture,
                            contentDescription = "Current Profile Picture",
                            modifier = Modifier
                                .size(90.dp)
                                .clip(CircleShape)
                                .border(6.dp, MaterialTheme.colorScheme.surface, CircleShape),
                            contentScale = ContentScale.Crop
                        )
                    }
                }

                IconButton(
                    onClick = { avatarModalOpen.value = true },
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(end = 20.dp, bottom = 16.dp)
                        .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.9f), CircleShape)
                ) {
                    Icon(
                        Icons.Default.Edit,
                        contentDescription = "Change Avatar",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Edit Profile",
                style = MaterialTheme.typography.titleLarge,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
                color = MaterialTheme.colorScheme.onBackground
            )

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = username,
                onValueChange = { username = it },
                label = { Text("Username") },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 32.dp),
                shape = RoundedCornerShape(12.dp)
            )

            Spacer(modifier = Modifier.height(32.dp))

            Button(
                onClick = onNavigateToShop,
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .padding(horizontal = 32.dp),
                shape = RoundedCornerShape(20.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.secondary
                )
            ) {
                Text("Open Shop")
            }

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = {
                    viewModel.saveProfileChanges(
                        username = username,
                        profilePictureUri = selectedProfilePictureUri,
                        selectedBannerId = selectedBannerId,
                        selectedAvatarId = selectedAvatarId
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 32.dp),
                shape = RoundedCornerShape(16.dp),
                enabled = !editState.isLoading && username.isNotBlank()
            ) {
                if (editState.isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                } else {
                    Text("Save Changes")
                }
            }

            if (editState.errorMessage != null) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = editState.errorMessage.toString(),
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(horizontal = 32.dp),
                    textAlign = TextAlign.Center
                )
            }

            Spacer(modifier = Modifier.height(40.dp))
        }

        if (bannerModalOpen.value) {
            OwnedBannerModal(
                title = "Choose a Banner",
                items = ownedBanners,
                selectedBannerId = selectedBannerId,
                onSelect = {
                    selectedBannerId = it.bannerId
                    bannerModalOpen.value = false
                },
                onDismiss = { bannerModalOpen.value = false }
            )
        }

        if (avatarModalOpen.value) {
            OwnedAvatarModal(
                title = "Choose an Avatar",
                items = ownedAvatars,
                selectedAvatarId = selectedAvatarId,
                onSelect = {
                    selectedAvatarId = it.avatarId
                    avatarModalOpen.value = false
                },
                onDismiss = { avatarModalOpen.value = false }
            )
        }
    }
}

@Composable
fun OwnedBannerModal(
    title: String,
    items: List<BannerItem>,
    selectedBannerId: String,
    onSelect: (BannerItem) -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium
            )
        },
        text = {
            if (items.isEmpty()) {
                Box(
                    modifier = Modifier
                        .height(200.dp)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No banners available. Visit the shop to purchase banners!",
                        style = MaterialTheme.typography.bodyMedium,
                        textAlign = TextAlign.Center
                    )
                }
            } else {
                Column(
                    modifier = Modifier
                        .height(300.dp)
                        .verticalScroll(rememberScrollState())
                ) {
                    items.forEach { item ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onSelect(item) }
                                .padding(8.dp)
                                .background(
                                    if (item.bannerId == selectedBannerId)
                                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f)
                                    else Color.Transparent,
                                    RoundedCornerShape(8.dp)
                                ),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            AsyncImage(
                                model = item.pictureUrl,
                                contentDescription = "Banner preview",
                                modifier = Modifier
                                    .size(60.dp)
                                    .clip(RoundedCornerShape(8.dp)),
                                contentScale = ContentScale.Crop
                            )
                            Spacer(modifier = Modifier.width(16.dp))
                            Column {
                                Text(
                                    text = "Banner",
                                    style = MaterialTheme.typography.bodyMedium
                                )
                                if (item.bannerId == selectedBannerId) {
                                    Text(
                                        text = "Currently selected",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Close")
            }
        }
    )
}

@Composable
fun OwnedAvatarModal(
    title: String,
    items: List<AvatarItem>,
    selectedAvatarId: String,
    onSelect: (AvatarItem) -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium
            )
        },
        text = {
            if (items.isEmpty()) {
                Box(
                    modifier = Modifier
                        .height(200.dp)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No avatars available. Visit the shop to purchase avatars!",
                        style = MaterialTheme.typography.bodyMedium,
                        textAlign = TextAlign.Center
                    )
                }
            } else {
                Column(
                    modifier = Modifier
                        .height(300.dp)
                        .verticalScroll(rememberScrollState())
                ) {
                    items.forEach { item ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onSelect(item) }
                                .padding(8.dp)
                                .background(
                                    if (item.avatarId == selectedAvatarId)
                                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f)
                                    else Color.Transparent,
                                    RoundedCornerShape(8.dp)
                                ),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            AsyncImage(
                                model = item.pictureUrl,
                                contentDescription = "Avatar preview",
                                modifier = Modifier
                                    .size(60.dp)
                                    .clip(RoundedCornerShape(8.dp)),
                                contentScale = ContentScale.Crop
                            )
                            Spacer(modifier = Modifier.width(16.dp))
                            Column {
                                Text(
                                    text = "Avatar",
                                    style = MaterialTheme.typography.bodyMedium
                                )
                                if (item.avatarId == selectedAvatarId) {
                                    Text(
                                        text = "Currently selected",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Close")
            }
        }
    )
}