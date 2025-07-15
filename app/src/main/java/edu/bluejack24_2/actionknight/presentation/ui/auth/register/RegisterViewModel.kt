package edu.bluejack24_2.actionknight.presentation.ui.auth.register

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
import edu.bluejack24_2.actionknight.presentation.ui.auth.state.AuthState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class RegisterViewModel @Inject constructor(
    private val userRepository: UserRepository
) : ViewModel() {

    private val _registerState = MutableStateFlow(AuthState())
    val registerState: StateFlow<AuthState> = _registerState.asStateFlow()

    fun register(email: String, password: String, username: String, profilePictureUri: Uri?) {
        viewModelScope.launch {
            _registerState.value = AuthState(isLoading = true)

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
                    _registerState.value = AuthState(errorMessage = authResult.message)
                }
                is Resource.Loading -> {
                    _registerState.value = AuthState(isLoading = true)
                }
            }
        }
    }

    private suspend fun createUserInFirestore(user: User) {
        when (val firestoreResult = userRepository.createUserInFirestore(user)) {
            is Resource.Success -> {
                _registerState.value = AuthState(isSuccess = true)
            }
            is Resource.Error -> {
                _registerState.value = AuthState(errorMessage = firestoreResult.message)
            }
            is Resource.Loading -> {
                _registerState.value = AuthState(isLoading = true)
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
        _registerState.value = AuthState()
    }

    fun isUserLoggedIn(): Boolean {
        return userRepository.getCurrentUser() != null
    }
}