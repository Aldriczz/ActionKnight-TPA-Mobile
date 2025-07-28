package edu.bluejack24_2.actionknight.presentation.ui.profile.admin_shop

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import edu.bluejack24_2.actionknight.data.model.Resource
import edu.bluejack24_2.actionknight.data.model.AvatarItem
import edu.bluejack24_2.actionknight.data.model.BannerItem
import edu.bluejack24_2.actionknight.domain.contract.ShopService
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class AdminShopUiState(
    val isLoading: Boolean = false,
    val isCreating: Boolean = false,
    val avatarBorders: List<AvatarItem> = emptyList(),
    val banners: List<BannerItem> = emptyList(),
    val error: String? = null,
    val createSuccess: Boolean = false
)

@HiltViewModel
class AdminShopViewModel @Inject constructor(
    private val shopService: ShopService
) : ViewModel() {

    private val _uiState = MutableStateFlow(AdminShopUiState())
    val uiState: StateFlow<AdminShopUiState> = _uiState.asStateFlow()

    fun loadAvatarBorders() {
//        viewModelScope.launch {
//            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
//
//            when (val result = shopService.getAvatarBorders()) {
//                is Resource.Success -> {
//                    _uiState.value = _uiState.value.copy(
//                        isLoading = false,
//                        avatarBorders = result.data ?: emptyList()
//                    )
//                }
//                is Resource.Error -> {
//                    _uiState.value = _uiState.value.copy(
//                        isLoading = false,
//                        error = result.message ?: "Failed to load avatar borders"
//                    )
//                }
//                is Resource.Loading -> {
//                    _uiState.value = _uiState.value.copy(isLoading = true)
//                }
//            }
//        }
    }

    fun loadBanners() {
//        viewModelScope.launch {
//            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
//
//            when (val result = shopService.getBanners()) {
//                is Resource.Success -> {
//                    _uiState.value = _uiState.value.copy(
//                        isLoading = false,
//                        banners = result.data ?: emptyList()
//                    )
//                }
//                is Resource.Error -> {
//                    _uiState.value = _uiState.value.copy(
//                        isLoading = false,
//                        error = result.message ?: "Failed to load banners"
//                    )
//                }
//                is Resource.Loading -> {
//                    _uiState.value = _uiState.value.copy(isLoading = true)
//                }
//            }
//        }
    }

    fun createAvatarBorder(pictureUri: Uri, price: Int, name: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isCreating = true, error = null)

            when (val result = shopService.createAvatarBorder(pictureUri, price, name)) {
                is Resource.Success -> {
                    _uiState.value = _uiState.value.copy(
                        isCreating = false,
                        createSuccess = true
                    )
                    loadAvatarBorders()
                }
                is Resource.Error -> {
                    _uiState.value = _uiState.value.copy(
                        isCreating = false,
                        error = result.message ?: "Failed to create avatar border"
                    )
                }
                is Resource.Loading -> {
                    _uiState.value = _uiState.value.copy(isCreating = true)
                }
            }
        }
    }

    fun createBanner(pictureUri: Uri, price: Int, name: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isCreating = true, error = null)

            when (val result = shopService.createBanner(pictureUri, price, name)) {
                is Resource.Success -> {
                    _uiState.value = _uiState.value.copy(
                        isCreating = false,
                        createSuccess = true
                    )
                    loadBanners()
                }
                is Resource.Error -> {
                    _uiState.value = _uiState.value.copy(
                        isCreating = false,
                        error = result.message ?: "Failed to create banner"
                    )
                }
                is Resource.Loading -> {
                    _uiState.value = _uiState.value.copy(isCreating = true)
                }
            }
        }
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(error = null)
    }

    fun clearCreateSuccess() {
        _uiState.value = _uiState.value.copy(createSuccess = false)
    }
}