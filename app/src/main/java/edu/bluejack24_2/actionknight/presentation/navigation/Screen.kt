package edu.bluejack24_2.actionknight.presentation.navigation

sealed class Screen(val route: String) {
    object Login : Screen("login")
    object Register : Screen("register")
    object Home : Screen("home")
    object Splash : Screen("splash")
}