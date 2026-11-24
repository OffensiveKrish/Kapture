package com.creditcardmanager.app.ui.util

import android.os.Build
import android.view.HapticFeedbackConstants
import android.view.View
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.hapticfeedback.HapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalView

/**
 * Global Haptic Feedback controller.
 * Executes tactile feedback only when the user's preference is enabled.
 */
object AppHapticFeedback {

    @Volatile
    var isHapticEnabled: Boolean = false

    fun performClick(view: View?) {
        if (!isHapticEnabled || view == null) return
        view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
    }

    fun performConfirm(view: View?) {
        if (!isHapticEnabled || view == null) return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            view.performHapticFeedback(HapticFeedbackConstants.CONFIRM)
        } else {
            view.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY)
        }
    }

    fun performHaptic(hapticFeedback: HapticFeedback?, type: HapticFeedbackType = HapticFeedbackType.LongPress) {
        if (!isHapticEnabled || hapticFeedback == null) return
        hapticFeedback.performHapticFeedback(type)
    }
}

/**
 * Composable helper returning a lambda to trigger haptic feedback respecting user settings.
 */
@Composable
fun rememberAppHapticFeedback(): (HapticFeedbackType) -> Unit {
    val haptic = LocalHapticFeedback.current
    return remember(haptic) {
        { type ->
            AppHapticFeedback.performHaptic(haptic, type)
        }
    }
}
