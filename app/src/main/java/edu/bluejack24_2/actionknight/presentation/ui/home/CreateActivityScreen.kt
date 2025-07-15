package edu.bluejack24_2.actionknight.presentation.ui.home

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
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
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import com.google.firebase.auth.FirebaseAuth
import edu.bluejack24_2.actionknight.data.model.Activity
import edu.bluejack24_2.actionknight.presentation.component.ActivityListCard
import edu.bluejack24_2.actionknight.presentation.component.BottomNavigationBar
import edu.bluejack24_2.actionknight.presentation.component.HomeHeaderSection
import edu.bluejack24_2.actionknight.presentation.ui.state.UIState
import edu.bluejack24_2.actionknight.presentation.viewmodel.CreateActivityViewModel
import edu.bluejack24_2.actionknight.ui.theme.ActionKnightTheme

@Composable
fun CreateActivityScreen(
    onNavigateToHome : () -> Unit,
    modifier: Modifier = Modifier
) {
    val createActivityViewModel : CreateActivityViewModel = hiltViewModel()
    val state = createActivityViewModel.createActivityState.collectAsState().value
    var name by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var activityPictureUri by remember { mutableStateOf<Uri?>(null) }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        activityPictureUri = uri
    }

    LaunchedEffect(state) {
        if (state.isSuccess) {
            createActivityViewModel.clearState()
            onNavigateToHome()
        }
    }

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
            Text("Create Account", style = MaterialTheme.typography.headlineSmall)
            Spacer(Modifier.height(16.dp))

            // Profile Picture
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

            activityPictureUri?.let { uri ->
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

            TextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Activity Name") },
                modifier = Modifier.fillMaxWidth().height(56.dp),
                singleLine = true,
                enabled = !state.isLoading,
                colors = TextFieldDefaults.colors(
                    focusedIndicatorColor = Color(0xFF2196F3),
                    unfocusedIndicatorColor = Color(0xFFBDBDBD),
                    unfocusedContainerColor = Color(0xFFE0F6FF),
                    focusedContainerColor = Color(0xFFE0F6FF)
                )
            )
            Spacer(Modifier.height(12.dp))

            TextField(
                value = description,
                onValueChange = { description = it },
                label = { Text("Activity Description") },
                modifier = Modifier.fillMaxWidth().height(56.dp),
                singleLine = true,
                enabled = !state.isLoading,
                visualTransformation = PasswordVisualTransformation(),
                colors = TextFieldDefaults.colors(
                    focusedIndicatorColor = Color(0xFF2196F3),
                    unfocusedIndicatorColor = Color(0xFFBDBDBD),
                    unfocusedContainerColor = Color(0xFFE0F6FF),
                    focusedContainerColor = Color(0xFFE0F6FF)
                )
            )
            Spacer(Modifier.height(20.dp))

            val isFormValid = name.isNotBlank() &&
                    description.isNotBlank() && activityPictureUri.toString().isNotBlank()

            Button(
                onClick = {
                    createActivityViewModel.createActivity(
                        name = name,
                        description = description,
                        pictureUri = activityPictureUri!!
                    )
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = !state.isLoading && isFormValid,
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF7DC7FF)
                ),
                shape = RoundedCornerShape(16.dp)
            ) {
                if (state.isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        color = Color.White
                    )
                } else {
                    Text("Register")
                }
            }
        }
    }


}


@Preview(showBackground = true)
@Composable
fun CreateActivityScreenPreview() {
    ActionKnightTheme {
        HomeScreen(
            activityList = emptyList(),
            activityState = UIState(),
            onLogout = { },
        )
    }
}