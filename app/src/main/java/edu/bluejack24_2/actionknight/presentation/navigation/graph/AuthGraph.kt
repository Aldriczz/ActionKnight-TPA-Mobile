package edu.bluejack24_2.actionknight.presentation.navigation.graph

import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import androidx.navigation.navigation
import edu.bluejack24_2.actionknight.presentation.navigation.Home
import edu.bluejack24_2.actionknight.presentation.ui.auth.login.LoginScreen
import edu.bluejack24_2.actionknight.presentation.ui.auth.register.RegisterScreen
import edu.bluejack24_2.actionknight.presentation.ui.splash.SplashScreen
import kotlinx.serialization.Serializable

@Serializable
object AuthGraph

@Serializable object Login
@Serializable object Register
@Serializable object Splash

fun NavGraphBuilder.authGraph(navController: NavHostController){
    navigation<AuthGraph>(startDestination = Splash) {
        composable<Splash> {
            SplashScreen(
                onNavigateToNext = {
                    navController.navigate(Login){
                        popUpTo(Splash) { inclusive = true }
                    }
                }
            )
        }
        composable<Login> {
            LoginScreen(
                onNavigateToRegister = {
                    navController.navigate(Register)
                },
                onNavigateToHome = {
                    navController.navigate(Home) {
                        popUpTo(Login) { inclusive = true }
                    }
                },
            )
        }
        composable<Register> {
            RegisterScreen(
                onNavigateToLogin = {
                    navController.navigate(Login)
                },
                onNavigateToHome = {
                    navController.navigate(Home) {
                        popUpTo(Register) { inclusive = true }
                    }
                }
            )
        }
    }
}