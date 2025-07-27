package edu.bluejack24_2.actionknight.presentation.ui.components

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

@Composable
fun NotificationPermissionCard(
    onPermissionGranted: () -> Unit = {},
    onPermissionDenied: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    
    var showPermissionDialog by remember { mutableStateOf(false) }
    var permissionGranted by remember { 
        mutableStateOf(ActivityNotificationPermissionManager.isNotificationPermissionGranted(context)) 
    }
    
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        permissionGranted = isGranted
        if (isGranted) {
            onPermissionGranted()
        } else {
            onPermissionDenied()
        }
        showPermissionDialog = false
    }
    
    // Only show for Android 13+ (API 33+) where notification permission is required
    if (ActivityNotificationPermissionManager.isNotificationPermissionRequired() && !permissionGranted) {
        Card(
            modifier = modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f)
            ),
            shape = RoundedCornerShape(12.dp)
        ) {
            Column(
                modifier = Modifier
                    .padding(16.dp)
                    .fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Notifications,
                    contentDescription = "Notifications",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(32.dp)
                )
                
                Text(
                    text = "Enable Activity Reminders",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                
                Text(
                    text = "Get notified one day before your joined activities start. Never miss an important event!",
                    style = MaterialTheme.typography.bodyMedium,
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                
                Button(
                    onClick = {
                        showPermissionDialog = true
                        ActivityNotificationPermissionManager.getNotificationPermission()?.let { permission ->
                            permissionLauncher.launch(permission)
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text("Enable Notifications")
                }
            }
        }
    }
    
    // Update permission status when this composable recomposes
    LaunchedEffect(Unit) {
        permissionGranted = ActivityNotificationPermissionManager.isNotificationPermissionGranted(context)
    }
}

@Composable
fun NotificationStatusIndicator(
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var permissionGranted by remember { 
        mutableStateOf(ActivityNotificationPermissionManager.isNotificationPermissionGranted(context)) 
    }
    
    LaunchedEffect(Unit) {
        permissionGranted = ActivityNotificationPermissionManager.isNotificationPermissionGranted(context)
    }
    
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Icon(
            imageVector = Icons.Default.Notifications,
            contentDescription = "Notification Status",
            tint = if (permissionGranted) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(16.dp)
        )
        
        Text(
            text = if (permissionGranted) "Reminders enabled" else "Reminders disabled",
            style = MaterialTheme.typography.bodySmall,
            color = if (permissionGranted) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
