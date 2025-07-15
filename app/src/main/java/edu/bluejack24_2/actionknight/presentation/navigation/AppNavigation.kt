package edu.bluejack24_2.actionknight.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import edu.bluejack24_2.actionknight.presentation.viewmodel.AuthViewModel
import edu.bluejack24_2.actionknight.presentation.ui.login.LoginScreen
import edu.bluejack24_2.actionknight.presentation.ui.register.RegisterScreen
import edu.bluejack24_2.actionknight.presentation.ui.home.HomeScreen
import edu.bluejack24_2.actionknight.presentation.viewmodel.ActivityViewModel
import edu.bluejack24_2.actionknight.presentation.ui.splash.SplashScreen

@Composable
fun AppNavigation(
    navController: NavHostController,
    modifier: Modifier = Modifier,
    authViewModel: AuthViewModel = hiltViewModel(),
    activityViewModel: ActivityViewModel = hiltViewModel()
) {
    val startDestination = if (authViewModel.isUserLoggedIn()) {
        Screen.Home.route
    } else {
        Screen.Login.route
    }

    NavHost(
        navController = navController,
        startDestination = Screen.Splash.route,
        modifier = modifier
    ) {
        composable(Screen.Splash.route) {
            SplashScreen(navController, startDestination)
        }
        composable(Screen.Login.route) {
            val loginState by authViewModel.loginState.collectAsState()
            
            LoginScreen(
                loginState = loginState,
                onLogin = { email, password ->
                    authViewModel.login(email, password)
                },
                onNavigateToRegister = {
                    authViewModel.clearState()
                    navController.navigate(Screen.Register.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                },
                onLoginSuccess = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.Register.route) {
            val registerState by authViewModel.registerState.collectAsState()
            
            RegisterScreen(
                registerState = registerState,
                onRegister = { email, password, username, profilePictureUri ->
                    authViewModel.register(email, password, username, profilePictureUri)
                },
                onNavigateToLogin = {
                    authViewModel.clearState()
                    navController.navigate(Screen.Login.route) {
                        popUpTo(Screen.Register.route) { inclusive = true }
                    }
                },
                onRegisterSuccess = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Register.route) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.Home.route) {
            val activityList by activityViewModel.activities.collectAsState()
            val activityState by activityViewModel.getActivitiesState.collectAsState()
            LaunchedEffect(Unit) {
                activityViewModel.getActivities()
            }
            HomeScreen(
                activityState = activityState,
                activityList = activityList,
                onLogout = {
                    authViewModel.signOut()
                    navController.navigate(Screen.Login.route) {
                        popUpTo(Screen.Home.route) { inclusive = true }
                    }
                }
            )
        }
    }
}