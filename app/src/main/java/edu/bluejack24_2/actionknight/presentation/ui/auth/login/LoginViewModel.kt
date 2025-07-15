package edu.bluejack24_2.actionknight.presentation.ui.auth.login

import androidx.lifecycle.ViewModel
import edu.bluejack24_2.actionknight.data.repository.UserRepositoryImpl
import edu.bluejack24_2.actionknight.domain.repository.UserRepository
import javax.inject.Inject

class LoginViewModel @Inject constructor(
    private val userRepository: UserRepository
 ) : ViewModel() {

}