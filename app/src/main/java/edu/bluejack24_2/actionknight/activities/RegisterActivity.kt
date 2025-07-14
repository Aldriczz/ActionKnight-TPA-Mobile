package edu.bluejack24_2.actionknight.activities

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.google.firebase.auth.FirebaseAuth
import edu.bluejack24_2.actionknight.ui.theme.ActionKnightTheme
import edu.bluejack24_2.actionknight.utils.AppUtils
import edu.bluejack24_2.actionknight.utils.AuthUtils
import edu.bluejack24_2.actionknight.utils.UserRepository

class RegisterActivity : ComponentActivity() {

    private lateinit var auth: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        auth = FirebaseAuth.getInstance()

        enableEdgeToEdge()
        setContent {
            ActionKnightTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    RegisterScreen(
                        modifier = Modifier.padding(innerPadding),
                        onNavigateToLogin = {
                            val intent = Intent(this, LoginActivity::class.java)
                            this.startActivity(intent)
                        },
                        register = {username, email, password, photo_picture ->
                            register(username, email, password, photo_picture)
                        }
                    )
                }
            }
        }
    }

    private fun register(username: String, email: String, password: String, photo_picture: Uri?) {
        // 1. Start Firebase Auth
        auth.createUserWithEmailAndPassword(email, password)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    val user = AuthUtils.getCurrentUser()
                    val uid = user?.uid ?: ""

                    if (photo_picture != null) {
                        // 2. Upload to Cloudinary first
                        CloudinaryService.uploadToCloudinary(this, photo_picture) { imageUrl ->
                            if (imageUrl != null) {
                                // 3. Continue to save user with image URL
                                runOnUiThread {
                                    UserRepository.createUserToFirestore(uid, username, email, imageUrl)
                                    AppUtils.navigateToLoginActivity(this)
                                }
                            } else {
                                runOnUiThread {
                                    Toast.makeText(this, "Image upload failed!", Toast.LENGTH_SHORT).show()
                                }
                            }
                        }
                    } else {
                        // 4. If no image picked, save without photo
                        UserRepository.createUserToFirestore(uid, username, email, "")
                        AppUtils.navigateToLoginActivity(this)
                    }
                } else {
                    Toast.makeText(this, "Register failed: ${task.exception?.message}", Toast.LENGTH_SHORT).show()
                }
            }
    }

}

@Composable
fun RegisterScreen(modifier: Modifier = Modifier, onNavigateToLogin : () -> Unit, register : (String, String, String, Uri?) -> Unit) {

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFEFF6FF)),
        contentAlignment = Alignment.Center
    )
    {
        var photo_picture_uri by remember { mutableStateOf<Uri?>(null) }
        var username by remember{ mutableStateOf("") }
        var email by remember { mutableStateOf("") }
        var password by remember { mutableStateOf("") }
        var age by remember { mutableStateOf(0) }

        val genderOptions = listOf("Male", "Female")
        var selectedGender by remember { mutableStateOf("") }

        val singlePhotoPicker = rememberLauncherForActivityResult(
            contract = ActivityResultContracts.PickVisualMedia(),
            onResult = { it
                photo_picture_uri = it
            }
        )

        Column(
            modifier = Modifier
                .padding(24.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(Color.White)
                .padding(24.dp)
                .fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = "Register", style = MaterialTheme.typography.headlineSmall)
            Spacer(Modifier.height(16.dp))

            //Username
            TextField(
                value = username,
                onValueChange = { username = it },
                label = { Text("Username") },
                modifier = Modifier.fillMaxWidth().height(56.dp),
                singleLine = true,
                colors =  TextFieldDefaults.colors(
                    focusedIndicatorColor = Color(0xFF2196F3),
                    unfocusedIndicatorColor = Color(0xFFBDBDBD),
                    unfocusedContainerColor = Color(0xFFE0F6FF),
                    focusedContainerColor = Color(0xFFE0F6FF))
            )
            Spacer(Modifier.height(12.dp))

            //Email
            TextField(
                value = email,
                onValueChange = { email = it },
                label = { Text("Email") },
                modifier = Modifier.fillMaxWidth().height(56.dp),
                singleLine = true,
                colors =  TextFieldDefaults.colors(
                    focusedIndicatorColor = Color(0xFF2196F3),
                    unfocusedIndicatorColor = Color(0xFFBDBDBD),
                    unfocusedContainerColor = Color(0xFFE0F6FF),
                    focusedContainerColor = Color(0xFFE0F6FF))
            )
            Spacer(Modifier.height(12.dp))

            //Password
            TextField(
                value = password,
                onValueChange = { password = it },
                label = { Text("Password") },
                modifier = Modifier.fillMaxWidth().height(56.dp),
                visualTransformation = PasswordVisualTransformation(),
                singleLine = true,
                colors =  TextFieldDefaults.colors(
                    focusedIndicatorColor = Color(0xFF2196F3),
                    unfocusedIndicatorColor = Color(0xFFBDBDBD),
                    unfocusedContainerColor = Color(0xFFE0F6FF),
                    focusedContainerColor = Color(0xFFE0F6FF))
            )
            Spacer(Modifier.height(12.dp))

            //Photo Profile
            Button(onClick = {
                singlePhotoPicker.launch(
                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                )
            }){
                Text("Pick single image")
            }

            Spacer(Modifier.height(20.dp))

            AsyncImage(model= photo_picture_uri, contentDescription = null, modifier = Modifier.size(128.dp
            ))

            Spacer(Modifier.height(20.dp))

            Button(
                onClick = { register(username, email, password, photo_picture_uri) },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF7DC7FF)
                ),
                shape = RoundedCornerShape(16.dp)
            ) {
                Text("Register")
            }
            Spacer(Modifier.height(12.dp))

            TextButton(onClick = onNavigateToLogin) {
                Text("Already have an account? Login")
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun RegisterPreview() {
    ActionKnightTheme  {
        RegisterScreen(onNavigateToLogin = {},
            register = {username, email, password, photo_picture -> {}})
    }
}