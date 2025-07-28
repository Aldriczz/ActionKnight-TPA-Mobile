package edu.bluejack24_2.actionknight.presentation.component.biometric

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Face
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.fragment.app.FragmentActivity

/**
 * Biometric login button component
 */
@Composable
fun BiometricLoginButton(
    onSuccess: (email: String, password: String) -> Unit,
    onError: (String) -> Unit,
    isEnabled: Boolean = true,
    refreshKey: Int = 0,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val activity = context as? FragmentActivity

    var biometricHelper by remember { mutableStateOf<BiometricHelper?>(null) }
    var isAvailable by remember { mutableStateOf(false) }
    var hasCredentials by remember { mutableStateOf(false) }

    LaunchedEffect(activity, refreshKey) {
        activity?.let {
            try {
                val helper = BiometricHelper(context, it)
                biometricHelper = helper
                isAvailable = helper.isBiometricAvailable() == BiometricStatus.AVAILABLE
                hasCredentials = helper.hasStoredCredentials()
                android.util.Log.d("BiometricLoginButton", "Initialized: available=$isAvailable, hasCredentials=$hasCredentials, refreshKey=$refreshKey")
            } catch (e: Exception) {
                android.util.Log.e("BiometricLoginButton", "Initialization failed: ${e.message}")
                isAvailable = false
                hasCredentials = false
            }
        }
    }

    if (isAvailable && hasCredentials) {
        OutlinedButton(
            onClick = {
                android.util.Log.d("BiometricLoginButton", "Biometric login button clicked")
                biometricHelper?.getCredentials(
                    onSuccess = { email, password ->
                        android.util.Log.d("BiometricLoginButton", "Credentials retrieved successfully for email: $email")
                        onSuccess(email, password)
                    },
                    onError = { errorMessage ->
                        android.util.Log.e("BiometricLoginButton", "Failed to get credentials: $errorMessage")
                        onError(errorMessage)
                    }
                )
            },
            modifier = modifier
                .fillMaxWidth()
                .height(56.dp),
            enabled = isEnabled,
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.outlinedButtonColors(
                contentColor = MaterialTheme.colorScheme.primary
            )
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Face,
                    contentDescription = "Biometric Login",
                    modifier = Modifier.size(24.dp)
                )
                Text(
                    text = "Login with Biometric",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    } else if (!hasCredentials) {
        Card(
            modifier = modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
            ),
            shape = RoundedCornerShape(8.dp)
        ) {
            Text(
                text = if (!isAvailable) {
                    "Biometric authentication not available on this device"
                } else {
                    "Login with email/password first to enable biometric login"
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(12.dp)
            )
        }
    }
}

@Composable
fun BiometricDebugPanel(
    refreshKey: Int = 0,
    onCredentialsCleared: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val activity = context as? FragmentActivity

    var biometricHelper by remember { mutableStateOf<BiometricHelper?>(null) }
    var hasStoredCredentials by remember { mutableStateOf(false) }
    var isAvailable by remember { mutableStateOf(false) }

    LaunchedEffect(activity, refreshKey) {
        activity?.let {
            try {
                val helper = BiometricHelper(context, it)
                biometricHelper = helper
                hasStoredCredentials = helper.hasStoredCredentials()
                isAvailable = helper.isBiometricAvailable() == BiometricStatus.AVAILABLE
                android.util.Log.d("BiometricDebugPanel", "Initialized: available=$isAvailable, hasCredentials=$hasStoredCredentials, refreshKey=$refreshKey")
            } catch (e: Exception) {
                android.util.Log.e("BiometricDebugPanel", "Initialization failed: ${e.message}")
                hasStoredCredentials = false
                isAvailable = false
            }
        }
    }

    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.3f)
        ),
        shape = RoundedCornerShape(8.dp)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "Debug Info",
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.secondary
            )

            Text(
                text = "• Biometric Available: $isAvailable",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Text(
                text = "• Has Stored Credentials: $hasStoredCredentials",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Text(
                text = "• RefreshKey: $refreshKey",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            if (hasStoredCredentials) {
                OutlinedButton(
                    onClick = {
                        biometricHelper?.clearStoredCredentials()
                        hasStoredCredentials = false
                        android.util.Log.d("BiometricDebugPanel", "Credentials cleared")
                        onCredentialsCleared?.invoke()
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Clear Stored Credentials")
                }
            }

            OutlinedButton(
                onClick = {
                    biometricHelper?.let { helper ->
                        val newHasCredentials = helper.hasStoredCredentials()
                        hasStoredCredentials = newHasCredentials
                        android.util.Log.d("BiometricDebugPanel", "Manual refresh: hasCredentials=$newHasCredentials")
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Manual Refresh")
            }
        }
    }
}
