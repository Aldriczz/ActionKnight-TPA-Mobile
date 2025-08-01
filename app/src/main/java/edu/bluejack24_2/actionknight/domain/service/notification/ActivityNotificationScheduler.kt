package edu.bluejack24_2.actionknight.domain.service.notification

import android.content.Context
import android.util.Log
import androidx.work.*
import edu.bluejack24_2.actionknight.data.model.Activity
import edu.bluejack24_2.actionknight.worker.ActivityNotificationWorker
import java.util.concurrent.TimeUnit

object ActivityNotificationScheduler {
    private const val TAG = "ActivityNotificationScheduler"
    private const val WORK_NAME_PREFIX = "activity_reminder"
    private const val WORK_TAG_PREFIX = "activity_notification"
    private const val HOUR_IN_MILLIS = 60 * 60 * 1000L
    private const val ONE_DAY_IN_MILLIS = 24 * HOUR_IN_MILLIS

    fun scheduleActivityReminder(context: Context, activity: Activity) {
        if (activity.activtyId.isEmpty()) return

        val currentTime = System.currentTimeMillis()
        val activityStartTime = activity.startDatetime.toDate().time

        val oneDayBefore = activityStartTime - ONE_DAY_IN_MILLIS
        if (oneDayBefore > currentTime) {
            val delayMillis = oneDayBefore - currentTime
            enqueueActivityReminder(
                context,
                activity,
                delayMillis,
                createWorkName(activity.activtyId, "oneday"),
                createWorkTag(activity.activtyId, "oneday")
            )
        }

        val oneHourBefore = activityStartTime - HOUR_IN_MILLIS
        if (oneHourBefore > currentTime) {
            val delayMillis = oneHourBefore - currentTime
            enqueueActivityReminder(
                context,
                activity,
                delayMillis,
                createWorkName(activity.activtyId, "onehour"),
                createWorkTag(activity.activtyId, "onehour"),
                notificationType = ActivityNotificationWorker.NOTIFICATION_TYPE_REMINDER_ONE_HOUR
            )
        }
    }

    private fun enqueueActivityReminder(
        context: Context,
        activity: Activity,
        delayMillis: Long,
        workName: String,
        workTag: String,
        notificationType: String = ActivityNotificationWorker.NOTIFICATION_TYPE_REMINDER
    ) {
        val workData = createWorkData(activity.activtyId, activity.name, activity.startDatetime.toDate().time, notificationType)

        val notificationWork = OneTimeWorkRequestBuilder<ActivityNotificationWorker>()
            .setInitialDelay(delayMillis, TimeUnit.MILLISECONDS)
            .setInputData(workData)
            .addTag(workTag)
            .build()

        WorkManager.getInstance(context).enqueueUniqueWork(
            workName,
            ExistingWorkPolicy.REPLACE,
            notificationWork
        )
    }

    fun createActivityReminder(context: Context, activity: Activity) {
        if (activity.activtyId.isEmpty()) return

        enqueueActivityReminder(
            context,
            activity,
            0,
            createWorkName(activity.activtyId, "create"),
            createWorkTag(activity.activtyId, "create"),
            ActivityNotificationWorker.NOTIFICATION_TYPE_CREATED
        )
    }

    fun createActivityAcceptedNotification(context: Context, activityName: String, activityId: String, activityStartTime: Long) {
        if (activityId.isEmpty()) return

        val workData = createWorkData(activityId, activityName, activityStartTime, ActivityNotificationWorker.NOTIFICATION_TYPE_CREATED_ACCEPTED)

        val notificationWork = OneTimeWorkRequestBuilder<ActivityNotificationWorker>()
            .setInitialDelay(0, TimeUnit.MILLISECONDS)
            .setInputData(workData)
            .addTag(createWorkTag(activityId, "accepted"))
            .build()

        WorkManager.getInstance(context).enqueueUniqueWork(
            createWorkName(activityId, "accepted"),
            ExistingWorkPolicy.REPLACE,
            notificationWork
        )
    }

    fun createReportAcceptedNotification(context: Context, activityName: String, activityId: String, activityStartTime: Long) {
        if (activityId.isEmpty()) return

        val workData = createWorkData(activityId, activityName, activityStartTime, ActivityNotificationWorker.NOTIFICATION_TYPE_REPORT_ACCEPTED)

        val notificationWork = OneTimeWorkRequestBuilder<ActivityNotificationWorker>()
            .setInitialDelay(0, TimeUnit.MILLISECONDS)
            .setInputData(workData)
            .addTag(createWorkTag(activityId, "accepted_report"))
            .build()

        WorkManager.getInstance(context).enqueueUniqueWork(
            createWorkName(activityId, "accepted_report"),
            ExistingWorkPolicy.REPLACE,
            notificationWork
        )
    }

    fun cancelActivityReminder(context: Context, activityId: String) {
        if (activityId.isEmpty()) {
            Log.w(TAG, "Cannot cancel reminder for empty activity Id")
            return
        }

        WorkManager.getInstance(context).cancelUniqueWork(createWorkName(activityId, "oneday"))
        WorkManager.getInstance(context).cancelUniqueWork(createWorkName(activityId, "onehour"))
    }

    private fun createWorkData(activityId : String, activityName: String, activityStartTime: Long, notificationType: String = ActivityNotificationWorker.NOTIFICATION_TYPE_REMINDER): Data {
        return workDataOf(
            ActivityNotificationWorker.KEY_ACTIVITY_NAME to activityName,
            ActivityNotificationWorker.KEY_ACTIVITY_ID to activityId,
            ActivityNotificationWorker.KEY_ACTIVITY_DATE to activityStartTime,
            ActivityNotificationWorker.KEY_NOTIFICATION_TYPE to notificationType
        )
    }

    private fun createWorkName(activityId: String, suffix: String): String {
        return "${WORK_NAME_PREFIX}_${suffix}_$activityId"
    }

    private fun createWorkTag(activityId: String, suffix: String): String {
        return "${WORK_TAG_PREFIX}_${suffix}_$activityId"
    }
}
