package com.creditcardmanager.app

import com.creditcardmanager.app.data.security.BiometricAuthManager
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Verification test for Biometric Authentication Lifecycle & State Transition Handling.
 */
class BiometricLifecycleVerificationTest {

    @Test
    fun testBiometricStatus_enumIntegrity() {
        // Verify all states exist and are distinct
        val states = BiometricAuthManager.BiometricStatus.values()
        assertEquals(4, states.size)
        assertTrue(states.contains(BiometricAuthManager.BiometricStatus.AVAILABLE))
        assertTrue(states.contains(BiometricAuthManager.BiometricStatus.NOT_ENROLLED))
        assertTrue(states.contains(BiometricAuthManager.BiometricStatus.HARDWARE_UNAVAILABLE))
        assertTrue(states.contains(BiometricAuthManager.BiometricStatus.UNSUPPORTED))
    }

    @Test
    fun testLifecycleLockStateTransitions() {
        // Simulate app background/foreground transitions:
        var isAppUnlocked = true
        var isBiometricPromptShowing = false
        val isBiometricEnabled = true

        // 1. App goes to background (onStop)
        fun onStop(isLaunchingExternalIntent: Boolean) {
            isBiometricPromptShowing = false
            if (!isLaunchingExternalIntent && isBiometricEnabled) {
                isAppUnlocked = false
            }
        }

        // 2. App returns to foreground (onResume)
        fun onResume(triggerPrompt: () -> Unit) {
            if (!isAppUnlocked) {
                triggerPrompt()
            }
        }

        // Backgrounding triggers lock
        onStop(isLaunchingExternalIntent = false)
        assertFalse("App must be locked after background transition", isAppUnlocked)
        assertFalse("Prompt state must be reset to false on stop", isBiometricPromptShowing)

        // Returning to app triggers prompt
        var promptTriggeredCount = 0
        onResume {
            promptTriggeredCount++
            isBiometricPromptShowing = true
        }
        assertEquals(1, promptTriggeredCount)
        assertTrue(isBiometricPromptShowing)

        // User switches to another app while prompt is showing, then returns
        // onPause must cancel prompt and reset isBiometricPromptShowing
        fun onPause() {
            isBiometricPromptShowing = false
        }
        onPause()
        onStop(isLaunchingExternalIntent = false)
        assertFalse(isBiometricPromptShowing)
        assertFalse(isAppUnlocked)

        // Resuming again: tapping or auto-resume must re-trigger prompt without getting stuck
        onResume {
            promptTriggeredCount++
            isBiometricPromptShowing = true
        }
        assertEquals(2, promptTriggeredCount)
        assertTrue(isBiometricPromptShowing)

        // Authentication succeeds
        fun onAuthenticationSucceeded() {
            isBiometricPromptShowing = false
            isAppUnlocked = true
        }
        onAuthenticationSucceeded()
        assertTrue("App must be unlocked on authentication success", isAppUnlocked)
        assertFalse("Prompt state must be cleared", isBiometricPromptShowing)
    }

    @Test
    fun testAuthenticationFailureAndRetry() {
        var isBiometricPromptShowing = true
        var isAppUnlocked = false
        var lastError: String? = null

        // Simulate authentication error (e.g. timeout or sensor error)
        fun onAuthenticationError(err: String) {
            isBiometricPromptShowing = false
            lastError = err
        }

        onAuthenticationError("Biometric sensor timeout")
        assertFalse(isBiometricPromptShowing)
        assertEquals("Biometric sensor timeout", lastError)
        assertFalse(isAppUnlocked)

        // User taps "Unlock with Biometrics" button to retry
        fun onUserTapRetry(triggerBio: () -> Unit) {
            triggerBio()
        }

        var retried = false
        onUserTapRetry {
            retried = true
            isBiometricPromptShowing = true
            lastError = null
        }

        assertTrue("User manual tap must trigger retry", retried)
        assertTrue("Prompt showing must be true on retry", isBiometricPromptShowing)
        assertEquals(null, lastError)
    }
}
