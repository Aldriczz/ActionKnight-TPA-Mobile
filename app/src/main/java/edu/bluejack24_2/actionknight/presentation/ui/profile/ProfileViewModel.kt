package edu.bluejack24_2.actionknight.presentation.ui.profile

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import edu.bluejack24_2.actionknight.data.model.Activity
import edu.bluejack24_2.actionknight.data.model.Resource
import edu.bluejack24_2.actionknight.data.model.User
import edu.bluejack24_2.actionknight.domain.repository.UserRepository
import edu.bluejack24_2.actionknight.presentation.ui.state.UIState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val userRepository: UserRepository
) : ViewModel() {

    private val _user = MutableStateFlow<User?>(null)
    val user: StateFlow<User?> = _user.asStateFlow()

    private val _profileState = MutableStateFlow(UIState())
    val profileState: StateFlow<UIState> = _profileState.asStateFlow()

    fun getCurrentUserInfo(){
        viewModelScope.launch {
            _profileState.value = UIState(isLoading = true)

            when (val userResult = userRepository.getCurrentUserInfo()) {
                is Resource.Success -> {
                    _user.value = userResult.data
                    val name = userResult.data?.username!!
                    Log.d("nigga", name)
                    _profileState.value =UIState(isSuccess = true)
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

    fun clearState() {
        _profileState.value = UIState()
    }

}