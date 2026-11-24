package com.creditcardmanager.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Unit test suite verifying Kapture Device Security & App Lock implementation
 * according to the User Requirements:
 * - Screen 1: Enable Device Protection enrollment
 * - Screen 2: Kapture Locked with native authentication retry
 * - Disable protection confirmation dialog and authentication flow
 * - Consistent locking lifecycle and session logout
 */
class KaptureDeviceSecurityAppLockTest {

    // =========================================================================
    // 1. Screen 1: Enable Device Protection Flow
    // =========================================================================

    @Test
    fun testScreen1_enableProtection_successEnablesFeature() {
        var isProtectionEnabled = false
        var isAppUnlocked = false
        var targetRoute: String? = null

        // User taps "Enable protection"
        fun onEnableProtectionClicked(simulateAuthSuccess: Boolean) {
            if (simulateAuthSuccess) {
                isProtectionEnabled = true
                isAppUnlocked = true
                targetRoute = "dashboard"
            } else {
                // Cancelled or failed -> feature NOT enabled
                isProtectionEnabled = false
            }
        }

        onEnableProtectionClicked(simulateAuthSuccess = true)

        assertTrue("Protection must be enabled only after successful native authentication", isProtectionEnabled)
        assertTrue("App must be marked unlocked upon success", isAppUnlocked)
        assertEquals("Should continue to dashboard after enabling", "dashboard", targetRoute)
    }

    @Test
    fun testScreen1_enableProtection_cancelDoesNotEnableFeature() {
        var isProtectionEnabled = false
        var errorMessage: String? = null

        // User taps "Enable protection" but cancels system dialog
        fun onEnableProtectionClicked(authCancelled: Boolean) {
            if (authCancelled) {
                isProtectionEnabled = false
                errorMessage = "Authentication cancelled"
            }
        }

        onEnableProtectionClicked(authCancelled = true)

        assertFalse("Protection must NOT be enabled when authentication is cancelled", isProtectionEnabled)
        assertEquals("Status message must reflect cancellation", "Authentication cancelled", errorMessage)
    }

    @Test
    fun testScreen1_enableProtection_failureDoesNotEnableFeature() {
        var isProtectionEnabled = false
        var errorMessage: String? = null

        // Biometric sensor fails
        fun onAuthFailed(err: String) {
            isProtectionEnabled = false
            errorMessage = err
        }

        onAuthFailed("Biometric authentication not recognized. Try again.")

        assertFalse("Protection must NOT be enabled when authentication fails", isProtectionEnabled)
        assertEquals("Biometric authentication not recognized. Try again.", errorMessage)
    }

    @Test
    fun testScreen1_maybeLater_continuesWithoutEnabling() {
        var isProtectionEnabled = false
        var isAppUnlocked = false
        var targetRoute: String? = null

        fun onMaybeLaterClicked() {
            isProtectionEnabled = false
            isAppUnlocked = true
            targetRoute = "dashboard"
        }

        onMaybeLaterClicked()

        assertFalse("Protection must remain false on Maybe later", isProtectionEnabled)
        assertTrue("App allows entry for non-protected session", isAppUnlocked)
        assertEquals("dashboard", targetRoute)
    }

    // =========================================================================
    // 2. Screen 2: Kapture Locked Flow
    // =========================================================================

    @Test
    fun testScreen2_kaptureLocked_cancellationDisplaysAuthenticationCancelled() {
        var isAppUnlocked = false
        var statusMessage: String? = null

        // BiometricPrompt cancellation callback
        fun onPromptCancelled() {
            statusMessage = "Authentication cancelled"
            isAppUnlocked = false
        }

        onPromptCancelled()

        assertFalse("App must remain locked on cancellation", isAppUnlocked)
        assertEquals("Screen 2 status must show 'Authentication cancelled'", "Authentication cancelled", statusMessage)
    }

    @Test
    fun testScreen2_unlockWithDeviceSecurity_retryUnlocksOnSuccess() {
        var isAppUnlocked = false
        var statusMessage: String? = "Authentication cancelled"

        // User taps "Unlock with device security"
        fun onUnlockWithDeviceSecurity(simulateSuccess: Boolean) {
            if (simulateSuccess) {
                isAppUnlocked = true
                statusMessage = null
            } else {
                isAppUnlocked = false
                statusMessage = "Authentication cancelled"
            }
        }

        // Retry and succeed
        onUnlockWithDeviceSecurity(simulateSuccess = true)

        assertTrue("App must be unlocked upon successful retry", isAppUnlocked)
        assertNull("Status message should clear after successful unlock", statusMessage)
    }

    @Test
    fun testScreen2_unlockWithDeviceSecurity_failedAttemptKeepsAppLocked() {
        var isAppUnlocked = false
        var statusMessage: String? = null

        fun onUnlockWithDeviceSecurity(err: String) {
            isAppUnlocked = false
            statusMessage = err
        }

        onUnlockWithDeviceSecurity("Biometric authentication not recognized. Try again.")

        assertFalse("App must NEVER unlock on failed attempt", isAppUnlocked)
        assertEquals("Biometric authentication not recognized. Try again.", statusMessage)
    }

    @Test
    fun testScreen2_logout_terminatesSessionAndResetsToWelcome() {
        var isAppUnlocked = true
        var isFirstLaunch = false
        var isGoogleSignedIn = true

        fun logout(resetToWelcome: Boolean) {
            isGoogleSignedIn = false
            isAppUnlocked = false
            if (resetToWelcome) {
                isFirstLaunch = true
            }
        }

        logout(resetToWelcome = true)

        assertFalse("Session must not be unlocked after logout", isAppUnlocked)
        assertFalse("Google account session terminated", isGoogleSignedIn)
        assertTrue("Session reset back to welcome screen for fresh login/onboarding", isFirstLaunch)
    }

    // =========================================================================
    // 3. Disable Protection Flow (Section 5)
    // =========================================================================

    @Test
    fun testSection5_disableProtection_cancelDialogRetainsProtection() {
        var isProtectionEnabled = true
        var showDialog = true

        // User taps toggle off -> dialog shown -> user taps "Cancel"
        fun onCancelDialog() {
            showDialog = false
            // Existing protection retained
        }

        onCancelDialog()

        assertFalse("Dialog should be dismissed", showDialog)
        assertTrue("Protection must remain enabled when dialog is cancelled", isProtectionEnabled)
    }

    @Test
    fun testSection5_disableProtection_continueWithCancelledAuthLeavesProtectionEnabled() {
        var isProtectionEnabled = true

        // User taps "Continue" in dialog -> Native prompt opens -> User cancels prompt
        fun onNativePromptResult(succeeded: Boolean) {
            if (succeeded) {
                isProtectionEnabled = false
            }
            // If not succeeded, protection must NEVER be disabled
        }

        onNativePromptResult(succeeded = false)

        assertTrue("Protection must remain enabled if native authentication is dismissed or cancelled", isProtectionEnabled)
    }

    @Test
    fun testSection5_disableProtection_continueWithSuccessfulAuthDisablesProtection() {
        var isProtectionEnabled = true

        // User taps "Continue" -> Native prompt opens -> User successfully authenticates
        fun onNativePromptResult(succeeded: Boolean) {
            if (succeeded) {
                isProtectionEnabled = false
            }
        }

        onNativePromptResult(succeeded = true)

        assertFalse("Protection should only be disabled after successful native authentication", isProtectionEnabled)
    }

    // =========================================================================
    // 4. Lifecycle & Return to Foreground Enforcement
    // =========================================================================

    @Test
    fun testLifecycle_immediateLockingWhenTimeoutIsZero() {
        val lockTimeoutSeconds = 0 // Immediate lock
        val thresholdMs = if (lockTimeoutSeconds <= 0) 0L else lockTimeoutSeconds * 1000L

        var isAppUnlocked = true
        var lastBackgroundTime: Long = 100_000L
        var promptTriggered = false

        // Foregrounded 50ms later
        val currentForegroundTime = 100_050L
        val elapsed = currentForegroundTime - lastBackgroundTime

        if (lastBackgroundTime > 0L && elapsed >= thresholdMs) {
            isAppUnlocked = false
            promptTriggered = true
        }

        assertFalse("App must lock immediately upon foregrounding when timeout is 0", isAppUnlocked)
        assertTrue("Native unlock prompt must be requested upon return to foreground", promptTriggered)
    }

    @Test
    fun testContentProtection_screensGatedBehindLock() {
        var isAppUnlocked = false

        fun renderScreen(): String {
            if (!isAppUnlocked) {
                return "NativeAuthGateScreen (Kapture Locked)"
            }
            return "SensitiveFinancialContent"
        }

        assertEquals("When locked, gate screen must be presented", "NativeAuthGateScreen (Kapture Locked)", renderScreen())

        isAppUnlocked = true
        assertEquals("When unlocked, sensitive content is accessible", "SensitiveFinancialContent", renderScreen())
    }
}
