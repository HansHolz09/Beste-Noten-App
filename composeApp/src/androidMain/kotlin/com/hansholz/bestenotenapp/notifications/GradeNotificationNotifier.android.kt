package com.hansholz.bestenotenapp.notifications

import android.annotation.SuppressLint
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationChannelCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.hansholz.bestenotenapp.R
import com.hansholz.bestenotenapp.navigation.Fragment

internal const val GRADE_CHANNEL_ID = "grade_notifications"
internal const val TIMETABLE_CHANNEL_ID = "timetable_changes"

internal fun Context.notificationContentIntent(
    route: String,
    requestCode: Int,
    date: String? = null,
): PendingIntent =
    PendingIntent.getActivity(
        this,
        requestCode,
        packageManager.getLaunchIntentForPackage(packageName)?.apply {
            addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
            putExtra("shortcut_route", route)
            putExtra("shortcut_date", date)
            putExtra("shortcut_notification", true)
        },
        PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
    )

internal actual object GradeNotificationNotifier {
    var applicationContext: Context? = null
        private set

    actual fun ensureInitialized(platformContext: Any?) {
        val context = (platformContext as? Context)?.applicationContext ?: return
        NotificationManagerCompat.from(context).apply {
            createNotificationChannelsCompat(
                listOf(
                    NotificationChannelCompat
                        .Builder(GRADE_CHANNEL_ID, NotificationManagerCompat.IMPORTANCE_DEFAULT)
                        .setName(context.getString(R.string.notification_channel_grades))
                        .build(),
                    NotificationChannelCompat
                        .Builder(TIMETABLE_CHANNEL_ID, NotificationManagerCompat.IMPORTANCE_DEFAULT)
                        .setName(context.getString(R.string.notification_channel_timetable))
                        .build(),
                ),
            )
            deleteNotificationChannel("defaultNotificationChannelId")
        }
        applicationContext = context
    }

    @SuppressLint("MissingPermission")
    actual suspend fun notifyNewGrades(notifications: List<GradeNotificationPayload>): Boolean {
        if (notifications.isEmpty()) return true
        val context = applicationContext ?: return false
        val manager = NotificationManagerCompat.from(context)
        if (!manager.areNotificationsEnabled()) return false
        return try {
            notifications.forEach { payload ->
                manager.notify(
                    payload.id,
                    0,
                    NotificationCompat
                        .Builder(context, GRADE_CHANNEL_ID)
                        .setSmallIcon(R.drawable.logo_monochrome)
                        .setContentTitle(payload.title)
                        .setContentText(payload.body)
                        .setStyle(NotificationCompat.BigTextStyle().bigText(payload.body))
                        .setContentIntent(context.notificationContentIntent(Fragment.Grades.route, GRADE_CHANNEL_ID.hashCode()))
                        .setAutoCancel(true)
                        .build(),
                )
            }
            true
        } catch (e: SecurityException) {
            e.printStackTrace()
            false
        }
    }
}
