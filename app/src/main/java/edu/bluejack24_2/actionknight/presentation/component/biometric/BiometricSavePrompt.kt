package edu.bluejack24_2.actionknight.presentation.component.biometric

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Face
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.fragment.app.FragmentActivity

@Composable
fun BiometricSavePrompt(
    email: String,
    password: String,
    onSaveSuccess: () -> Unit,
    onSaveError: (String) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val activity = context as? FragmentActivity
    var isLoading by remember { mutableStateOf(false) }

    val biometricHelper = remember(activity) {
        android.util.Log.d("BiometricSavePrompt", "Creating BiometricHelper, activity=$activity")
        if (activity != null) {
            try {
                val helper = BiometricHelper(context, activity)
                android.util.Log.d("BiometricSavePrompt", "BiometricHelper created successfully")
                helper
            } catch (e: Exception) {
                android.util.Log.e("BiometricSavePrompt", "Failed to create BiometricHelper: ${e.message}")
                null
            }
        } else {
            android.util.Log.e("BiometricSavePrompt", "Activity is null, cannot create BiometricHelper")
            null
        }
    }

    val isBiometricAvailable = remember(biometricHelper) {
        val available = biometricHelper?.isBiometricAvailable() == BiometricStatus.AVAILABLE
        android.util.Log.d("BiometricSavePrompt", "isBiometricAvailable=$available, helper=$biometricHelper")
        available
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Icon(
                imageVector = Icons.Default.Face,
                contentDescription = "Biometric",
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(32.dp)
            )
        },
        title = {
            Text(
                text = "Save for Biometric Login?",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
        },
        text = {
            Text(
                text = if (isBiometricAvailable) {
                    "Would you like to save your credentials securely for quick biometric login next time?"
                } else {
                    "Save your credentials securely. You can use your device PIN/Password for quick login next time."
                },
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        },
        confirmButton = {
            Button(
                onClick = {
                    android.util.Log.d("BiometricSavePrompt", "Save button clicked, biometricHelper=$biometricHelper")
                    if (biometricHelper != null) {
                        isLoading = true
                        android.util.Log.d("BiometricSavePrompt", "Calling saveCredentials")
                        biometricHelper.saveCredentials(
                            email = email,
                            password = password,
                            onSuccess = {
                                android.util.Log.d("BiometricSavePrompt", "Save success callback")
                                isLoading = false
                                onSaveSuccess()
                            },
                            onError = { errorMessage ->
                                android.util.Log.e("BiometricSavePrompt", "Save error: $errorMessage")
                                isLoading = false
                                onSaveError(errorMessage)
                            }
                        )
                    } else {
                        android.util.Log.e("BiometricSavePrompt", "BiometricHelper is null!")
                        onSaveError("Biometric authentication not available")
                    }
                },
                enabled = !isLoading,
                shape = RoundedCornerShape(12.dp)
            ) {
                if (isLoading) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            color = MaterialTheme.colorScheme.onPrimary,
                            strokeWidth = 2.dp
                        )
                        Text("Saving...")
                    }
                } else {
                    Text(
                        text = "Save",
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                enabled = !isLoading
            ) {
                Text(
                    text = "Skip",
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        containerColor = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(16.dp),
        modifier = modifier
    )
}
