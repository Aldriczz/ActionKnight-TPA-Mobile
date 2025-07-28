package edu.bluejack24_2.actionknight.presentation.ui.auth.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import edu.bluejack24_2.actionknight.data.model.Resource
import edu.bluejack24_2.actionknight.domain.contract.UserService
import edu.bluejack24_2.actionknight.presentation.ui.state.UIState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class LoginViewModel @Inject constructor(
    private val userService: UserService
) : ViewModel() {

    private val _loginState = MutableStateFlow(UIState())
    val loginState: StateFlow<UIState> = _loginState.asStateFlow()

    fun login(email: String, password: String) {
        val validationError = validateLoginInput(email, password)
        if (validationError != null) {
            _loginState.value = UIState(errorMessage = validationError)
            return
        }

        viewModelScope.launch {
            _loginState.value = UIState(isLoading = true)

            when (val result = userService.signInWithEmailAndPassword(email, password)) {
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

    fun loginWithGoogle(idToken: String) {
        viewModelScope.launch {
            _loginState.value = UIState(isLoading = true)

            when (val result = userService.signInWithGoogle(idToken)) {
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

    fun loginWithBiometric(email: String, password: String) {
        android.util.Log.d("LoginViewModel", "loginWithBiometric called with email=$email")
        viewModelScope.launch {
            _loginState.value = UIState(isLoading = true)

            when (val result = userService.signInWithEmailAndPassword(email, password)) {
                is Resource.Success -> {
                    android.util.Log.d("LoginViewModel", "Biometric login successful")
                    _loginState.value = UIState(isSuccess = true)
                }
                is Resource.Error -> {
                    android.util.Log.e("LoginViewModel", "Biometric login failed: ${result.message}")
                    _loginState.value = UIState(errorMessage = result.message)
                }
                is Resource.Loading -> {
                    _loginState.value = UIState(isLoading = true)
                }
            }
        }
    }

    private fun validateLoginInput(email: String, password: String): String? {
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

    fun clearState() {
        _loginState.value = UIState()
    }

    fun showError(message: String) {
        _loginState.value = UIState(errorMessage = message)
    }

    fun isUserLoggedIn(): Boolean {
        return userService.getCurrentUser() != null
    }
}