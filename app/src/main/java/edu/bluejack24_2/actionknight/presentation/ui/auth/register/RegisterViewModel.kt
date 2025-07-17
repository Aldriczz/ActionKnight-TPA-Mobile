package edu.bluejack24_2.actionknight.presentation.ui.auth.register

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import edu.bluejack24_2.actionknight.data.model.Resource
import edu.bluejack24_2.actionknight.data.model.User
import edu.bluejack24_2.actionknight.domain.contract.CloudinaryService
import edu.bluejack24_2.actionknight.domain.contract.UserService
import edu.bluejack24_2.actionknight.presentation.ui.state.UIState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class RegisterViewModel @Inject constructor(
    private val userService: UserService,
    private val cloudinaryService: CloudinaryService
) : ViewModel() {

    private val _registerState = MutableStateFlow(UIState())
    val registerState: StateFlow<UIState> = _registerState.asStateFlow()

    fun register(email: String, password: String, username: String, profilePictureUri: Uri?) {
        viewModelScope.launch {
            _registerState.value = UIState(isLoading = true)

            when (val authResult = userService.createUserWithEmailAndPassword(email, password)) {
                is Resource.Success -> {
                    val userId = authResult.data!!.uid

                    if (profilePictureUri != null) {
                        cloudinaryService.uploadImageToCloudinary(profilePictureUri) { profilePictureUrl ->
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
        when (val firestoreResult = userService.createUser(user)) {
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

    fun clearState() {
        _registerState.value = UIState()
    }

    fun isUserLoggedIn(): Boolean {
        return userService.getCurrentUser() != null
    }
}