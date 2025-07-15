package edu.bluejack24_2.actionknight.presentation.ui.auth.state

data class AuthState(
    val isLoading: Boolean = false,
    val isSuccess: Boolean = false,
    val errorMessage: String? = null
)