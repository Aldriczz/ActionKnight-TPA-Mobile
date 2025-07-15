package edu.bluejack24_2.actionknight.presentation.ui.auth.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import edu.bluejack24_2.actionknight.data.model.Resource
import edu.bluejack24_2.actionknight.domain.repository.UserRepository
import edu.bluejack24_2.actionknight.presentation.ui.auth.state.AuthState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class LoginViewModel @Inject constructor(
    private val userRepository: UserRepository
) : ViewModel() {

    private val _loginState = MutableStateFlow(AuthState())
    val loginState: StateFlow<AuthState> = _loginState.asStateFlow()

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

    fun clearState() {
        _loginState.value = AuthState()
    }

    fun isUserLoggedIn(): Boolean {
        return userRepository.getCurrentUser() != null
    }
}