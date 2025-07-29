package edu.bluejack24_2.actionknight.presentation.ui.profile.shop

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import edu.bluejack24_2.actionknight.data.dto.ShopAvatarItem
import edu.bluejack24_2.actionknight.data.dto.ShopBannerItem
import edu.bluejack24_2.actionknight.data.model.Resource
import edu.bluejack24_2.actionknight.data.model.User
import edu.bluejack24_2.actionknight.domain.contract.ShopService
import edu.bluejack24_2.actionknight.domain.contract.UserService
import edu.bluejack24_2.actionknight.presentation.ui.state.UIState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ShopViewModel @Inject constructor(
    private val shopService: ShopService,
    private val userService: UserService
) : ViewModel() {

    private val _user = MutableStateFlow<User?>(null)
    val user: StateFlow<User?> = _user.asStateFlow()

    private val _shopAvatarItems = MutableStateFlow<List<ShopAvatarItem>>(emptyList())
    val shopAvatarItems: StateFlow<List<ShopAvatarItem>> = _shopAvatarItems.asStateFlow()

    private val _shopBannerItems = MutableStateFlow<List<ShopBannerItem>>(emptyList())
    val shopBannerItems: StateFlow<List<ShopBannerItem>> = _shopBannerItems.asStateFlow()

    private val _shopState = MutableStateFlow(UIState())
    val shopState: StateFlow<UIState> = _shopState.asStateFlow()

    private val _purchaseState = MutableStateFlow(UIState())
    val purchaseState: StateFlow<UIState> = _purchaseState.asStateFlow()

    private val _selectedAvatarItem = MutableStateFlow<ShopAvatarItem?>(null)
    val selectedAvatarItem: StateFlow<ShopAvatarItem?> = _selectedAvatarItem.asStateFlow()

    private val _selectedBannerItem = MutableStateFlow<ShopBannerItem?>(null)
    val selectedBannerItem: StateFlow<ShopBannerItem?> = _selectedBannerItem.asStateFlow()

    private val _showPurchaseModal = MutableStateFlow(false)
    val showPurchaseModal: StateFlow<Boolean> = _showPurchaseModal.asStateFlow()

    fun loadShopItems() {
        viewModelScope.launch {
            _shopState.value = UIState(isLoading = true)

            when (val userResult = userService.getCurrentUserInfo()) {
                is Resource.Success -> {
                    _user.value = userResult.data
                    val userId = userResult.data?.userId.toString()

                    when (val shopResult = shopService.getAllShopItems(userId)) {
                        is Resource.Success -> {
                            val avatarItems = shopResult.data?.avatarItems ?: emptyList()
                            val bannerItems = shopResult.data?.bannerItems ?: emptyList()

                            _shopAvatarItems.value = avatarItems
                            _shopBannerItems.value = bannerItems
                            _shopState.value = UIState(isSuccess = true)
                        }
                        is Resource.Error -> {
                            _shopAvatarItems.value = emptyList()
                            _shopBannerItems.value = emptyList()
                            _shopState.value = UIState(errorMessage = shopResult.message)
                        }
                        is Resource.Loading -> {
                            _shopState.value = UIState(isLoading = true)
                        }
                    }
                }
                is Resource.Error -> {
                    _shopState.value = UIState(errorMessage = userResult.message)
                }
                is Resource.Loading -> {
                    _shopState.value = UIState(isLoading = true)
                }
            }
        }
    }

    fun selectAvatarItem(item: ShopAvatarItem) {
        if (!item.owned) {
            _selectedAvatarItem.value = item
            _selectedBannerItem.value = null
            _showPurchaseModal.value = true
        }
    }

    fun selectBannerItem(item: ShopBannerItem) {
        if (!item.owned) {
            _selectedBannerItem.value = item
            _selectedAvatarItem.value = null
            _showPurchaseModal.value = true
        }
    }

    fun closePurchaseModal() {
        _showPurchaseModal.value = false
        _selectedAvatarItem.value = null
        _selectedBannerItem.value = null
        _purchaseState.value = UIState()
    }

    fun purchaseAvatarBorder() {
        val avatarItem = _selectedAvatarItem.value ?: return

        viewModelScope.launch {
            _purchaseState.value = UIState(isLoading = true)

            when (val result = shopService.purchaseAvatarBorder(avatarItem.avatarItem.avatarId)) {
                is Resource.Success -> {
                    _purchaseState.value = UIState(isSuccess = true)
                    loadShopItems()
                    closePurchaseModal()
                }
                is Resource.Error -> {
                    _purchaseState.value = UIState(errorMessage = result.message)
                }
                is Resource.Loading -> {
                    _purchaseState.value = UIState(isLoading = true)
                }
            }
        }
    }

    fun purchaseBanner() {
        val bannerItem = _selectedBannerItem.value ?: return

        viewModelScope.launch {
            _purchaseState.value = UIState(isLoading = true)

            when (val result = shopService.purchaseBanner(bannerItem.bannerItem.bannerId)) {
                is Resource.Success -> {
                    _purchaseState.value = UIState(isSuccess = true)
                    loadShopItems()
                    closePurchaseModal()
                }
                is Resource.Error -> {
                    _purchaseState.value = UIState(errorMessage = result.message)
                }
                is Resource.Loading -> {
                    _purchaseState.value = UIState(isLoading = true)
                }
            }
        }
    }

    fun clearState() {
        _shopState.value = UIState()
        _shopAvatarItems.value = emptyList()
        _shopBannerItems.value = emptyList()
        _purchaseState.value = UIState()
        _selectedAvatarItem.value = null
        _selectedBannerItem.value = null
        _showPurchaseModal.value = false
    }
}