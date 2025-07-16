package edu.bluejack24_2.actionknight.presentation.navigation.auth

import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import androidx.navigation.navigation
import edu.bluejack24_2.actionknight.presentation.ui.auth.login.LoginScreen
import edu.bluejack24_2.actionknight.presentation.ui.auth.register.RegisterScreen
import edu.bluejack24_2.actionknight.presentation.ui.auth.splash.SplashScreen
import kotlinx.serialization.Serializable

@Serializable
object AuthGraph

@Serializable object Login
@Serializable object Register
@Serializable object Splash

fun NavGraphBuilder.authGraph(navController: NavHostController, navigateToMain: () -> Unit) {
    navigation<AuthGraph>(startDestination = Login) {
        composable<Login> {
            LoginScreen(
                onNavigateToRegister = {
                    if(!navController.popBackStack(route = Register, inclusive = false)){
                        navController.navigate(Register) {
                            popUpTo(Login) {
                                inclusive = false
                            }
                        }
                    }
                },
                onNavigateToMain = navigateToMain
            )
        }
        composable<Register> {
            RegisterScreen(
                onNavigateToLogin = {
                    if(!navController.popBackStack(route = Login, inclusive = false)){
                        navController.navigate(Login) {
                            popUpTo(Register) {
                                inclusive = false
                            }
                        }
                    }
                },
                onNavigateToMain = navigateToMain
            )
        }
    }
}