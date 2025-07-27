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
) : ViewModel() {

    private val _registerState = MutableStateFlow(UIState())
    val registerState: StateFlow<UIState> = _registerState.asStateFlow()

    fun register(email: String, password: String, username: String, profilePictureUri: Uri?) {
        viewModelScope.launch {
            val validationError = validateRegisterInput(email, password, username)
            if (validationError != null) {
                _registerState.value = UIState(errorMessage = validationError)
                return@launch
            }

            val usernameError = checkUsernameUniqueness(username)
            if (usernameError != null) {
                _registerState.value = UIState(errorMessage = usernameError)
                return@launch
            }

            _registerState.value = UIState(isLoading = true)

            val finalProfilePictureUri = profilePictureUri ?: getDefaultAvatarUri()

            when (val authResult = userService.createUserWithEmailAndPassword(email, password, finalProfilePictureUri, username)) {
                is Resource.Success -> {
                    _registerState.value = UIState(isSuccess = true)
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

    fun registerWithGoogle(idToken: String) {
        viewModelScope.launch {
            _registerState.value = UIState(isLoading = true)

            when (val result = userService.registerWithGoogle(idToken)) {
                is Resource.Success -> {
                    _registerState.value = UIState(isSuccess = true)
                }
                is Resource.Error -> {
                    _registerState.value = UIState(errorMessage = result.message)
                }
                is Resource.Loading -> {
                    _registerState.value = UIState(isLoading = true)
                }
            }
        }
    }

    private fun validateRegisterInput(email: String, password: String, username: String): String? {
        if (username.isEmpty()) {
            return "Username cannot be empty"
        }
        
        if (username.length < 3) {
            return "Username must be at least 3 characters long"
        }
        
        if (email.isEmpty()) {
            return "Email cannot be empty"
        }
        
        if (!email.contains("@")) {
            return "Email must contain @ symbol"
        }
        
        if (!email.contains(".com")) {
            return "Email must contain .com domain"
        }
        
        if (password.isEmpty()) {
            return "Password cannot be empty"
        }
        
        if (password.length <= 8) {
            return "Password must be longer than 8 characters"
        }
        
        val hasLetter = password.any { it.isLetter() }
        val hasDigit = password.any { it.isDigit() }
        
        if (!hasLetter || !hasDigit) {
            return "Password must contain both letters and numbers"
        }
        
        return null
    }

    private suspend fun checkUsernameUniqueness(username: String): String? {
        return try {
            when (val result = userService.checkUsernameExists(username)) {
                is Resource.Success -> {
                    if (result.data == true) {
                        "Username '$username' is already taken. Please choose a different username."
                    } else {
                        null
                    }
                }
                is Resource.Error -> {
                    "Unable to verify username availability. Please try again."
                }
                else -> {
                    "Checking username availability..."
                }
            }
        } catch (e: Exception) {
            "Unable to verify username availability. Please try again."
        }
    }

    private fun getDefaultAvatarUri(): Uri? {
        return null
    }

    fun clearState() {
        _registerState.value = UIState()
    }

    fun showError(message: String) {
        _registerState.value = UIState(errorMessage = message)
    }

    fun isUserLoggedIn(): Boolean {
        return userService.getCurrentUser() != null
    }
}