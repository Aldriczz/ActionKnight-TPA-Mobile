package edu.bluejack24_2.actionknight.presentation.component

import androidx.compose.foundation.layout.height
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.List
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Composable
fun BottomNavigationBar() {
    NavigationBar(containerColor = Color.White, modifier = Modifier.height(56.dp)) {
        NavigationBarItem(
            colors = NavigationBarItemDefaults.colors(Color.Gray),
            icon = { Icon(Icons.Default.Home, contentDescription = "Home") },
            selected = true,
            onClick = { }
        )
        NavigationBarItem(
            colors = NavigationBarItemDefaults.colors(Color.Gray),
            icon = { Icon(Icons.Default.List, contentDescription = "History") },
            selected = false,
            onClick = { }
        )
        NavigationBarItem(
            colors = NavigationBarItemDefaults.colors(Color.Gray),
            icon = { Icon(Icons.Default.Add, contentDescription = "Add") },
            selected = false,
            onClick = { }
        )
        NavigationBarItem(
            colors = NavigationBarItemDefaults.colors(Color.Gray),
            icon = { Icon(Icons.Default.DateRange, contentDescription = "Calendar") },
            selected = false,
            onClick = { }
        )
        NavigationBarItem(
            colors = NavigationBarItemDefaults.colors(Color.Gray),
            icon = { Icon(Icons.Default.AccountCircle, contentDescription = "Profile") },
            selected = false,
            onClick = { }
        )
    }
}
