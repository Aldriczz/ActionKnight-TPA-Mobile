package edu.bluejack24_2.actionknight.activities

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import dagger.hilt.android.AndroidEntryPoint
import edu.bluejack24_2.actionknight.presentation.navigation.AppNavigation
import edu.bluejack24_2.actionknight.ui.theme.ActionKnightTheme
import androidx.compose.runtime.getValue
import androidx.navigation.NavDestination.Companion.hierarchy
import edu.bluejack24_2.actionknight.presentation.component.BottomNavigationBar
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.statusBars

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            ActionKnightTheme {
                val navController = rememberNavController()
                val navBackStackEntry by navController.currentBackStackEntryAsState()

                val showBottomBar = navBackStackEntry?.destination?.let { destination ->
                    destination.hierarchy.any {
                        it.route?.contains("MainAppGraph") == true
                    }
                } == true

                Scaffold(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color(0xFFEFF6FF)),
                    bottomBar = {
                        if (showBottomBar) {
                            BottomNavigationBar(navController = navController)
                        }
                    },
                    // Handle system bar insets properly
                    contentWindowInsets = WindowInsets(0), // Remove default content insets
                ) { innerPadding ->
                    AppNavigation(
                        navController = navController,
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}