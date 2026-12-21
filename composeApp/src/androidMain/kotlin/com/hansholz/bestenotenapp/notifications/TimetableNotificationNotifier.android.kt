package com.hansholz.bestenotenapp.notifications

import android.annotation.SuppressLint
import android.app.NotificationManager
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.hansholz.bestenotenapp.R
import com.hansholz.bestenotenapp.navigation.Fragment

internal actual object TimetableNotificationNotifier {
    actual val isSupported: Boolean = true

    private val applicationContext get() = GradeNotificationNotifier.applicationContext

    actual fun isEnabled(): Boolean = applicationContext?.let { isNotificationChannelEnabled(it, TIMETABLE_CHANNEL_ID) } ?: false

    actual fun shownIds(tag: String): Set<Int> =
        applicationContext
            ?.getSystemService(NotificationManager::class.java)
            ?.activeNotifications
            ?.filter { it.tag == "timetable_$tag" }
            ?.mapTo(mutableSetOf()) { it.id }
            .orEmpty()

    @SuppressLint("MissingPermission")
    actual fun show(
        tag: String,
        date: String,
        payloads: List<TimetableNotificationPayload>,
        alert: Boolean,
    ): Boolean {
        val context = applicationContext ?: return false
        val manager = NotificationManagerCompat.from(context)
        if (!manager.areNotificationsEnabled()) return false
        val pendingIntent = context.notificationContentIntent(Fragment.Timetable.route, tag.hashCode(), date)
        return try {
            payloads.forEach { payload ->
                manager.notify(
                    "timetable_$tag",
                    payload.id,
                    NotificationCompat
                        .Builder(context, TIMETABLE_CHANNEL_ID)
                        .setSmallIcon(R.drawable.logo_monochrome)
                        .setContentTitle(payload.title)
                        .setContentText(payload.body)
                        .setStyle(NotificationCompat.BigTextStyle().bigText(payload.bigText ?: payload.body))
                        .setContentIntent(pendingIntent)
                        .setAutoCancel(true)
                        .setGroup("timetable_$tag")
                        .setGroupSummary(payload.summary)
                        .setSilent(!alert || payload.summary)
                        .build(),
                )
            }
            true
        } catch (e: SecurityException) {
            e.printStackTrace()
            false
        }
    }

    actual fun cancel(
        tag: String,
        ids: Set<Int>,
    ) {
        val context = applicationContext ?: return
        ids.forEach { NotificationManagerCompat.from(context).cancel("timetable_$tag", it) }
    }
}
