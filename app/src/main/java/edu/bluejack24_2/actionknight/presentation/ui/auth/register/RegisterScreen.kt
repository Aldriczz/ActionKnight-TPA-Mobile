package edu.bluejack24_2.actionknight.presentation.ui.auth.register

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import edu.bluejack24_2.actionknight.ui.theme.ActionKnightTheme

@Composable
fun RegisterScreen(
    onNavigateToLogin: () -> Unit,
    onNavigateToMain: () -> Unit,
    modifier: Modifier = Modifier
) {
    val registerViewModel: RegisterViewModel = hiltViewModel()
    val state = registerViewModel.registerState.collectAsState().value
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var username by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var profilePictureUri by remember { mutableStateOf<Uri?>(null) }
    val colorScheme = MaterialTheme.colorScheme

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri -> profilePictureUri = uri }

    LaunchedEffect(true) {
        if (registerViewModel.isUserLoggedIn()) {
            registerViewModel.clearState()
            onNavigateToMain()
        }
    }

    LaunchedEffect(state) {
        if (state.isSuccess) {
            registerViewModel.clearState()
            onNavigateToMain()
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(colorScheme.background),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .padding(24.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(colorScheme.surface)
                .padding(24.dp)
                .fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("Create Account", style = MaterialTheme.typography.headlineSmall)

            Spacer(Modifier.height(16.dp))

            // Profile Picture Selector
            Button(
                onClick = {
                    photoPickerLauncher.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                    )
                },
                enabled = !state.isLoading
            ) {
                Text("Select Profile Picture")
            }

            profilePictureUri?.let { uri ->
                Spacer(Modifier.height(8.dp))
                AsyncImage(
                    model = uri,
                    contentDescription = "Profile Picture",
                    modifier = Modifier
                        .size(80.dp)
                        .clip(RoundedCornerShape(40.dp))
                )
            }

            Spacer(Modifier.height(12.dp))

            @Composable
            fun textFieldColors() = TextFieldDefaults.colors(
                focusedIndicatorColor = colorScheme.primary,
                unfocusedIndicatorColor = colorScheme.outline,
                focusedContainerColor = colorScheme.surfaceVariant,
                unfocusedContainerColor = colorScheme.surfaceVariant,
                cursorColor = colorScheme.primary,
                focusedLabelColor = colorScheme.primary,
                unfocusedLabelColor = colorScheme.onSurfaceVariant
            )

            TextField(
                value = username,
                onValueChange = { username = it },
                label = { Text("Username") },
                modifier = Modifier.fillMaxWidth().height(56.dp),
                singleLine = true,
                enabled = !state.isLoading,
                colors = textFieldColors()
            )

            Spacer(Modifier.height(12.dp))

            TextField(
                value = email,
                onValueChange = { email = it },
                label = { Text("Email") },
                modifier = Modifier.fillMaxWidth().height(56.dp),
                singleLine = true,
                enabled = !state.isLoading,
                colors = textFieldColors()
            )

            Spacer(Modifier.height(12.dp))

            TextField(
                value = password,
                onValueChange = { password = it },
                label = { Text("Password") },
                modifier = Modifier.fillMaxWidth().height(56.dp),
                singleLine = true,
                enabled = !state.isLoading,
                visualTransformation = PasswordVisualTransformation(),
                colors = textFieldColors()
            )

            Spacer(Modifier.height(12.dp))

            TextField(
                value = confirmPassword,
                onValueChange = { confirmPassword = it },
                label = { Text("Confirm Password") },
                modifier = Modifier.fillMaxWidth().height(56.dp),
                singleLine = true,
                enabled = !state.isLoading,
                visualTransformation = PasswordVisualTransformation(),
                colors = textFieldColors()
            )

            Spacer(Modifier.height(20.dp))

            val isFormValid = email.isNotBlank() &&
                    password.isNotBlank() &&
                    username.isNotBlank() &&
                    password == confirmPassword

            Button(
                onClick = {
                    registerViewModel.register(email, password, username, profilePictureUri)
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = !state.isLoading && isFormValid,
                shape = RoundedCornerShape(16.dp)
            ) {
                if (state.isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        color = colorScheme.onPrimary,
                        strokeWidth = 2.dp
                    )
                } else {
                    Text("Register")
                }
            }

            Spacer(Modifier.height(12.dp))

            TextButton(
                onClick = onNavigateToLogin,
                enabled = !state.isLoading
            ) {
                Text("Already have an account? Login")
            }

            state.errorMessage?.let { error ->
                Spacer(Modifier.height(8.dp))
                Text(
                    text = error,
                    color = colorScheme.error,
                    style = MaterialTheme.typography.bodySmall
                )
            }

            if (password != confirmPassword && confirmPassword.isNotBlank()) {
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "Passwords do not match",
                    color = colorScheme.error,
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun RegisterScreenPreview() {
    ActionKnightTheme {
        RegisterScreen(
            onNavigateToLogin = { },
            onNavigateToMain = {}
        )
    }
}