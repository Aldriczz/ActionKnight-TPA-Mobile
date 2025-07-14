package edu.bluejack24_2.actionknight.activities

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.google.firebase.auth.FirebaseAuth
import edu.bluejack24_2.actionknight.ui.theme.ActionKnightTheme
import edu.bluejack24_2.actionknight.utils.AppUtils
import edu.bluejack24_2.actionknight.utils.AuthUtils

class LoginActivity : ComponentActivity() {

    private lateinit var auth : FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        auth = FirebaseAuth.getInstance()

        setContent {
            ActionKnightTheme {
                val context = this
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    LoginScreen(
                        modifier = Modifier.padding(innerPadding),
                        onNavigateToRegister = {
                            val intent = Intent(this, RegisterActivity::class.java)
                            context.startActivity(intent)
                            finish()
                        },
                        login = { email, password ->
                            login(email, password)
                        }
                    )
                }
            }
        }
    }

    private fun login(email : String, password : String){
        auth.signInWithEmailAndPassword(email, password).addOnCompleteListener { task ->
            if (task.isSuccessful) {

                Toast.makeText(this, "Login success!", Toast.LENGTH_SHORT).show()

                AppUtils.navigateToMainActivity(this)

            } else {
                Toast.makeText(this, "Login failed: ${task.exception?.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }
}

@Composable
fun LoginScreen(
    onNavigateToRegister: () -> Unit,
    modifier: Modifier = Modifier,
    login : (String, String) -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFEFF6FF)),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .padding(24.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(Color.White)
                .padding(24.dp)
                .fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("Welcome Back", style = MaterialTheme.typography.headlineSmall)
            Spacer(Modifier.height(16.dp))

            var email by remember { mutableStateOf("") }
            var password by remember { mutableStateOf("") }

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

            TextField(
                value = password,
                onValueChange = { password = it },
                label = { Text("Password") },
                modifier = Modifier.fillMaxWidth().height(56.dp),
                singleLine = true,
                visualTransformation = PasswordVisualTransformation(),
                colors =  TextFieldDefaults.colors(
                    focusedIndicatorColor = Color(0xFF2196F3),
                    unfocusedIndicatorColor = Color(0xFFBDBDBD),
                    unfocusedContainerColor = Color(0xFFE0F6FF),
                    focusedContainerColor = Color(0xFFE0F6FF))
            )

            Spacer(Modifier.height(20.dp))

            Button(
                onClick = { login(email, password) },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF7DC7FF)
                ),
                shape = RoundedCornerShape(16.dp)
            ) {
                Text("Login")
            }

            Spacer(Modifier.height(12.dp))

            TextButton(onClick = onNavigateToRegister) {
                Text("Don't have an account? Register")
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun LoginPreview() {
    ActionKnightTheme {
        Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
            LoginScreen(
                onNavigateToRegister = {},
                modifier = Modifier.padding(innerPadding),
                login = {email, password -> {}}
            )
        }
    }
}