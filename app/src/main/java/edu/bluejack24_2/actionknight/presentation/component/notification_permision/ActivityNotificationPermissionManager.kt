package edu.bluejack24_2.actionknight.presentation.ui.components

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.content.ContextCompat

/**
 * Manages notification permissions for the application
 * Provides utilities for checking and handling notification permissions
 */
object ActivityNotificationPermissionManager {
    
    /**
     * Checks if the app has permission to post notifications
     * @param context Application context
     * @return true if permission is granted or not required, false otherwise
     */
    fun isNotificationPermissionGranted(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            // For Android versions below 13, notification permission is granted by default
            true
        }
    }
    
    /**
     * Checks if notification permission is required for the current Android version
     * @return true if permission is required (Android 13+), false otherwise
     */
    fun isNotificationPermissionRequired(): Boolean {
        return Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
    }
    
    /**
     * Gets the notification permission string for requesting permissions
     * @return Permission string or null if not required
     */
    fun getNotificationPermission(): String? {
        return if (isNotificationPermissionRequired()) {
            Manifest.permission.POST_NOTIFICATIONS
        } else {
            null
        }
    }
}
