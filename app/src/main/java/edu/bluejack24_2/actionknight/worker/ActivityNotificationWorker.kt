package edu.bluejack24_2.actionknight.worker

import android.Manifest
import android.content.Context
import androidx.annotation.RequiresPermission
import androidx.work.Worker
import androidx.work.WorkerParameters
import com.google.firebase.auth.FirebaseAuth
import dagger.hilt.android.EntryPointAccessors
import edu.bluejack24_2.actionknight.domain.service.notification.ActivityNotificationHelper
import edu.bluejack24_2.actionknight.di.DatabaseModule
import kotlinx.coroutines.runBlocking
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
            val activityId = inputData.getString(KEY_ACTIVITY_ID) ?: KEY_ACTIVITY_ID

            if (activityDateMillis == 0L) {
                return Result.failure()
            }

            val activityDate = Date(activityDateMillis)
            val notificationHelper = ActivityNotificationHelper(applicationContext)

            when (notificationType) {
                NOTIFICATION_TYPE_REMINDER -> {
                    notificationHelper.showActivityReminder(activityName, activityDate)
                }
                NOTIFICATION_TYPE_REMINDER_ONE_HOUR ->{
                    notificationHelper.showActivityReminderOneHour(activityName, activityDate)
                }
                NOTIFICATION_TYPE_CREATED -> {
                    notificationHelper.showActivityCreated(activityName, activityDate)
                }
                NOTIFICATION_TYPE_CREATED_ACCEPTED -> {
                    notificationHelper.showActivityCreatedAccepted(activityName, activityDate)
                }
                NOTIFICATION_TYPE_REPORT_ACCEPTED -> {
                    notificationHelper.showActivityReportAccepted(activityName, activityDate)
                }
                else -> {
                    notificationHelper.showActivityReminder(activityName, activityDate)
                }
            }

            runBlocking {
                try {
                    val currentUser = FirebaseAuth.getInstance().currentUser
                    if (currentUser != null) {
                        val entryPoint = EntryPointAccessors.fromApplication(
                            applicationContext,
                            DatabaseModule.DatabaseModuleEntryPoint::class.java
                        )
                        val notificationService = entryPoint.notificationService()

                        val message = when (notificationType) {
                            NOTIFICATION_TYPE_REMINDER -> "Your activity '$activityName' starts soon!"
                            else -> "Activity notification for '$activityName'"
                        }

                        notificationService.createNotification(
                            userId = currentUser.uid,
                            message = message,
                            type = notificationType,
                            activityName = activityName,
                            activityId = activityId
                        )
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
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
        const val KEY_ACTIVITY_ID = "activity_id"
        const val NOTIFICATION_TYPE_REMINDER = "reminder"
        const val NOTIFICATION_TYPE_REMINDER_ONE_HOUR = "reminder_one"
        const val NOTIFICATION_TYPE_CREATED = "created"
        const val NOTIFICATION_TYPE_CREATED_ACCEPTED = "created_accepted"
        const val NOTIFICATION_TYPE_REPORT_ACCEPTED = "report_created"
    }
}