package edu.bluejack24_2.actionknight.presentation.ui.profile

import androidx.lifecycle.ViewModel
import edu.bluejack24_2.actionknight.domain.repository.ActivityRepository
import edu.bluejack24_2.actionknight.domain.repository.UserRepository
import javax.inject.Inject

class ProfileViewModel @Inject constructor(
    private val userRepository: UserRepository
) : ViewModel() {


}