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
import edu.bluejack24_2.actionknight.presentation.ui.auth.login.LoginScreen
import edu.bluejack24_2.actionknight.presentation.ui.auth.register.RegisterScreen
import edu.bluejack24_2.actionknight.presentation.ui.home.HomeScreen
import edu.bluejack24_2.actionknight.presentation.ui.splash.SplashScreen
import edu.bluejack24_2.actionknight.presentation.viewmodel.ActivityViewModel
import kotlinx.serialization.Serializable

// Graph
@Serializable object Auth

// Routes
@Serializable object Login
@Serializable object Register
@Serializable object Home
@Serializable object Splash

@Composable
fun AppNavigation(
    navController: NavHostController,
    modifier: Modifier = Modifier,
    authViewModel: AuthViewModel = hiltViewModel(),
    activityViewModel: ActivityViewModel = hiltViewModel()
) {
    val startDestination = if (authViewModel.isUserLoggedIn()) {
        Home
    } else {
        Login
    }

    NavHost(
        navController = navController,
        startDestination = Splash,
        modifier = modifier
    ) {
        composable<Splash> {
            SplashScreen(
                onNavigateToNext = {
                    navController.navigate(startDestination){
                        popUpTo(Splash) { inclusive = true }
                    }
                }
            )
        }
        composable<Login> {
            val loginState by authViewModel.loginState.collectAsState()

            LoginScreen(
                loginState = loginState,
                onLogin = { email, password ->
                    authViewModel.login(email, password)
                },
                onNavigateToRegister = {
                    authViewModel.clearState()
                    navController.navigate(Register) {
                        popUpTo(Login) { inclusive = true }
                    }
                },
                checkLoginStatus = {
                    if(authViewModel.isUserLoggedIn()){
                        navController.navigate(Home) {
                            popUpTo(Login) { inclusive = true }
                        }
                    }
                } ,
                onLoginSuccess = {
                    authViewModel.clearState()
                    navController.navigate(Home) {
                        popUpTo(Login) { inclusive = true }
                    }
                }
            )
        }

        composable<Register> {
            val registerState by authViewModel.registerState.collectAsState()

            RegisterScreen(
                registerState = registerState,
                onRegister = { email, password, username, profilePictureUri ->
                    authViewModel.register(email, password, username, profilePictureUri)
                },
                onNavigateToLogin = {
                    authViewModel.clearState()
                    navController.navigate(Login) {
                        popUpTo(Register) { inclusive = true }
                    }
                },
                onRegisterSuccess = {
                    navController.navigate(Home) {
                        popUpTo(Register) { inclusive = true }
                    }
                }
            )
        }

        composable<Home> {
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
                    navController.navigate(Login) {
                        popUpTo(Home) { inclusive = true }
                    }
                }
            )
        }
    }
}