package edu.bluejack24_2.actionknight.presentation.ui.auth.login

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import edu.bluejack24_2.actionknight.presentation.component.biometric.BiometricDebugPanel
import edu.bluejack24_2.actionknight.presentation.component.biometric.BiometricLoginButton
import edu.bluejack24_2.actionknight.presentation.ui.components.GoogleSignInLauncher
import edu.bluejack24_2.actionknight.presentation.component.biometric.BiometricSavePrompt
import edu.bluejack24_2.actionknight.ui.theme.ActionKnightTheme

@Composable
fun LoginScreen(
    onNavigateToRegister: () -> Unit,
    onNavigateToMain: () -> Unit,
    modifier: Modifier = Modifier
) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var showErrorDialog by remember { mutableStateOf(false) }
    var showBiometricSavePrompt by remember { mutableStateOf(false) }
    var savedEmail by remember { mutableStateOf("") }
    var savedPassword by remember { mutableStateOf("") }
    var biometricRefreshTrigger by remember { mutableStateOf(0) }

    val loginViewModel: LoginViewModel = hiltViewModel()
    val state = loginViewModel.loginState.collectAsState().value
    val colorScheme = MaterialTheme.colorScheme
    val context = LocalContext.current

    LaunchedEffect(key1 = true) {
        if (loginViewModel.isUserLoggedIn()) {
            onNavigateToMain()
        }
    }

    LaunchedEffect(state) {
        if (state.isSuccess) {
            if (email.isNotBlank() && password.isNotBlank()) {
                savedEmail = email
                savedPassword = password
                showBiometricSavePrompt = true
                android.util.Log.d("LoginScreen", "Setting showBiometricSavePrompt = true")
            }
            loginViewModel.clearState()
            onNavigateToMain()
        }
        if (state.errorMessage != null) {
            showErrorDialog = true
        }
    }

    if (showErrorDialog && state.errorMessage != null) {
        AlertDialog(
            onDismissRequest = { 
                showErrorDialog = false
                loginViewModel.clearState()
            },
            icon = {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "Error",
                    tint = colorScheme.error,
                    modifier = Modifier.size(32.dp)
                )
            },
            title = {
                Text(
                    text = "Login Error",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = colorScheme.error
                )
            },
            text = {
                Text(
                    text = state.errorMessage,
                    style = MaterialTheme.typography.bodyMedium,
                    textAlign = TextAlign.Center,
                    color = colorScheme.onSurface
                )
            },
            confirmButton = {
                TextButton(
                    onClick = { 
                        showErrorDialog = false
                        loginViewModel.clearState()
                    }
                ) {
                    Text(
                        text = "OK",
                        color = colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            containerColor = colorScheme.surface,
            shape = RoundedCornerShape(16.dp)
        )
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
            Text("Welcome Back", style = MaterialTheme.typography.headlineSmall)

            Spacer(Modifier.height(16.dp))

            TextField(
                value = email,
                onValueChange = { email = it },
                label = { Text("Email") },
                placeholder = { Text("Enter your email") },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                singleLine = true,
                enabled = !state.isLoading,
                isError = state.errorMessage?.contains("Email") == true || state.errorMessage?.contains("email") == true,
                colors = TextFieldDefaults.colors(
                    focusedIndicatorColor = colorScheme.primary,
                    unfocusedIndicatorColor = colorScheme.outline,
                    errorIndicatorColor = colorScheme.error,
                    focusedContainerColor = colorScheme.surfaceVariant,
                    unfocusedContainerColor = colorScheme.surfaceVariant,
                    errorContainerColor = colorScheme.errorContainer,
                    cursorColor = colorScheme.primary,
                    focusedLabelColor = colorScheme.primary,
                    unfocusedLabelColor = colorScheme.onSurfaceVariant,
                    errorLabelColor = colorScheme.error
                )
            )

            Spacer(Modifier.height(12.dp))

            TextField(
                value = password,
                onValueChange = { password = it },
                label = { Text("Password") },
                placeholder = { Text("Enter your password") },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                singleLine = true,
                enabled = !state.isLoading,
                isError = state.errorMessage?.contains("Password") == true || state.errorMessage?.contains("password") == true,
                visualTransformation = PasswordVisualTransformation(),
                colors = TextFieldDefaults.colors(
                    focusedIndicatorColor = colorScheme.primary,
                    unfocusedIndicatorColor = colorScheme.outline,
                    errorIndicatorColor = colorScheme.error,
                    focusedContainerColor = colorScheme.surfaceVariant,
                    unfocusedContainerColor = colorScheme.surfaceVariant,
                    errorContainerColor = colorScheme.errorContainer,
                    cursorColor = colorScheme.primary,
                    focusedLabelColor = colorScheme.primary,
                    unfocusedLabelColor = colorScheme.onSurfaceVariant,
                    errorLabelColor = colorScheme.error
                )
            )

            Spacer(Modifier.height(20.dp))

            Button(
                onClick = { loginViewModel.login(email, password) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                enabled = !state.isLoading && email.isNotBlank() && password.isNotBlank(),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = colorScheme.primary,
                    disabledContainerColor = colorScheme.primary.copy(alpha = 0.6f)
                )
            ) {
                if (state.isLoading) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            color = colorScheme.onPrimary,
                            strokeWidth = 2.dp
                        )
                        Text(
                            text = "Logging in...",
                            color = colorScheme.onPrimary,
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                } else {
                    Text(
                        text = "Login",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                HorizontalDivider(
                    modifier = Modifier.weight(1f),
                    color = colorScheme.outline.copy(alpha = 0.5f)
                )
                Text(
                    text = "OR",
                    modifier = Modifier.padding(horizontal = 16.dp),
                    style = MaterialTheme.typography.bodySmall,
                    color = colorScheme.onSurfaceVariant
                )
                HorizontalDivider(
                    modifier = Modifier.weight(1f),
                    color = colorScheme.outline.copy(alpha = 0.5f)
                )
            }

            Spacer(Modifier.height(12.dp))

            BiometricLoginButton(
                onSuccess = { biometricEmail, biometricPassword ->
                    loginViewModel.loginWithBiometric(biometricEmail, biometricPassword)
                },
                onError = { errorMessage ->
                    loginViewModel.showError(errorMessage)
                },
                isEnabled = !state.isLoading,
                refreshKey = biometricRefreshTrigger
            )

            Spacer(Modifier.height(8.dp))

            BiometricDebugPanel(
                refreshKey = biometricRefreshTrigger,
                onCredentialsCleared = {
                    biometricRefreshTrigger += 1
                }
            )

            Spacer(Modifier.height(12.dp))

            GoogleSignInLauncher(
                buttonText = "Continue with Google",
                isLoading = state.isLoading,
                onSuccess = { idToken ->
                    loginViewModel.loginWithGoogle(idToken)
                },
                onError = { errorMessage ->
                    loginViewModel.showError(errorMessage)
                }
            )

            Spacer(Modifier.height(12.dp))

            TextButton(
                onClick = {
                    loginViewModel.clearState()
                    onNavigateToRegister()
                },
                enabled = !state.isLoading,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Don't have an account? Register",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colorScheme.primary
                )
            }

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
                colors = CardDefaults.cardColors(
                    containerColor = colorScheme.primaryContainer.copy(alpha = 0.3f)
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "Password Requirements:",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = colorScheme.primary
                    )
                    Text(
                        text = "• Email must contain @ and .com",
                        style = MaterialTheme.typography.bodySmall,
                        color = colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "• Password must be longer than 8 characters",
                        style = MaterialTheme.typography.bodySmall,
                        color = colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "• Password must contain both letters and numbers",
                        style = MaterialTheme.typography.bodySmall,
                        color = colorScheme.onSurfaceVariant
                    )
                }
            }
        }
        
        if (showBiometricSavePrompt) {
            android.util.Log.d("LoginScreen", "Showing BiometricSavePrompt")
            BiometricSavePrompt(
                email = savedEmail,
                password = savedPassword,
                onSaveSuccess = {
                    showBiometricSavePrompt = false
                    biometricRefreshTrigger += 1
                    onNavigateToMain()
                },
                onSaveError = { errorMessage ->
                    showBiometricSavePrompt = false
                    onNavigateToMain()
                },
                onDismiss = {
                    showBiometricSavePrompt = false
                    onNavigateToMain()
                }
            )
        }
    }
}


@Preview(showBackground = true)
@Composable
fun LoginScreenPreview() {
    ActionKnightTheme {
        LoginScreen(
            onNavigateToRegister = { },
            onNavigateToMain = {}
        )
    }
}