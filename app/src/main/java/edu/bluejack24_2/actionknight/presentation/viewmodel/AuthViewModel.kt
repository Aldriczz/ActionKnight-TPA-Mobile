package edu.bluejack24_2.actionknight.presentation.viewmodel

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
import edu.bluejack24_2.actionknight.presentation.ui.state.UIState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val userRepository: UserRepository
) : ViewModel() {

    private val _loginState = MutableStateFlow(UIState())
    val loginState: StateFlow<UIState> = _loginState.asStateFlow()

    private val _registerState = MutableStateFlow(UIState())
    val registerState: StateFlow<UIState> = _registerState.asStateFlow()

    fun login(email: String, password: String) {
        viewModelScope.launch {
            _loginState.value = UIState(isLoading = true)
            
            when (val result = userRepository.signInWithEmailAndPassword(email, password)) {
                is Resource.Success -> {
                    _loginState.value = UIState(isSuccess = true)
                }
                is Resource.Error -> {
                    _loginState.value = UIState(errorMessage = result.message)
                }
                is Resource.Loading -> {
                    _loginState.value = UIState(isLoading = true)
                }
            }
        }
    }

    fun register(email: String, password: String, username: String, profilePictureUri: Uri?) {
        viewModelScope.launch {
            _registerState.value = UIState(isLoading = true)
            
            when (val authResult = userRepository.createUserWithEmailAndPassword(email, password)) {
                is Resource.Success -> {
                    val userId = authResult.data!!.uid
                    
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
                    _registerState.value = UIState(errorMessage = authResult.message)
                }
                is Resource.Loading -> {
                    _registerState.value = UIState(isLoading = true)
                }
            }
        }
    }

    private suspend fun createUserInFirestore(user: User) {
        when (val firestoreResult = userRepository.createUserInFirestore(user)) {
            is Resource.Success -> {
                _registerState.value = UIState(isSuccess = true)
            }
            is Resource.Error -> {
                _registerState.value = UIState(errorMessage = firestoreResult.message)
            }
            is Resource.Loading -> {
                _registerState.value = UIState(isLoading = true)
            }
        }
    }

    private fun uploadImageToCloudinary(uri: Uri, onComplete: (String?) -> Unit) {
        MediaManager.get().upload(uri).callback(object : UploadCallback {
            override fun onStart(requestId: String?) {
                Log.d("CloudinaryUpload", "Upload started with requestId: $requestId")
            }

            override fun onProgress(requestId: String?, bytes: Long, totalBytes: Long) {
                val progress = (bytes * 100 / totalBytes)
                Log.d("CloudinaryUpload", "Upload progress: $progress%")
            }

            override fun onSuccess(requestId: String?, resultData: Map<*, *>?) {
                val url = resultData?.get("secure_url") as? String
                Log.d("CloudinaryUpload", "Upload successful! URL: $url")
                Log.d("CloudinaryUpload", "Full result data: $resultData")
                onComplete(url)
            }

            override fun onError(requestId: String?, error: ErrorInfo?) {
                Log.e("CloudinaryUpload", "Upload failed: ${error?.description}")
                onComplete(null)
            }

            override fun onReschedule(requestId: String?, error: ErrorInfo?) {
                Log.w("CloudinaryUpload", "Upload rescheduled: ${error?.description}")
                onComplete(null)
            }
        }).dispatch()
    }

    fun clearState() {
        _loginState.value = UIState()
        _registerState.value = UIState()
    }

    fun isUserLoggedIn(): Boolean {
        return userRepository.getCurrentUser() != null
    }

    fun signOut() {
        _loginState.value = UIState(isSuccess = false)
        userRepository.signOut()
    }
}