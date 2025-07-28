package edu.bluejack24_2.actionknight.presentation.ui.profile

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import edu.bluejack24_2.actionknight.data.dto.UserDTO
import edu.bluejack24_2.actionknight.data.model.AvatarItem
import edu.bluejack24_2.actionknight.data.model.BannerItem
import edu.bluejack24_2.actionknight.data.model.Resource
import edu.bluejack24_2.actionknight.data.model.User
import edu.bluejack24_2.actionknight.domain.contract.CloudinaryService
import edu.bluejack24_2.actionknight.domain.contract.ShopService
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
    private val cloudinaryService: CloudinaryService,
    private val shopService: ShopService
) : ViewModel() {

    private val _user = MutableStateFlow<UserDTO?>(null)
    val user: StateFlow<UserDTO?> = _user.asStateFlow()

    private val _profileState = MutableStateFlow(UIState())
    val profileState: StateFlow<UIState> = _profileState.asStateFlow()

    private val _editProfileState = MutableStateFlow(UIState())
    val editProfileState: StateFlow<UIState> = _editProfileState.asStateFlow()

    private val _ownedAvatars = MutableStateFlow<List<AvatarItem>>(emptyList())
    val ownedAvatars: StateFlow<List<AvatarItem>> = _ownedAvatars.asStateFlow()

    private val _ownedBanners = MutableStateFlow<List<BannerItem>>(emptyList())
    val ownedBanners: StateFlow<List<BannerItem>> = _ownedBanners.asStateFlow()

    fun signOut() {
        userService.signOut()
    }

    fun getCurrentUserInfo() {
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

    fun saveProfileChanges(
        username: String,
        age: Int,
        profilePictureUri: Uri?,
        selectedBannerId: String,
        selectedAvatarId: String
    ) {
        viewModelScope.launch {
            _editProfileState.value = UIState(isLoading = true)

            try {
                val oldUser = user.value ?: return@launch

                val newProfilePictureUrl = profilePictureUri?.let {
                    cloudinaryService.uploadImageToCloudinary(it)
                } ?: oldUser.profilePicture

                val updatedUser = User(
                    userId = oldUser.userId,
                    username = username,
                    name = oldUser.name,
                    email = oldUser.email,
                    profilePicture = newProfilePictureUrl,
                    score = oldUser.score,
                    points = oldUser.points,
                    age = age,
                    role = oldUser.role,
                    activitiesCompleted = oldUser.activitiesCompleted,
                    activitiesCreated = oldUser.activitiesCreated,
                    bannerId = selectedBannerId,
                    avatarId = selectedAvatarId
                )


                when (val result = userService.updateUser(updatedUser)) {
                    is Resource.Success -> {
                        val avatarResult = shopService.getAvatar(selectedAvatarId)
                        val bannerResult = shopService.getBanner(selectedBannerId)

                        if (avatarResult is Resource.Success && bannerResult is Resource.Success) {
                            val userDTO = UserDTO(
                                userId = updatedUser.userId,
                                username = updatedUser.username,
                                name = updatedUser.name,
                                email = updatedUser.email,
                                profilePicture = updatedUser.profilePicture,
                                score = updatedUser.score,
                                points = updatedUser.points,
                                age = updatedUser.age,
                                role = updatedUser.role,
                                activitiesCompleted = updatedUser.activitiesCompleted,
                                activitiesCreated = updatedUser.activitiesCreated,
                                avatarUrl = avatarResult.data.toString(),
                                bannerUrl = bannerResult.data.toString()
                            )
                            _user.value = userDTO
                            _editProfileState.value = UIState(isSuccess = true)
                        } else {
                            _editProfileState.value = UIState(errorMessage = "Failed to load avatar or banner")
                        }
                    }

                    is Resource.Error -> {
                        _editProfileState.value = UIState(errorMessage = result.message)
                    }

                    is Resource.Loading -> {
                        _editProfileState.value = UIState(isLoading = true)
                    }
                }
            } catch (e: Exception) {
                _editProfileState.value = UIState(errorMessage = e.message ?: "Unknown error")
            }
        }
    }


    fun clearState() {
        _profileState.value = UIState()
    }

    fun loadOwnedItems() {
        // TODO: Replace with Firestore query logic
    }
}
