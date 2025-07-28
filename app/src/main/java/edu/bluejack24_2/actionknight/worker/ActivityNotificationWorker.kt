package edu.bluejack24_2.actionknight.worker

import android.Manifest
import android.content.Context
import androidx.annotation.RequiresPermission
import androidx.work.Worker
import androidx.work.WorkerParameters
import edu.bluejack24_2.actionknight.domain.service.notification.ActivityNotificationHelper
import java.util.Date

class ActivityNotificationWorker(
    context: Context,
    params: WorkerParameters
) : Worker(context, params) {

    @RequiresPermission(Manifest.permission.POST_NOTIFICATIONS)
    override fun doWork(): Result {
        return try {
            val activityName = inputData.getString(KEY_ACTIVITY_NAME)
                ?: return Result.failure()
            val activityDateMillis = inputData.getLong(KEY_ACTIVITY_DATE, 0)
            val notificationType = inputData.getString(KEY_NOTIFICATION_TYPE) ?: NOTIFICATION_TYPE_REMINDER

            if (activityDateMillis == 0L) {
                return Result.failure()
            }

            val activityDate = Date(activityDateMillis)
            val notificationHelper = ActivityNotificationHelper(applicationContext)

            when (notificationType) {
                NOTIFICATION_TYPE_REMINDER -> {
                    notificationHelper.showActivityReminder(activityName, activityDate)
                }
                NOTIFICATION_TYPE_CREATED -> {
                    notificationHelper.showActivityCreated(activityName, activityDate)
                }
                else -> {
                    notificationHelper.showActivityReminder(activityName, activityDate)
                }
            }

            Result.success()

        } catch (e: Exception) {
            Result.failure()
        }
    }

    companion object {
        const val KEY_ACTIVITY_NAME = "activity_name"
        const val KEY_ACTIVITY_DATE = "activity_date"
        const val KEY_NOTIFICATION_TYPE = "notification_type"
        const val NOTIFICATION_TYPE_REMINDER = "reminder"
        const val NOTIFICATION_TYPE_CREATED = "created"
    }
}