package edu.bluejack24_2.actionknight.presentation.ui.components

import android.app.Activity
import android.content.Context
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.ApiException
import edu.bluejack24_2.actionknight.R

@Composable
fun GoogleSignInLauncher(
    buttonText: String,
    isLoading: Boolean = false,
    onSuccess: (String) -> Unit,
    onError: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    val googleSignInLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        handleGoogleSignInResult(
            result = result,
            context = context,
            onSuccess = onSuccess,
            onError = onError
        )
    }

    val googleSignInOptions = remember {
        GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            .requestIdToken("465134901327-ntnqrqb1o5lk3tmo90k3htpaigeasgk1.apps.googleusercontent.com")
            .requestEmail()
            .build()
    }

    val googleSignInClient = remember {
        GoogleSignIn.getClient(context, googleSignInOptions)
    }

    OutlinedButton(
        onClick = {
            googleSignInClient.signOut().addOnCompleteListener {
                val signInIntent = googleSignInClient.signInIntent
                googleSignInLauncher.launch(signInIntent)
            }
        },
        modifier = modifier
            .fillMaxWidth()
            .height(56.dp),
        enabled = !isLoading,
        shape = RoundedCornerShape(16.dp),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = Color.White,
            contentColor = Color.Black
        ),
        border = ButtonDefaults.outlinedButtonBorder.copy(
            width = 1.dp,
        )
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                painter = painterResource(id = R.drawable.google_icon),
                contentDescription = "Google",
                modifier = Modifier.size(24.dp),
                tint = Color.Unspecified
            )
            Text(
                text = buttonText,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Medium,
                color = Color.Black
            )
        }
    }
}

private fun handleGoogleSignInResult(
    result: androidx.activity.result.ActivityResult,
    context: Context,
    onSuccess: (String) -> Unit,
    onError: (String) -> Unit
) {
    val screenName = context.javaClass.simpleName.substringBefore("Activity")

    if (result.resultCode == Activity.RESULT_OK) {
        val task = GoogleSignIn.getSignedInAccountFromIntent(result.data)
        try {
            val account = task.getResult(ApiException::class.java)
            account.idToken?.let { idToken ->
                android.util.Log.d(screenName, "Google Sign-In successful, ID token received")
                onSuccess(idToken)
            } ?: run {
                android.util.Log.e(screenName, "Google Sign-In failed: No ID token received")
                onError("Failed to get Google ID token. Please try again.")
            }
        } catch (e: ApiException) {
            android.util.Log.e(screenName, "Google Sign-In ApiException: ${e.statusCode} - ${e.message}")
            val errorMessage = when (e.statusCode) {
                12500 -> "Google Sign-In configuration error. Please contact support."
                12501 -> {
                    android.util.Log.d(screenName, "User cancelled Google Sign-In")
                    return
                }
                12502 -> "Network error occurred. Please check your internet connection."
                10 -> "Developer error: Check your SHA-1 fingerprint configuration in Firebase Console."
                else -> "Google Sign-In failed: ${e.message}"
            }
            onError(errorMessage)
        }
    } else {
        android.util.Log.d(screenName, "Google Sign-In result code: ${result.resultCode}")
    }
}
