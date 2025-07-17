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

            when (val authResult = userService.createUserWithEmailAndPassword(email, password, profilePictureUri, username)) {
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

    fun clearState() {
        _registerState.value = UIState()
    }

    fun isUserLoggedIn(): Boolean {
        return userService.getCurrentUser() != null
    }
}