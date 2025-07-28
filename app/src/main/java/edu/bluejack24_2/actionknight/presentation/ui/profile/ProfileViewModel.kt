package edu.bluejack24_2.actionknight.presentation.ui.profile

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
class ProfileViewModel @Inject constructor(
    private val userService: UserService,
    private val cloudinaryService: CloudinaryService
) : ViewModel() {

    private val _user = MutableStateFlow<User?>(null)
    val user: StateFlow<User?> = _user.asStateFlow()

    private val _profileState = MutableStateFlow(UIState())
    val profileState: StateFlow<UIState> = _profileState.asStateFlow()

    private val _editProfileState = MutableStateFlow(UIState())
    val editProfileState: StateFlow<UIState> = _editProfileState.asStateFlow()

    fun signOut() {
        userService.signOut()
    }

    fun getCurrentUserInfo(){
        viewModelScope.launch {
            _profileState.value = UIState(isLoading = true)

            when (val userResult = userService.getCurrentUserInfo()) {
                is Resource.Success -> {
                    _user.value = userResult.data
                    _profileState.value = UIState(isSuccess = true)
                }
                is Resource.Error -> {
                    _profileState.value = UIState(errorMessage = userResult.message)
                }
                is Resource.Loading -> {
                    _profileState.value = UIState(isLoading = true)
                }
            }
        }
    }

    fun loadUserProfile(userId: String) {
        viewModelScope.launch {
            _profileState.value = UIState(isLoading = true)

            when (val userResult = userService.getUserById(userId)) {
                is Resource.Success -> {
                    _user.value = userResult.data
                    _profileState.value = UIState(isSuccess = true)
                }

                is Resource.Error -> {
                    _profileState.value = UIState(errorMessage = userResult.message)
                }

                is Resource.Loading -> {
                    _profileState.value = UIState(isLoading = true)
                }
            }
        }
    }

    fun editUserInfo(username : String, email : String, age : Int){
        viewModelScope.launch {
            val newUserInfo = User(
                username = username,
                email = email,
                age = age,
                userId = user.value?.userId ?: "",
                score = user.value?.score ?: 0,
                points = user.value?.points ?: 0,
                profilePicture = user.value?.profilePicture ?: "",
                )
            _editProfileState.value = UIState(isLoading = true)

            when (val editUserResult = userService.updateUser(newUserInfo)) {
                is Resource.Success -> {
                    _user.value = newUserInfo
                    _editProfileState.value = UIState(isSuccess = true)
                }
                is Resource.Error -> {
                    _editProfileState.value = UIState(errorMessage = editUserResult.message)
                }
                is Resource.Loading -> {
                    _editProfileState.value = UIState(isLoading = true)
                }
            }
        }
    }

    fun editUserInfoWithPicture(username: String, email: String, age: Int, profilePictureUri: Uri?) {
        viewModelScope.launch {
            _editProfileState.value = UIState(isLoading = true)
            
            try {
                // Upload new profile picture if provided
                val profilePictureUrl = if (profilePictureUri != null) {
                    cloudinaryService.uploadImageToCloudinary(profilePictureUri) ?: user.value?.profilePicture ?: ""
                } else {
                    user.value?.profilePicture ?: ""
                }
                
                val newUserInfo = User(
                    username = username,
                    email = email,
                    age = age,
                    userId = user.value?.userId ?: "",
                    score = user.value?.score ?: 0,
                    points = user.value?.points ?: 0,
                    profilePicture = profilePictureUrl,
                )
                
                when (val editUserResult = userService.updateUser(newUserInfo)) {
                    is Resource.Success -> {
                        _user.value = newUserInfo
                        _editProfileState.value = UIState(isSuccess = true)
                    }
                    is Resource.Error -> {
                        _editProfileState.value = UIState(errorMessage = editUserResult.message)
                    }
                    is Resource.Loading -> {
                        _editProfileState.value = UIState(isLoading = true)
                    }
                }
            } catch (e: Exception) {
                _editProfileState.value = UIState(errorMessage = e.message ?: "Error updating profile")
            }
        }
    }

    fun clearState() {
        _profileState.value = UIState()
    }
}