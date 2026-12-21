package com.prepbuddy.app.platform

import android.Manifest
import android.app.AlarmManager
import android.app.NotificationManager
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.os.PowerManager
import com.prepbuddy.app.domain.ChannelCounts
import com.prepbuddy.app.domain.SystemStatus

// Vendor services can be absent or refuse a query. Keep other rows readable independently.
private inline fun <T> readStatus(read: () -> T): T? = try {
    read()
} catch (_: RuntimeException) {
    null
}

internal fun systemStatus(context: Context) = SystemStatus(
    notifications = readStatus {
        if (Build.VERSION.SDK_INT >= 33) {
            context.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED &&
                context.getSystemService(NotificationManager::class.java)?.areNotificationsEnabled() == true
        } else context.getSystemService(NotificationManager::class.java)?.areNotificationsEnabled()
    },
    channels = readStatus {
        context.getSystemService(NotificationManager::class.java)?.notificationChannels?.let { channels ->
            ChannelCounts(channels.size, channels.count { it.importance == NotificationManager.IMPORTANCE_NONE })
        }
    },
    exactAlarms = readStatus {
        val alarms = context.getSystemService(AlarmManager::class.java)
        if (Build.VERSION.SDK_INT >= 31) alarms?.canScheduleExactAlarms() else alarms?.let { true }
    },
    optimized = readStatus {
        context.getSystemService(PowerManager::class.java)?.isIgnoringBatteryOptimizations(context.packageName)?.not()
    },
)

internal fun copyDiagnostics(context: Context, report: String): Boolean = readStatus {
    val clipboard = context.getSystemService(ClipboardManager::class.java) ?: return@readStatus false
    clipboard.setPrimaryClip(ClipData.newPlainText("Prep Buddy diagnostics", report))
    true
} == true
