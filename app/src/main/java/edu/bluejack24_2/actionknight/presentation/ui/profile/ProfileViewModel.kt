package edu.bluejack24_2.actionknight.presentation.ui.profile

import android.net.Uri
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import edu.bluejack24_2.actionknight.data.dto.ShopAvatarItem
import edu.bluejack24_2.actionknight.data.dto.ShopBannerItem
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
import kotlin.math.log

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val userService: UserService,
    private val cloudinaryService: CloudinaryService,
    private val shopService: ShopService
) : ViewModel() {

    private val _user = MutableStateFlow<User?>(null)
    val user: StateFlow<User?> = _user.asStateFlow()

    private val _profileState = MutableStateFlow(UIState())
    val profileState: StateFlow<UIState> = _profileState.asStateFlow()

    private val _editProfileState = MutableStateFlow(UIState())
    val editProfileState: StateFlow<UIState> = _editProfileState.asStateFlow()

    private val _ownedAvatars = MutableStateFlow<List<AvatarItem>>(emptyList())
    val ownedAvatars: StateFlow<List<AvatarItem>> = _ownedAvatars.asStateFlow()

    private val _ownedBanners = MutableStateFlow<List<BannerItem>>(emptyList())
    val ownedBanners: StateFlow<List<BannerItem>> = _ownedBanners.asStateFlow()

    private val _selectedAvatarUrl = MutableStateFlow<String?>(null)
    val selectedAvatarUrl: StateFlow<String?> = _selectedAvatarUrl.asStateFlow()

    private val _selectedBannerUrl = MutableStateFlow<String?>(null)
    val selectedBannerUrl: StateFlow<String?> = _selectedBannerUrl.asStateFlow()

    private val _avatarBannerState = MutableStateFlow(UIState())
    val avatarBannerState: StateFlow<UIState> = _avatarBannerState.asStateFlow()

    fun signOut() {
        userService.signOut()
    }

    fun getCurrentUserInfo() {
        viewModelScope.launch {
            _profileState.value = UIState(isLoading = true)

            when (val userResult = userService.getCurrentUserInfo()) {
                is Resource.Success -> {
                    _user.value = userResult.data
                    loadUserAvatarAndBanner(userResult.data)
                    loadOwnedItems(userResult.data?.userId.toString())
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
                    loadUserAvatarAndBanner(userResult.data)
                    loadOwnedItems(userResult.data?.userId.toString())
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

    private fun loadUserAvatarAndBanner(user: User?) {
        user?.let {
            viewModelScope.launch {
                _avatarBannerState.value = UIState(isLoading = true)

                try {
                    if (it.avatarId != "") {
                        when (val avatarResult = shopService.getAvatar(it.avatarId)) {
                            is Resource.Success -> {
                                _selectedAvatarUrl.value = avatarResult.data
                                Log.d("result", avatarResult.data.toString())
                            }
                            is Resource.Error -> {
                                _selectedAvatarUrl.value = "https://res.cloudinary.com/dq1eyseqs/image/upload/v1753695886/vgjnme28swzzzjtlprww.png"
                                Log.d("result", avatarResult.data.toString())
                            }
                            is Resource.Loading -> {
                                Log.d("result", avatarResult.data.toString())
                            }
                        }
                    } else {
                        _selectedAvatarUrl.value = "https://res.cloudinary.com/dq1eyseqs/image/upload/v1753695886/vgjnme28swzzzjtlprww.png"
                    }

                    if (it.bannerId != "") {
                        when (val bannerResult = shopService.getBanner(it.bannerId)) {
                            is Resource.Success -> {
                                _selectedBannerUrl.value = bannerResult.data
                            }
                            is Resource.Error -> {
                                _selectedBannerUrl.value = "https://res.cloudinary.com/dq1eyseqs/image/upload/v1753696047/wxtvyss2inldu5ndhqiw.png"
                            }
                            is Resource.Loading -> {
                            }
                        }
                    } else {
                        _selectedBannerUrl.value = "https://res.cloudinary.com/dq1eyseqs/image/upload/v1753696047/wxtvyss2inldu5ndhqiw.png"
                    }

                    _avatarBannerState.value = UIState(isSuccess = true)

                } catch (e: Exception) {
                    _selectedAvatarUrl.value = "https://res.cloudinary.com/dq1eyseqs/image/upload/v1753695886/vgjnme28swzzzjtlprww.png"
                    _selectedBannerUrl.value = "https://res.cloudinary.com/dq1eyseqs/image/upload/v1753696047/wxtvyss2inldu5ndhqiw.png"
                    _avatarBannerState.value = UIState(isSuccess = true)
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

                // Check if username has changed and validate uniqueness
                if (username != oldUser.username) {
                    when (val usernameCheckResult = userService.checkUsernameExists(username)) {
                        is Resource.Success -> {
                            if (usernameCheckResult.data == true) {
                                _editProfileState.value = UIState(errorMessage = "Username '$username' is already taken. Please choose a different username.")
                                return@launch
                            }
                        }
                        is Resource.Error -> {
                            _editProfileState.value = UIState(errorMessage = "Unable to verify username availability. Please try again.")
                            return@launch
                        }
                        is Resource.Loading -> {
                            // Continue with the process
                        }
                    }
                }

                val newProfilePictureUrl = profilePictureUri?.let {
                    cloudinaryService.uploadImageToCloudinary(it)
                } ?: oldUser.profilePicture

                // Handle avatar removal - set to default if empty
                val finalSelectedAvatarId = if (selectedAvatarId.isEmpty()) {
                    "be422815-80ae-47a3-b421-7a401d24455a" // Default avatar ID
                } else {
                    selectedAvatarId
                }

                // Handle banner removal - set to default if empty
                val finalSelectedBannerId = if (selectedBannerId.isEmpty()) {
                    "14aba60e-373b-4c0a-bc2b-6bd43eaf4f21" // Default banner ID
                } else {
                    selectedBannerId
                }

                val updatedUser = oldUser.copy(
                    username = username,
                    age = age,
                    profilePicture = newProfilePictureUrl,
                    bannerId = finalSelectedBannerId,
                    avatarId = finalSelectedAvatarId
                )

                when (val result = userService.updateUser(updatedUser)) {
                    is Resource.Success -> {
                        _user.value = updatedUser
                        loadUserAvatarAndBanner(updatedUser)
                        _editProfileState.value = UIState(isSuccess = true)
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
        _selectedAvatarUrl.value = null
        _selectedBannerUrl.value = null
        _avatarBannerState.value = UIState()
    }

    fun checkUsernameAvailability(username: String, currentUsername: String, onResult: (String?) -> Unit) {
        // Don't check if username hasn't changed
        if (username == currentUsername) {
            onResult(null)
            return
        }
        
        viewModelScope.launch {
            try {
                when (val result = userService.checkUsernameExists(username)) {
                    is Resource.Success -> {
                        if (result.data == true) {
                            onResult("Username '$username' is already taken")
                        } else {
                            onResult(null)
                        }
                    }
                    is Resource.Error -> {
                        onResult("Unable to verify username availability")
                    }
                    is Resource.Loading -> {
                        // Don't show error during loading
                    }
                }
            } catch (e: Exception) {
                onResult("Unable to verify username availability")
            }
        }
    }

    fun loadOwnedItems(uid: String) {
        viewModelScope.launch {

            _avatarBannerState.value = UIState(isLoading = true)

            when (val result = shopService.getAllShopItems(uid)) {
                is Resource.Success -> {
                    val ownedAvatarItems = result.data?.avatarItems
                        ?.filter { it.owned }
                        ?.map { it.avatarItem }

                    val ownedBannerItems = result.data?.bannerItems
                        ?.filter { it.owned }
                        ?.map { it.bannerItem }

                    if (ownedAvatarItems != null) {
                        _ownedAvatars.value = ownedAvatarItems
                    }
                    if (ownedBannerItems != null) {
                        _ownedBanners.value = ownedBannerItems
                    }
                    _avatarBannerState.value = UIState(isSuccess = true)
                }
                is Resource.Error -> {
                    _ownedAvatars.value = emptyList()
                    _ownedBanners.value = emptyList()
                    _avatarBannerState.value = UIState(errorMessage = result.message)
                }
                is Resource.Loading -> {
                    _avatarBannerState.value = UIState(isLoading = true)
                }
            }
        }
    }
}