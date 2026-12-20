package com.prepbuddy.app.platform

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import androidx.core.content.ContextCompat
import java.time.Clock
import java.time.ZoneId
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.distinctUntilChanged

// Re-read the zone after a time change and each time the screen becomes active.
internal fun localDays(context: Context, clock: Clock, distinct: Boolean = true) = callbackFlow {
    fun refresh() { trySend(clock.instant().atZone(ZoneId.systemDefault()).toLocalDate()) }
    val receiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) = refresh()
    }
    val filter = IntentFilter().apply {
        addAction(Intent.ACTION_DATE_CHANGED)
        addAction(Intent.ACTION_TIME_CHANGED)
        addAction(Intent.ACTION_TIMEZONE_CHANGED)
    }
    ContextCompat.registerReceiver(context, receiver, filter, ContextCompat.RECEIVER_NOT_EXPORTED)
    refresh()
    awaitClose { context.unregisterReceiver(receiver) }
}.let { if (distinct) it.distinctUntilChanged() else it }
