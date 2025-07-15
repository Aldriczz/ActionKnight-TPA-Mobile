package edu.bluejack24_2.actionknight.presentation.auth

import android.net.Uri
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cloudinary.android.MediaManager
import com.cloudinary.android.callback.ErrorInfo
import com.cloudinary.android.callback.UploadCallback
import dagger.hilt.android.lifecycle.HiltViewModel
import edu.bluejack24_2.actionknight.data.model.Resource
import edu.bluejack24_2.actionknight.data.model.User
import edu.bluejack24_2.actionknight.domain.repository.UserRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.math.log

data class AuthState(
    val isLoading: Boolean = false,
    val isSuccess: Boolean = false,
    val errorMessage: String? = null
)

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val userRepository: UserRepository
) : ViewModel() {

    private val _authState = MutableStateFlow(AuthState())
    val authState: StateFlow<AuthState> = _authState.asStateFlow()

    private val _loginState = MutableStateFlow(AuthState())
    val loginState: StateFlow<AuthState> = _loginState.asStateFlow()

    private val _registerState = MutableStateFlow(AuthState())
    val registerState: StateFlow<AuthState> = _registerState.asStateFlow()

    fun login(email: String, password: String) {
        viewModelScope.launch {
            _loginState.value = AuthState(isLoading = true)
            
            when (val result = userRepository.signInWithEmailAndPassword(email, password)) {
                is Resource.Success -> {
                    _loginState.value = AuthState(isSuccess = true)
                }
                is Resource.Error -> {
                    _loginState.value = AuthState(errorMessage = result.message)
                }
                is Resource.Loading -> {
                    _loginState.value = AuthState(isLoading = true)
                }
            }
        }
    }

    fun register(email: String, password: String, username: String, profilePictureUri: Uri?) {
        viewModelScope.launch {
            _registerState.value = AuthState(isLoading = true)
            
            when (val authResult = userRepository.createUserWithEmailAndPassword(email, password)) {
                is Resource.Success -> {
                    val userId = authResult.data!!.uid
                    
                    // If profile picture is provided, upload it first, then create user
                    if (profilePictureUri != null) {
                        uploadImageToCloudinary(profilePictureUri) { profilePictureUrl ->
                            viewModelScope.launch {
                                val user = User(
                                    userId = userId,
                                    username = username,
                                    email = email,
                                    profilePicture = profilePictureUrl ?: ""
                                )
                                createUserInFirestore(user)
                            }
                        }
                    } else {
                        // No profile picture, create user directly
                        val user = User(
                            userId = userId,
                            username = username,
                            email = email,
                            profilePicture = ""
                        )
                        createUserInFirestore(user)
                    }
                }
                is Resource.Error -> {
                    _registerState.value = AuthState(errorMessage = authResult.message)
                }
                is Resource.Loading -> {
                    _registerState.value = AuthState(isLoading = true)
                }
            }
        }
    }

    private suspend fun createUserInFirestore(user: User) {
        android.util.Log.d("UserCreation", "Creating user in Firestore: $user")
        
        when (val firestoreResult = userRepository.createUserInFirestore(user)) {
            is Resource.Success -> {
                android.util.Log.d("UserCreation", "User created successfully in Firestore")
                _registerState.value = AuthState(isSuccess = true)
            }
            is Resource.Error -> {
                android.util.Log.e("UserCreation", "Failed to create user in Firestore: ${firestoreResult.message}")
                _registerState.value = AuthState(errorMessage = firestoreResult.message)
            }
            is Resource.Loading -> {
                android.util.Log.d("UserCreation", "Creating user in Firestore...")
                _registerState.value = AuthState(isLoading = true)
            }
        }
    }

    private fun uploadImageToCloudinary(uri: Uri, onComplete: (String?) -> Unit) {
        android.util.Log.d("CloudinaryUpload", "Starting upload for URI: $uri")
        
        MediaManager.get().upload(uri).callback(object : UploadCallback {
            override fun onStart(requestId: String?) {
                android.util.Log.d("CloudinaryUpload", "Upload started with requestId: $requestId")
            }

            override fun onProgress(requestId: String?, bytes: Long, totalBytes: Long) {
                val progress = (bytes * 100 / totalBytes)
                android.util.Log.d("CloudinaryUpload", "Upload progress: $progress%")
            }

            override fun onSuccess(requestId: String?, resultData: Map<*, *>?) {
                val url = resultData?.get("secure_url") as? String
                android.util.Log.d("CloudinaryUpload", "Upload successful! URL: $url")
                android.util.Log.d("CloudinaryUpload", "Full result data: $resultData")
                onComplete(url)
            }

            override fun onError(requestId: String?, error: ErrorInfo?) {
                android.util.Log.e("CloudinaryUpload", "Upload failed: ${error?.description}")
                onComplete(null)
            }

            override fun onReschedule(requestId: String?, error: ErrorInfo?) {
                android.util.Log.w("CloudinaryUpload", "Upload rescheduled: ${error?.description}")
                onComplete(null)
            }
        }).dispatch()
    }

    fun clearState() {
        _loginState.value = AuthState()
        _registerState.value = AuthState()
        _authState.value = AuthState()
    }

    fun isUserLoggedIn(): Boolean {
        println(userRepository.getCurrentUser())
        return userRepository.getCurrentUser() != null
    }

    fun signOut() {
        _loginState.value = AuthState(isSuccess = false)
        userRepository.signOut()
    }
}