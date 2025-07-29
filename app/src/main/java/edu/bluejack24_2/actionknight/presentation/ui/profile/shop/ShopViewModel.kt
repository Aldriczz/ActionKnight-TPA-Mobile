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

    fun loadShopItemsForUser(userId: String) {
        viewModelScope.launch {
            _shopState.value = UIState(isLoading = true)

            when (val result = shopService.getAllShopItems(userId)) {
                is Resource.Success -> {
                    val avatarItems = result.data?.avatarItems ?: emptyList()
                    val bannerItems = result.data?.bannerItems ?: emptyList()

                    _shopAvatarItems.value = avatarItems
                    _shopBannerItems.value = bannerItems
                    _shopState.value = UIState(isSuccess = true)
                }
                is Resource.Error -> {
                    _shopAvatarItems.value = emptyList()
                    _shopBannerItems.value = emptyList()
                    _shopState.value = UIState(errorMessage = result.message)
                }
                is Resource.Loading -> {
                    _shopState.value = UIState(isLoading = true)
                }
            }
        }
    }

    fun clearState() {
        _shopState.value = UIState()
        _shopAvatarItems.value = emptyList()
        _shopBannerItems.value = emptyList()
    }
}