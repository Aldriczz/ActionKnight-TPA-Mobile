package edu.bluejack24_2.actionknight.domain.service.notification

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import android.util.Log
import androidx.annotation.RequiresPermission
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import edu.bluejack24_2.actionknight.R
import java.text.SimpleDateFormat
import java.util.*

class ActivityNotificationHelper(private val context: Context) {

    companion object {
        private const val TAG = "ActivityNotificationHelper"
        const val CHANNEL_ID = "activity_reminders"
        private const val CHANNEL_NAME = "Activity Reminders"
        private const val CHANNEL_DESCRIPTION = "Get reminded about your upcoming activities"
        private const val REMINDER_NOTIFICATION_ID = 1001
        private const val CREATED_NOTIFICATION_ID = 1002
        private const val REMINDER_ACTIVITY_NOTIFICATION_TITLE = "Activity Tomorrow!"
        private const val REMINDER_ACTIVITY_ONE_HOUR_NOTIFICATION_TITLE = "Activity Starts In 1 Hour!"
        private const val CREATED_ACTIVITY_NOTIFICATION_TITLE = "Activity Created Successfully!"
        private const val DATE_FORMAT_PATTERN = "MMM dd 'at' HH:mm"
    }

    init {
        setupNotificationChannel()
    }

    private fun setupNotificationChannel() {
        val channel = NotificationChannel(
            CHANNEL_ID,
            CHANNEL_NAME,
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = CHANNEL_DESCRIPTION
            enableVibration(true)
            enableLights(true)
        }

        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.createNotificationChannel(channel)
    }

    @RequiresPermission(Manifest.permission.POST_NOTIFICATIONS)
    fun showActivityReminder(activityName: String, activityDate: Date) {
        if (!isNotificationPermissionGranted()) {
            return
        }

        try {
            val formattedDate = formatActivityDate(activityDate)

            val notification = NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.drawable.action_knight_logo)
                .setContentTitle(REMINDER_ACTIVITY_NOTIFICATION_TITLE)
                .setContentText("$activityName starts $formattedDate")
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setAutoCancel(true)
                .setVibrate(longArrayOf(0, 500, 250, 500))
                .build()

            NotificationManagerCompat.from(context).notify(REMINDER_NOTIFICATION_ID, notification)

        } catch (e: Exception) {
            Log.e(TAG, "Failed to show notification for $activityName: ${e.message}", e)
        }
    }

    @RequiresPermission(Manifest.permission.POST_NOTIFICATIONS)
    fun showActivityReminderOneHour(activityName: String, activityDate: Date) {
        if (!isNotificationPermissionGranted()) {
            return
        }

        try {
            val formattedDate = formatActivityDate(activityDate)

            val notification = NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.drawable.action_knight_logo)
                .setContentTitle(REMINDER_ACTIVITY_ONE_HOUR_NOTIFICATION_TITLE)
                .setContentText("$activityName starts $formattedDate")
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setAutoCancel(true)
                .setVibrate(longArrayOf(0, 500, 250, 500))
                .build()

            NotificationManagerCompat.from(context).notify(REMINDER_NOTIFICATION_ID, notification)

        } catch (e: Exception) {
            Log.e(TAG, "Failed to show notification for $activityName: ${e.message}", e)
        }
    }

    @RequiresPermission(Manifest.permission.POST_NOTIFICATIONS)
    fun showActivityCreated(activityName: String, activityDate: Date) {
        if (!isNotificationPermissionGranted()) {
            return
        }

        try {
            val formattedDate = formatActivityDate(activityDate)

            val notification = NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.drawable.action_knight_logo)
                .setContentTitle(CREATED_ACTIVITY_NOTIFICATION_TITLE)
                .setContentText("You have successfully created '$activityName' scheduled for $formattedDate")
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setAutoCancel(true)
                .setVibrate(longArrayOf(0, 300, 150, 300))
                .build()

            NotificationManagerCompat.from(context).notify(CREATED_NOTIFICATION_ID, notification)

        } catch (e: Exception) {
            Log.e(TAG, "Failed to show notification for $activityName: ${e.message}", e)
        }
    }

    @RequiresPermission(Manifest.permission.POST_NOTIFICATIONS)
    fun showActivityCreatedAccepted(activityName: String, activityDate: Date) {
        if (!isNotificationPermissionGranted()) {
            return
        }

        try {
            val formattedDate = formatActivityDate(activityDate)

            val notification = NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.drawable.action_knight_logo)
                .setContentTitle(CREATED_ACTIVITY_NOTIFICATION_TITLE)
                .setContentText("Your activity '$activityName' have been accepted  scheduled for $formattedDate")
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setAutoCancel(true)
                .setVibrate(longArrayOf(0, 300, 150, 300))
                .build()

            NotificationManagerCompat.from(context).notify(CREATED_NOTIFICATION_ID, notification)

        } catch (e: Exception) {
            Log.e(TAG, "Failed to show notification for $activityName: ${e.message}", e)
        }
    }

    @RequiresPermission(Manifest.permission.POST_NOTIFICATIONS)
    fun showActivityReportAccepted(activityName: String, activityDate: Date) {
        if (!isNotificationPermissionGranted()) {
            return
        }

        try {
            val formattedDate = formatActivityDate(activityDate)

            val notification = NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.drawable.action_knight_logo)
                .setContentTitle(CREATED_ACTIVITY_NOTIFICATION_TITLE)
                .setContentText("Your activity report '$activityName' have been accepted!")
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setAutoCancel(true)
                .setVibrate(longArrayOf(0, 300, 150, 300))
                .build()

            NotificationManagerCompat.from(context).notify(CREATED_NOTIFICATION_ID, notification)

        } catch (e: Exception) {
            Log.e(TAG, "Failed to show notification for $activityName: ${e.message}", e)
        }
    }

    fun isNotificationPermissionGranted(): Boolean {
         if (
                ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.POST_NOTIFICATIONS
                ) == PackageManager.PERMISSION_GRANTED
            ) {
             return true
         }
        return false
    }

    private fun formatActivityDate(date: Date): String {
        val dateFormat = SimpleDateFormat(DATE_FORMAT_PATTERN, Locale.getDefault())
        return dateFormat.format(date)
    }
}
