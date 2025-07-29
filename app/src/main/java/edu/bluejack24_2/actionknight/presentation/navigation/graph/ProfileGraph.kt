package edu.bluejack24_2.actionknight.presentation.navigation.graph

import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import androidx.navigation.navigation
import androidx.navigation.toRoute
import edu.bluejack24_2.actionknight.presentation.navigation.auth.Login
import edu.bluejack24_2.actionknight.presentation.ui.admin.AdminScreen
import edu.bluejack24_2.actionknight.presentation.ui.profile.admin_shop.AdminShopScreen
import edu.bluejack24_2.actionknight.presentation.ui.edit_profile.EditProfileScreen
import edu.bluejack24_2.actionknight.presentation.ui.profile.ProfileScreen
import edu.bluejack24_2.actionknight.presentation.ui.profile.leaderboard.LeaderboardScreen
import edu.bluejack24_2.actionknight.presentation.ui.profile.shop.ShopScreen
import kotlinx.serialization.Serializable

@Serializable
object ProfileGraph

@Serializable object Profile
@Serializable object EditProfile
@Serializable object Leaderboard
@Serializable object Shop
@Serializable object Admin
@Serializable object AdminShop
@Serializable data class OtherProfile(val userId: String)

fun NavGraphBuilder.profileGraph(navController: NavHostController){
    navigation<ProfileGraph>(startDestination = Profile){
        composable<Profile> {
            ProfileScreen(
                onNavigateToEditProfile = {
                    if (!navController.popBackStack(route = EditProfile, inclusive = false)) {
                        navController.navigate(EditProfile) {
                            popUpTo(Profile) {
                                inclusive = false
                            }
                        }
                    }
                },
                onNavigateToAuth = {
                    if (!navController.popBackStack(route = Login, inclusive = false)) {
                        navController.navigate(Login) {
                            popUpTo(Profile) {
                                inclusive = false
                            }
                        }
                    }
                },
                onNavigateToAdmin = {
                    if (!navController.popBackStack(route = Admin, inclusive = false)) {
                        navController.navigate(Admin) {
                            popUpTo(Profile) {
                                inclusive = true
                            }
                        }
                    }
                },
                onNavigateToLeaderboard = {
                    if (!navController.popBackStack(route = Leaderboard, inclusive = false)) {
                        navController.navigate(Leaderboard) {
                            popUpTo(Profile) {
                                inclusive = false
                            }
                        }
                    }
                },
            )
        }
        composable<EditProfile> {
            EditProfileScreen(
                onNavigateToProfile = {
                if(!navController.popBackStack(route = Profile, inclusive = false)){
                    navController.navigate(Profile) {
                        popUpTo(EditProfile) {
                            inclusive = false
                        }
                    }
                }
            },
                onNavigateToShop = {
                    if (!navController.popBackStack(route = Shop, inclusive = false)) {
                        navController.navigate(Shop) {
                            popUpTo(Profile) {
                                inclusive = false
                            }
                        }
                    }
                }
            )
        }
        composable<Leaderboard> {
            LeaderboardScreen(
                onNavigateToOtherProfile = { userId ->
                    navController.navigate(OtherProfile(userId))
                }
            )
        }
        composable<Shop> {
            ShopScreen()
        }
        composable<AdminShop> {
            AdminShopScreen(
                onBackClick = {
                    navController.popBackStack()
                },
            )
        }
        composable<Admin> {
            AdminScreen(
                onBackClick = {
                    navController.popBackStack()
                },
                onNavigateToAuth = {
                    navController.navigate(Login) {
                        popUpTo(Admin) {
                            inclusive = true
                        }
                    }
                },
                onNavigateToAdminShop = {
                    navController.navigate(AdminShop) {
                        popUpTo(Admin) {
                            inclusive = true
                        }
                    }
                }
            )
        }
        composable<OtherProfile> { backStackEntry ->
            val otherProfile = backStackEntry.toRoute<OtherProfile>()
            ProfileScreen(
                userId = otherProfile.userId,
                onBackClick = {
                    navController.popBackStack()
                }
            )
        }
    }
}