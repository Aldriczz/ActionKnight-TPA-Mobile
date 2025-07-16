package edu.bluejack24_2.actionknight.presentation.navigation.graph

import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import androidx.navigation.navigation
import edu.bluejack24_2.actionknight.presentation.ui.profile.ProfileScreen
import kotlinx.serialization.Serializable

@Serializable
object ProfileGraph

@Serializable object Profile

fun NavGraphBuilder.profileGraph(navController: NavHostController){
    navigation<ProfileGraph>(startDestination = Profile){
        composable<Profile> {
            ProfileScreen()
        }
    }
}