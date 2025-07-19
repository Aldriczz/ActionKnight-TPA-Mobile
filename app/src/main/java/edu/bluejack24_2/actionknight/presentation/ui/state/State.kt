package edu.bluejack24_2.actionknight.presentation.ui.state

data class UIState(
    val isLoading: Boolean = false,
    val isSuccess: Boolean = false,
    val errorMessage: String? = null
)