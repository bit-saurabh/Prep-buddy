package com.prepbuddy.app.platform

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings

internal enum class Link { NOTIFICATIONS, EXACT, POWER, DETAILS }

internal fun openSettings(context: Context, link: Link): Boolean {
    val uri = Uri.fromParts("package", context.packageName, null)
    val details = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, uri)
    val target = when (link) {
        Link.NOTIFICATIONS -> Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
            .putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
        Link.EXACT -> if (Build.VERSION.SDK_INT in 31..32)
            Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM, uri) else details
        Link.POWER -> Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS)
        Link.DETAILS -> details
    }
    for (intent in listOf(target, details).distinct()) {
        try {
            context.startActivity(intent)
            return true
        } catch (_: RuntimeException) {
            // OriginOS can omit a settings screen or block the deep link.
        }
    }
    return false
}
