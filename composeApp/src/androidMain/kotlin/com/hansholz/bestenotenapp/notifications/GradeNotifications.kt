package com.hansholz.bestenotenapp.notifications

import android.Manifest
import android.app.Activity
import android.app.AlarmManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.Build
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.core.net.toUri
import com.hansholz.bestenotenapp.security.kSafeProvider
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancelChildren
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.lang.ref.WeakReference

internal fun isNotificationChannelEnabled(
    context: Context,
    id: String,
): Boolean {
    val manager = NotificationManagerCompat.from(context)
    return manager.areNotificationsEnabled() && manager.getNotificationChannelCompat(id)?.importance != NotificationManagerCompat.IMPORTANCE_NONE
}

actual object GradeNotifications {
    actual val isSupported: Boolean = true

    private const val ALARM_REQUEST_CODE = 1002
    private const val KEY_NEXT_ALARM = "gradeNotificationsNextAlarm"

    private var applicationContext: Context? = null
    private var activityRef: WeakReference<Activity?> = WeakReference(null)
    private var alarmManager: AlarmManager? = null
    private var permissionLauncher: ActivityResultLauncher<String>? = null
    private var permissionResult: CompletableDeferred<Boolean>? = null
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    actual fun initialize(platformContext: Any?) {
        when (platformContext) {
            is Activity -> {
                activityRef = WeakReference(platformContext)
                setApplicationContext(platformContext.applicationContext)
                if (platformContext is ComponentActivity) {
                    permissionLauncher =
                        platformContext.activityResultRegistry.register(
                            "gradeNotificationPermission",
                            platformContext,
                            ActivityResultContracts.RequestPermission(),
                        ) { granted ->
                            permissionResult?.complete(granted)
                        }
                }
            }

            is Context -> {
                setApplicationContext(platformContext.applicationContext)
            }
        }
        ensureNotificationServiceInitialized(platformContext ?: applicationContext)
        refreshScheduling()
    }

    actual fun refreshScheduling() = refreshScheduling(replace = false)

    private fun refreshScheduling(replace: Boolean) {
        val context = applicationContext ?: return
        if (!GradeNotificationEngine.shouldSchedule()) {
            cancelScheduledAlarms()
            return
        }
        ensureNotificationServiceInitialized(context)
        scheduleNextAlarm(context, replace)
    }

    actual fun onSettingsUpdated() {
        refreshScheduling(replace = true)
        checkBaseline()
    }

    actual fun onLogin() {
        refreshScheduling()
        checkBaseline()
    }

    actual fun onLogout() {
        scope.coroutineContext.cancelChildren()
        cancelScheduledAlarms()
        applicationContext?.let { NotificationManagerCompat.from(it).cancelAll() }
        GradeNotificationEngine.clearKnownGrades()
    }

    actual suspend fun requestPermission(): Boolean =
        withContext(Dispatchers.Main) {
            val activity = activityRef.get() ?: return@withContext false
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
                ContextCompat.checkSelfPermission(activity, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
            ) {
                if (!hasPermission()) return@withContext false
                requestExactAlarmPermissionIfNeeded(activity)
                return@withContext true
            }

            val launcher = permissionLauncher ?: return@withContext false
            val result =
                permissionResult ?: CompletableDeferred<Boolean>().also {
                    permissionResult = it
                    launcher.launch(Manifest.permission.POST_NOTIFICATIONS)
                }
            try {
                val granted = result.await()
                if (granted) requestExactAlarmPermissionIfNeeded(activity)
                granted
            } finally {
                if (permissionResult === result) permissionResult = null
            }
        }

    actual suspend fun hasPermission(): Boolean {
        val context = applicationContext ?: return false
        return NotificationManagerCompat.from(context).areNotificationsEnabled()
    }

    actual fun openSystemSettings() {
        val context = activityRef.get() ?: applicationContext ?: return
        val intent =
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
            } else {
                Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, "package:${context.packageName}".toUri())
            }
        context.startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    }

    internal fun onAlarmFired(
        context: Context,
        pendingResult: BroadcastReceiver.PendingResult,
    ) {
        val appContext = applicationContext ?: context.applicationContext.also { setApplicationContext(it) }
        if (!GradeNotificationEngine.shouldSchedule()) {
            cancelScheduledAlarms()
            pendingResult.finish()
            return
        }
        ensureNotificationServiceInitialized(appContext)
        scheduleNextAlarm(appContext)
        scope.launch {
            var success = false
            try {
                success = runCheckIfPermitted(appContext)
            } finally {
                if (GradeNotificationEngine.shouldSchedule()) scheduleNextAlarm(appContext, maxDelayMillis = if (success) Long.MAX_VALUE else 60 * 60_000L)
                pendingResult.finish()
            }
        }
    }

    internal fun handleBootCompleted(context: Context) {
        setApplicationContext(context.applicationContext)
        ensureNotificationServiceInitialized(applicationContext)
        refreshScheduling(replace = true)
    }

    private fun checkBaseline() {
        val context = applicationContext ?: return
        val needsBaseline = TimetableNotificationEngine.needsBaseline() || (GradeNotificationEngine.isEnabled() && !GradeNotificationEngine.hasBaseline())
        if (needsBaseline && GradeNotificationEngine.shouldSchedule()) scope.launch { runCheckIfPermitted(context) }
    }

    private fun setApplicationContext(context: Context) {
        applicationContext = context
        if (alarmManager == null) {
            alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager
        }
    }

    private fun scheduleNextAlarm(
        context: Context,
        replace: Boolean = true,
        maxDelayMillis: Long = Long.MAX_VALUE,
    ) {
        val now = System.currentTimeMillis()
        val nextCheck = now + GradeNotificationEngine.getNextCheckDelayMillis().coerceAtMost(maxDelayMillis)
        val triggerAtMillis =
            kSafeProvider(GradeNotificationEngine.kSafe) {
                val scheduled = get(KEY_NEXT_ALARM, 0L)
                (if (!replace && scheduled in now..nextCheck) scheduled else nextCheck).also { put(KEY_NEXT_ALARM, it) }
            }
        val manager =
            alarmManager ?: (context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager)?.also {
                alarmManager = it
            }
        val pendingIntent = createPendingIntent(context)
        manager?.cancel(pendingIntent)
        try {
            manager?.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pendingIntent)
        } catch (_: SecurityException) {
            manager?.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pendingIntent)
        }
    }

    private fun cancelScheduledAlarms() {
        val context = applicationContext ?: return
        GradeNotificationEngine.kSafe.deleteDirect(KEY_NEXT_ALARM)
        val existingIntent =
            PendingIntent.getBroadcast(
                context,
                ALARM_REQUEST_CODE,
                Intent(context, GradeNotificationReceiver::class.java),
                PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE,
            )
        if (existingIntent != null) {
            val manager =
                alarmManager ?: (context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager)?.also {
                    alarmManager = it
                }
            manager?.cancel(existingIntent)
            existingIntent.cancel()
        }
    }

    private suspend fun runCheckIfPermitted(context: Context): Boolean {
        if (!hasPermission()) {
            GradeNotificationEngine.disable()
            cancelScheduledAlarms()
            return true
        }
        if (isWifiRequiredAndUnavailable(context)) {
            return false
        }
        return GradeNotificationEngine.runCheck(
            grades = isNotificationChannelEnabled(context, GRADE_CHANNEL_ID),
            timetable = isNotificationChannelEnabled(context, TIMETABLE_CHANNEL_ID),
        ) == GradeNotificationOutcome.Success
    }

    private fun isWifiRequiredAndUnavailable(context: Context): Boolean {
        if (!GradeNotificationEngine.isWifiOnlyEnabled()) return false
        val connectivityManager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager ?: return true
        val network = connectivityManager.activeNetwork ?: return true
        val capabilities = connectivityManager.getNetworkCapabilities(network) ?: return true
        return !capabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)
    }

    private fun ensureNotificationServiceInitialized(platformContext: Any?) {
        GradeNotificationNotifier.ensureInitialized(platformContext ?: applicationContext)
    }

    private fun requestExactAlarmPermissionIfNeeded(activity: Activity?) {
        if (activity == null || Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return
        val manager = activity.getSystemService(AlarmManager::class.java) ?: return
        if (!manager.canScheduleExactAlarms()) {
            val intent =
                Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM).apply {
                    data = "package:${activity.packageName}".toUri()
                }
            activity.startActivity(intent)
        }
    }

    private fun createPendingIntent(context: Context): PendingIntent {
        val intent = Intent(context, GradeNotificationReceiver::class.java)
        return PendingIntent.getBroadcast(
            context,
            ALARM_REQUEST_CODE,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
    }
}
