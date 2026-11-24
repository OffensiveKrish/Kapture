package com.creditcardmanager.app.domain.util

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import java.time.LocalTime
import java.util.Calendar

/**
 * Centralized, reusable dynamic time-based greeting engine.
 *
 * Provides smart greetings based on device local time according to the defined ranges:
 * - 12:00 AM – 3:59 AM  -> "Burning the midnight oil?"
 * - 4:00 AM  – 5:59 AM  -> "Good early morning,"
 * - 6:00 AM  – 8:59 AM  -> "Good morning,"
 * - 9:00 AM  – 11:59 AM -> "Have a great morning,"
 * - 12:00 PM – 1:59 PM  -> "Good afternoon,"
 * - 2:00 PM  – 4:59 PM  -> "Hope your afternoon is going well,"
 * - 5:00 PM  – 6:59 PM  -> "Good evening,"
 * - 7:00 PM  – 8:59 PM  -> "Hope you're having a lovely evening,"
 * - 9:00 PM  – 11:59 PM -> "Winding down for the day?"
 */
object GreetingProvider {

    const val GREETING_MIDNIGHT = "Burning the midnight oil?"
    const val GREETING_EARLY_MORNING = "Good early morning,"
    const val GREETING_MORNING = "Good morning,"
    const val GREETING_LATE_MORNING = "Have a great morning,"
    const val GREETING_EARLY_AFTERNOON = "Good afternoon,"
    const val GREETING_LATE_AFTERNOON = "Hope your afternoon is going well,"
    const val GREETING_EARLY_EVENING = "Good evening,"
    const val GREETING_LATE_EVENING = "Hope you're having a lovely evening,"
    const val GREETING_NIGHT = "Winding down for the day?"

    // Mutually exclusive boundary hours: 0, 4, 6, 9, 12, 14, 17, 19, 21
    val BOUNDARY_HOURS = listOf(0, 4, 6, 9, 12, 14, 17, 19, 21)

    /**
     * Resolves greeting from hour of day (0..23) and minute (0..59).
     */
    fun getGreeting(hour: Int, minute: Int = 0): String {
        val normalizedHour = ((hour % 24) + 24) % 24
        return when (normalizedHour) {
            in 0..3 -> GREETING_MIDNIGHT
            in 4..5 -> GREETING_EARLY_MORNING
            in 6..8 -> GREETING_MORNING
            in 9..11 -> GREETING_LATE_MORNING
            in 12..13 -> GREETING_EARLY_AFTERNOON
            in 14..16 -> GREETING_LATE_AFTERNOON
            in 17..18 -> GREETING_EARLY_EVENING
            in 19..20 -> GREETING_LATE_EVENING
            in 21..23 -> GREETING_NIGHT
            else -> GREETING_MORNING
        }
    }

    /**
     * Resolves greeting from a LocalTime object.
     */
    fun getGreeting(localTime: LocalTime): String {
        return getGreeting(localTime.hour, localTime.minute)
    }

    /**
     * Resolves greeting from a Calendar instance.
     */
    fun getGreeting(calendar: Calendar): String {
        return getGreeting(calendar.get(Calendar.HOUR_OF_DAY), calendar.get(Calendar.MINUTE))
    }

    /**
     * Resolves greeting using current device-local time.
     */
    fun getCurrentGreeting(): String {
        return getGreeting(Calendar.getInstance())
    }

    /**
     * Calculates the milliseconds until the next greeting boundary hour.
     * Guaranteed to return at least 1,000ms.
     */
    fun getMillisUntilNextBoundary(nowCal: Calendar = Calendar.getInstance()): Long {
        val currentHour = nowCal.get(Calendar.HOUR_OF_DAY)
        val nextBoundaryHour = BOUNDARY_HOURS.firstOrNull { it > currentHour }

        val targetCal = (nowCal.clone() as Calendar).apply {
            if (nextBoundaryHour != null) {
                set(Calendar.HOUR_OF_DAY, nextBoundaryHour)
            } else {
                add(Calendar.DAY_OF_YEAR, 1)
                set(Calendar.HOUR_OF_DAY, 0)
            }
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }

        val diff = targetCal.timeInMillis - nowCal.timeInMillis
        return (diff + 500L).coerceAtLeast(1000L)
    }

    /**
     * Composable helper that produces a reactive greeting string.
     * Automatically handles:
     * - Refreshing when component opens
     * - Refreshing when application returns to foreground (ON_RESUME)
     * - Triggering when a greeting boundary is crossed while app is open
     * - Reacting to device-level time, date, or timezone changes (Intent.ACTION_TIME_CHANGED, TIMEZONE_CHANGED)
     * - Clean disposal of coroutines and receivers
     */
    @Composable
    fun rememberDynamicGreeting(): String {
        val context = LocalContext.current
        val lifecycleOwner = LocalLifecycleOwner.current

        var greeting by remember { mutableStateOf(getCurrentGreeting()) }

        // 1. Observe lifecycle ON_RESUME to refresh on return to foreground
        DisposableEffect(lifecycleOwner) {
            val observer = LifecycleEventObserver { _, event ->
                if (event == Lifecycle.Event.ON_RESUME) {
                    greeting = getCurrentGreeting()
                }
            }
            lifecycleOwner.lifecycle.addObserver(observer)
            onDispose {
                lifecycleOwner.lifecycle.removeObserver(observer)
            }
        }

        // 2. Register broadcast receiver for OS time & timezone changes and minute ticks
        DisposableEffect(context) {
            val filter = IntentFilter().apply {
                addAction(Intent.ACTION_TIME_TICK)
                addAction(Intent.ACTION_TIME_CHANGED)
                addAction(Intent.ACTION_TIMEZONE_CHANGED)
            }
            val receiver = object : BroadcastReceiver() {
                override fun onReceive(ctx: Context?, intent: Intent?) {
                    greeting = getCurrentGreeting()
                }
            }
            context.registerReceiver(receiver, filter)
            onDispose {
                try {
                    context.unregisterReceiver(receiver)
                } catch (_: Exception) { }
            }
        }

        // 3. Coroutine timer targeted at the exact next boundary hour
        LaunchedEffect(Unit) {
            while (isActive) {
                val delayMillis = getMillisUntilNextBoundary()
                delay(delayMillis)
                greeting = getCurrentGreeting()
            }
        }

        return greeting
    }
}
