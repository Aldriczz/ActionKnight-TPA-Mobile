package edu.bluejack24_2.actionknight.presentation.ui.edit_profile

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.zIndex
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import coil.compose.rememberAsyncImagePainter
import edu.bluejack24_2.actionknight.data.model.AvatarItem
import edu.bluejack24_2.actionknight.data.model.BannerItem
import edu.bluejack24_2.actionknight.presentation.ui.profile.ProfileViewModel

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
    val selectedAvatarUrl by viewModel.selectedAvatarUrl.collectAsState()
    val selectedBannerUrl by viewModel.selectedBannerUrl.collectAsState()
    val avatarBannerState = viewModel.avatarBannerState.collectAsState().value

    var username by remember { mutableStateOf("") }
    var age by remember { mutableStateOf("") }
    var selectedProfilePictureUri by remember { mutableStateOf<Uri?>(null) }
    var photoProfileUrl by remember { mutableStateOf("") }

    var selectedBannerId by remember { mutableStateOf("14aba60e-373b-4c0a-bc2b-6bd43eaf4f21") }
    var selectedAvatarId by remember { mutableStateOf("be422815-80ae-47a3-b421-7a401d24455a") }

    var tempSelectedBannerId by remember { mutableStateOf("") }
    var tempSelectedAvatarId by remember { mutableStateOf("") }

    var usernameError by remember { mutableStateOf<String?>(null) }
    var ageError by remember { mutableStateOf<String?>(null) }
    var isCheckingUsername by remember { mutableStateOf(false) }

    val bannerModalOpen = remember { mutableStateOf(false) }
    val avatarModalOpen = remember { mutableStateOf(false) }

    val currentDisplayBannerUrl = remember(tempSelectedBannerId, selectedBannerUrl, ownedBanners) {
        derivedStateOf {
            if (tempSelectedBannerId.isNotEmpty()) {
                ownedBanners.find { it.bannerId == tempSelectedBannerId }?.pictureUrl
            } else {
                selectedBannerUrl
            }
        }
    }.value

    val currentDisplayAvatarUrl =
        remember(tempSelectedAvatarId, selectedAvatarUrl, ownedAvatars, selectedAvatarId) {
            derivedStateOf {
                val currentAvatarId =
                    if (tempSelectedAvatarId.isNotEmpty()) tempSelectedAvatarId else selectedAvatarId

                if (currentAvatarId == "be422815-80ae-47a3-b421-7a401d24455a") {
                    "https://res.cloudinary.com/dq1eyseqs/image/upload/v1753695886/vgjnme28swzzzjtlprww.png"
                } else if (currentAvatarId.isNotEmpty()) {
                    ownedAvatars.find { it.avatarId == currentAvatarId }?.pictureUrl
                        ?: "https://res.cloudinary.com/dq1eyseqs/image/upload/v1753695886/vgjnme28swzzzjtlprww.png"
                } else {
                    selectedAvatarUrl
                        ?: "https://res.cloudinary.com/dq1eyseqs/image/upload/v1753695886/vgjnme28swzzzjtlprww.png"
                }
            }
        }.value

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        selectedProfilePictureUri = uri
    }

    fun validateForm(): Boolean {
        var isValid = true

        usernameError = null
        ageError = null

        if (username.isBlank()) {
            usernameError = "Username is required"
            isValid = false
        } else if (username.length < 3) {
            usernameError = "Username must be at least 3 characters"
            isValid = false
        }

        if (age.isNotBlank()) {
            val ageInt = age.toIntOrNull()
            if (ageInt == null || ageInt < 13 || ageInt > 120) {
                ageError = "Age must be between 13 and 120"
                isValid = false
            }
        }

        return isValid
    }


    LaunchedEffect(username) {
        if (username.isNotBlank() && username.length >= 3 && user?.username != username) {
            isCheckingUsername = true
            kotlinx.coroutines.delay(500)
            viewModel.checkUsernameAvailability(username, user?.username ?: "") { error ->
                usernameError = error
                isCheckingUsername = false
            }
        } else {
            isCheckingUsername = false
        }
    }

    LaunchedEffect(Unit) {
        viewModel.getCurrentUserInfo()
    }

    LaunchedEffect(user) {
        user?.let {
            username = it.username
            age = it.age.toString()
            photoProfileUrl = it.profilePicture
            selectedBannerId = it.bannerId
            selectedAvatarId = it.avatarId
            tempSelectedBannerId = it.bannerId
            tempSelectedAvatarId = it.avatarId
        }
    }

    LaunchedEffect(editState.isSuccess) {
        if (editState.isSuccess) {
            viewModel.getCurrentUserInfo()
            onNavigateToProfile()
        }
    }

    if (profileState.isLoading) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }

    if (profileState.errorMessage != null || avatarBannerState.errorMessage != null) {
        val errorMessage = profileState.errorMessage ?: avatarBannerState.errorMessage
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text(
                text = "Error: $errorMessage",
                color = MaterialTheme.colorScheme.error
            )
        }
        return
    }

    Scaffold(
        contentWindowInsets = WindowInsets.systemBars
    ) { paddingValues ->
        Box(modifier = Modifier.fillMaxSize().padding(paddingValues)) {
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
                    AsyncImage(
                        model = currentDisplayBannerUrl ?: "",
                        contentDescription = "Banner",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )

                    IconButton(
                        onClick = onNavigateToProfile,
                        modifier = Modifier
                            .padding(16.dp)
                            .align(Alignment.TopStart)
                            .background(
                                MaterialTheme.colorScheme.surface.copy(alpha = 0.9f),
                                CircleShape
                            )
                    ) {
                        Icon(
                            Icons.Default.ArrowBack,
                            contentDescription = "Back",
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    IconButton(
                        onClick = {
                            tempSelectedBannerId = selectedBannerId
                            bannerModalOpen.value = true
                        },
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(16.dp)
                            .background(
                                MaterialTheme.colorScheme.surface.copy(alpha = 0.9f),
                                CircleShape
                            )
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
                            .size(90.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(90.dp)
                                .background(MaterialTheme.colorScheme.surface, CircleShape)
                                .border(1.dp, MaterialTheme.colorScheme.surface, CircleShape)
                                .clickable {
                                    photoPickerLauncher.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Image(
                                painter = rememberAsyncImagePainter(
                                    selectedProfilePictureUri ?: photoProfileUrl
                                ),
                                contentDescription = "Profile Picture",
                                modifier = Modifier
                                    .size(82.dp)
                                    .clip(CircleShape),
                                contentScale = ContentScale.Crop
                            )

                            Image(
                                painter = rememberAsyncImagePainter(currentDisplayAvatarUrl),
                                contentDescription = "Avatar Frame",
                                modifier = Modifier.size(90.dp),
                                contentScale = ContentScale.Fit
                            )
                        }

                        IconButton(
                            onClick = {
                                selectedProfilePictureUri = null
                                photoProfileUrl =
                                    "https://res.cloudinary.com/dq1eyseqs/image/upload/v1753696158/gnxvhysvcxvqpkx7nj6m.png"
                            },
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .offset(x = (-12).dp, y = (-12).dp)
                                .size(28.dp)
                                .background(
                                    MaterialTheme.colorScheme.error,
                                    CircleShape
                                )
                                .zIndex(3f)
                        ) {
                            Icon(
                                Icons.Default.Close,
                                contentDescription = "Remove Profile Picture",
                                tint = MaterialTheme.colorScheme.onError,
                                modifier = Modifier.size(14.dp)
                            )
                        }

                        IconButton(
                            onClick = {
                                tempSelectedAvatarId = selectedAvatarId
                                avatarModalOpen.value = true
                            },
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .offset(x = 12.dp, y = 12.dp)
                                .size(28.dp)
                                .background(
                                    MaterialTheme.colorScheme.primary,
                                    CircleShape
                                )
                                .zIndex(3f)
                        ) {
                            Icon(
                                Icons.Default.Edit,
                                contentDescription = "Change Avatar",
                                tint = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 16.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .background(MaterialTheme.colorScheme.surface)
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Edit Profile",
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    user?.let { currentUser ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surfaceVariant
                            ),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp)
                            ) {
                                Text(
                                    text = "Current Profile Info",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "Username: ${currentUser.username}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = "Age: ${currentUser.age ?: "Not set"}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                    }

                    TextField(
                        value = username,
                        onValueChange = {
                            username = it
                            usernameError = null
                            isCheckingUsername = false
                        },
                        label = { Text("Username") },
                        placeholder = { Text("Enter your username") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp),
                        singleLine = true,
                        isError = usernameError != null,
                        trailingIcon = {
                            if (isCheckingUsername) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(20.dp),
                                    strokeWidth = 2.dp
                                )
                            }
                        },
                        colors = TextFieldDefaults.colors(
                            focusedIndicatorColor = MaterialTheme.colorScheme.primary,
                            unfocusedIndicatorColor = MaterialTheme.colorScheme.outline,
                            errorIndicatorColor = MaterialTheme.colorScheme.error,
                            focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                            errorContainerColor = MaterialTheme.colorScheme.errorContainer,
                            cursorColor = MaterialTheme.colorScheme.primary,
                            focusedLabelColor = MaterialTheme.colorScheme.primary,
                            unfocusedLabelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            errorLabelColor = MaterialTheme.colorScheme.error
                        )
                    )

                    usernameError?.let {
                        Text(
                            text = it,
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    TextField(
                        value = age,
                        onValueChange = {
                            if (it.all { char -> char.isDigit() } || it.isEmpty()) {
                                age = it
                                ageError = null
                            }
                        },
                        label = { Text("Age (Optional)") },
                        placeholder = { Text("Enter your age") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp),
                        singleLine = true,
                        isError = ageError != null,
                        colors = TextFieldDefaults.colors(
                            focusedIndicatorColor = MaterialTheme.colorScheme.primary,
                            unfocusedIndicatorColor = MaterialTheme.colorScheme.outline,
                            errorIndicatorColor = MaterialTheme.colorScheme.error,
                            focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                            errorContainerColor = MaterialTheme.colorScheme.errorContainer,
                            cursorColor = MaterialTheme.colorScheme.primary,
                            focusedLabelColor = MaterialTheme.colorScheme.primary,
                            unfocusedLabelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            errorLabelColor = MaterialTheme.colorScheme.error
                        )
                    )

                    ageError?.let {
                        Text(
                            text = it,
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(32.dp))

                    OutlinedButton(
                        onClick = onNavigateToShop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = Color.Transparent,
                            contentColor = MaterialTheme.colorScheme.primary
                        ),
                        border = ButtonDefaults.outlinedButtonBorder.copy(
                            width = 1.dp,
                        )
                    ) {
                        Text(
                            text = "Open Shop",
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Button(
                        onClick = {
                            if (validateForm() && !isCheckingUsername && usernameError == null) {
                                viewModel.saveProfileChanges(
                                    username = username,
                                    age = if (age.isNotBlank()) age.toInt() else 0,
                                    profilePictureUri = selectedProfilePictureUri,
                                    selectedBannerId = if (tempSelectedBannerId.isNotEmpty()) tempSelectedBannerId else selectedBannerId,
                                    selectedAvatarId = if (tempSelectedAvatarId.isNotEmpty()) tempSelectedAvatarId else selectedAvatarId,
                                    profilePictureUrl = if (selectedProfilePictureUri == null && photoProfileUrl == "https://res.cloudinary.com/dq1eyseqs/image/upload/v1753696158/gnxvhysvcxvqpkx7nj6m.png") photoProfileUrl else null
                                )
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp),
                        shape = RoundedCornerShape(16.dp),
                        enabled = !editState.isLoading && !isCheckingUsername && usernameError == null && username.isNotBlank() && username.length >= 3,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            disabledContainerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.6f)
                        )
                    ) {
                        if (editState.isLoading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                        } else {
                            Text(
                                text = "Save Changes",
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                        }
                    }

                    if (editState.errorMessage != null) {
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = editState.errorMessage.toString(),
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall,
                            textAlign = TextAlign.Center
                        )
                    }

                    Spacer(modifier = Modifier.height(40.dp))
                }

                Spacer(modifier = Modifier.height(100.dp))
            }

            if (profileState.isLoading || avatarBannerState.isLoading) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(MaterialTheme.colorScheme.scrim.copy(alpha = 0.6f)),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }

        if (avatarModalOpen.value) {
            Dialog(
                onDismissRequest = { avatarModalOpen.value = false },
                properties = DialogProperties(
                    dismissOnBackPress = true,
                    dismissOnClickOutside = true,
                    usePlatformDefaultWidth = false
                )
            ) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth(0.95f)
                        .fillMaxHeight(0.8f),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    )
                ) {
                    Column(
                        modifier = Modifier.fillMaxSize()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Select Avatar Frame",
                                style = MaterialTheme.typography.headlineSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            IconButton(
                                onClick = { avatarModalOpen.value = false }
                            ) {
                                Icon(
                                    Icons.Default.Close,
                                    contentDescription = "Close",
                                    tint = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }

                        LazyVerticalGrid(
                            columns = GridCells.Fixed(2),
                            contentPadding = PaddingValues(16.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            item {
                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .aspectRatio(1f)
                                        .clickable {
                                            tempSelectedAvatarId = ""
                                        },
                                    shape = RoundedCornerShape(12.dp),
                                    colors = CardDefaults.cardColors(
                                        containerColor = if (tempSelectedAvatarId.isEmpty()) {
                                            MaterialTheme.colorScheme.primaryContainer
                                        } else {
                                            MaterialTheme.colorScheme.surfaceVariant
                                        }
                                    ),
                                    border = if (tempSelectedAvatarId.isEmpty()) {
                                        ButtonDefaults.outlinedButtonBorder.copy(
                                            width = 2.dp,
                                        )
                                    } else null
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .padding(12.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Close,
                                            contentDescription = "Remove Avatar",
                                            modifier = Modifier.size(40.dp),
                                            tint = if (tempSelectedAvatarId.isEmpty()) {
                                                MaterialTheme.colorScheme.onPrimaryContainer
                                            } else {
                                                MaterialTheme.colorScheme.onSurfaceVariant
                                            }
                                        )

                                        Spacer(modifier = Modifier.height(8.dp))

                                        Text(
                                            text = "Remove Avatar",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = if (tempSelectedAvatarId.isEmpty()) {
                                                MaterialTheme.colorScheme.onPrimaryContainer
                                            } else {
                                                MaterialTheme.colorScheme.onSurfaceVariant
                                            },
                                            textAlign = TextAlign.Center,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }

                            items(ownedAvatars) { avatar ->
                                AvatarSelectionItem(
                                    avatar = avatar,
                                    isSelected = tempSelectedAvatarId == avatar.avatarId,
                                    onClick = {
                                        tempSelectedAvatarId = avatar.avatarId
                                    }
                                )
                            }
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    tempSelectedAvatarId = selectedAvatarId
                                    avatarModalOpen.value = false
                                },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text("Cancel")
                            }

                            Button(
                                onClick = {
                                    selectedAvatarId = tempSelectedAvatarId
                                    avatarModalOpen.value = false
                                },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text("Confirm")
                            }
                        }
                    }
                }
            }
        }

        if (bannerModalOpen.value) {
            Dialog(
                onDismissRequest = { bannerModalOpen.value = false },
                properties = DialogProperties(
                    dismissOnBackPress = true,
                    dismissOnClickOutside = true,
                    usePlatformDefaultWidth = false
                )
            ) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth(0.95f)
                        .fillMaxHeight(0.8f),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    )
                ) {
                    Column(
                        modifier = Modifier.fillMaxSize()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Select Banner",
                                style = MaterialTheme.typography.headlineSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            IconButton(
                                onClick = { bannerModalOpen.value = false }
                            ) {
                                Icon(
                                    Icons.Default.Close,
                                    contentDescription = "Close",
                                    tint = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }

                        LazyVerticalGrid(
                            columns = GridCells.Fixed(1),
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            item {
                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(120.dp)
                                        .clickable {
                                            tempSelectedBannerId = ""
                                        },
                                    shape = RoundedCornerShape(12.dp),
                                    colors = CardDefaults.cardColors(
                                        containerColor = if (tempSelectedBannerId.isEmpty()) {
                                            MaterialTheme.colorScheme.primaryContainer
                                        } else {
                                            MaterialTheme.colorScheme.surfaceVariant
                                        }
                                    ),
                                    border = if (tempSelectedBannerId.isEmpty()) {
                                        ButtonDefaults.outlinedButtonBorder.copy(
                                            width = 2.dp,
                                        )
                                    } else null
                                ) {
                                    Box(
                                        modifier = Modifier.fillMaxSize(),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Column(
                                            horizontalAlignment = Alignment.CenterHorizontally
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Close,
                                                contentDescription = "Remove Banner",
                                                modifier = Modifier.size(40.dp),
                                                tint = if (tempSelectedBannerId.isEmpty()) {
                                                    MaterialTheme.colorScheme.onPrimaryContainer
                                                } else {
                                                    MaterialTheme.colorScheme.onSurfaceVariant
                                                }
                                            )

                                            Spacer(modifier = Modifier.height(8.dp))

                                            Text(
                                                text = "Remove Banner",
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = if (tempSelectedBannerId.isEmpty()) {
                                                    MaterialTheme.colorScheme.onPrimaryContainer
                                                } else {
                                                    MaterialTheme.colorScheme.onSurfaceVariant
                                                },
                                                textAlign = TextAlign.Center
                                            )
                                        }
                                    }
                                }
                            }

                            items(ownedBanners) { banner ->
                                BannerSelectionItem(
                                    banner = banner,
                                    isSelected = tempSelectedBannerId == banner.bannerId,
                                    onClick = {
                                        tempSelectedBannerId = banner.bannerId
                                    }
                                )
                            }
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    tempSelectedBannerId = selectedBannerId
                                    bannerModalOpen.value = false
                                },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text("Cancel")
                            }

                            Button(
                                onClick = {
                                    selectedBannerId = tempSelectedBannerId
                                    bannerModalOpen.value = false
                                },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text("Confirm")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AvatarSelectionItem(
    avatar: AvatarItem,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(1f)
            .clickable { onClick() },
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) {
                MaterialTheme.colorScheme.primaryContainer
            } else {
                MaterialTheme.colorScheme.surfaceVariant
            }
        ),
        border = if (isSelected) {
            ButtonDefaults.outlinedButtonBorder.copy(
                width = 2.dp,
            )
        } else null
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            AsyncImage(
                model = avatar.pictureUrl,
                contentDescription = avatar.name,
                modifier = Modifier
                    .size(80.dp)
                    .clip(CircleShape),
                contentScale = ContentScale.Fit
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = avatar.name,
                style = MaterialTheme.typography.bodySmall,
                color = if (isSelected) {
                    MaterialTheme.colorScheme.onPrimaryContainer
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                },
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun BannerSelectionItem(
    banner: BannerItem,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(120.dp)
            .clickable { onClick() },
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) {
                MaterialTheme.colorScheme.primaryContainer
            } else {
                MaterialTheme.colorScheme.surfaceVariant
            }
        ),
        border = if (isSelected) {
            ButtonDefaults.outlinedButtonBorder.copy(
                width = 2.dp,
            )
        } else null
    ) {
        Box(
            modifier = Modifier.fillMaxSize()
        ) {
            AsyncImage(
                model = banner.pictureUrl,
                contentDescription = banner.name,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter)
                    .background(
                        MaterialTheme.colorScheme.scrim.copy(alpha = 0.7f)
                    )
                    .padding(8.dp)
            ) {
                Text(
                    text = banner.name,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth(),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}