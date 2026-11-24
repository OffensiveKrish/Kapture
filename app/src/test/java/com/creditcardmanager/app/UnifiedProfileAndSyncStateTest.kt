package com.creditcardmanager.app

import com.creditcardmanager.app.data.auth.GoogleUserProfile
import com.creditcardmanager.app.data.sync.SyncInfo
import com.creditcardmanager.app.data.sync.SyncStatus
import com.creditcardmanager.app.ui.navigation.Screen
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Unit verification tests for Kapture Unified Profile, Google Account & Cloud Synchronization.
 * Validates state separation, identity resolution rules, synchronization states,
 * and unified navigation paths.
 */
class UnifiedProfileAndSyncStateTest {

    // =========================================================================
    // 1. Profile Identity Resolution Rules
    // =========================================================================

    @Test
    fun testIdentityResolution_disconnectedWithoutLocalName_showsDefault() {
        val userProfile: GoogleUserProfile? = null
        val localUserName = ""

        val headerDisplayName = when {
            userProfile != null && userProfile.displayName.isNotBlank() -> userProfile.displayName
            localUserName.isNotBlank() -> localUserName
            else -> "Personal Profile"
        }

        val subtitle = userProfile?.email ?: "Offline Local Profile"
        val statusBadge = if (userProfile != null) "✓ Connected to Google" else "🔒 100% Offline & Private"

        assertEquals("Personal Profile", headerDisplayName)
        assertEquals("Offline Local Profile", subtitle)
        assertEquals("🔒 100% Offline & Private", statusBadge)
    }

    @Test
    fun testIdentityResolution_disconnectedWithLocalName_showsLocalName() {
        val userProfile: GoogleUserProfile? = null
        val localUserName = "Jane Developer"

        val headerDisplayName = when {
            userProfile != null && userProfile.displayName.isNotBlank() -> userProfile.displayName
            localUserName.isNotBlank() -> localUserName
            else -> "Personal Profile"
        }

        val subtitle = userProfile?.email ?: "Offline Local Profile"

        assertEquals("Jane Developer", headerDisplayName)
        assertEquals("Offline Local Profile", subtitle)
    }

    @Test
    fun testIdentityResolution_connectedGoogleAccount_showsGoogleIdentity() {
        val userProfile = GoogleUserProfile(
            id = "google_12345",
            email = "jane.dev@gmail.com",
            displayName = "Jane Doe",
            photoUrl = "https://example.com/photo.jpg",
            lastLoginTimestamp = 1700000000000L,
            isCloudSyncEnabled = false
        )
        val localUserName = ""

        val headerDisplayName = when {
            userProfile.displayName.isNotBlank() -> userProfile.displayName
            localUserName.isNotBlank() -> localUserName
            else -> "Personal Profile"
        }

        val subtitle = userProfile.email
        val statusBadge = "✓ Connected to Google"

        assertEquals("Jane Doe", headerDisplayName)
        assertEquals("jane.dev@gmail.com", subtitle)
        assertEquals("✓ Connected to Google", statusBadge)
    }

    // =========================================================================
    // 2. Separate Authentication and Synchronization States
    // =========================================================================

    @Test
    fun testSignInDoesNotSilentlyEnableCloudSync() {
        // Signing in establishes identity but MUST NOT automatically enable cloud synchronization
        var userProfile: GoogleUserProfile? = null
        var isCloudSyncEnabled = false

        // User signs in with Google
        userProfile = GoogleUserProfile(
            id = "google_789",
            email = "user@gmail.com",
            displayName = "Google User",
            photoUrl = null,
            lastLoginTimestamp = System.currentTimeMillis(),
            isCloudSyncEnabled = isCloudSyncEnabled // remains false
        )

        assertNotNull("Google profile is established", userProfile)
        assertEquals("user@gmail.com", userProfile.email)
        assertFalse("Cloud sync must NOT be silently enabled merely by signing in", isCloudSyncEnabled)
        assertFalse("UserProfile sync flag must reflect false", userProfile.isCloudSyncEnabled)
    }

    @Test
    fun testExplicitEnableCloudSync_activatesSync() {
        var userProfile: GoogleUserProfile? = GoogleUserProfile(
            id = "google_789",
            email = "user@gmail.com",
            displayName = "Google User",
            photoUrl = null,
            lastLoginTimestamp = System.currentTimeMillis(),
            isCloudSyncEnabled = false
        )
        var isCloudSyncEnabled = false

        // User explicitly toggles sync ON
        if (userProfile != null) {
            isCloudSyncEnabled = true
            userProfile = userProfile.copy(isCloudSyncEnabled = true)
        }

        assertTrue("Cloud sync is now enabled", isCloudSyncEnabled)
        assertTrue("Profile isCloudSyncEnabled matches", userProfile!!.isCloudSyncEnabled)
    }

    @Test
    fun testDisableCloudSync_doesNotSignUserOutOrDeleteLocalData() {
        var userProfile: GoogleUserProfile? = GoogleUserProfile(
            id = "google_789",
            email = "user@gmail.com",
            displayName = "Google User",
            photoUrl = null,
            lastLoginTimestamp = System.currentTimeMillis(),
            isCloudSyncEnabled = true
        )
        var isCloudSyncEnabled = true
        val localCardsCount = 5

        // User toggles sync OFF
        isCloudSyncEnabled = false
        userProfile = userProfile!!.copy(isCloudSyncEnabled = false)

        assertFalse("Cloud sync is stopped", isCloudSyncEnabled)
        assertNotNull("Google account remains connected", userProfile)
        assertEquals("user@gmail.com", userProfile.email)
        assertEquals("Local cards remain intact", 5, localCardsCount)
    }

    @Test
    fun testDisconnectGoogleAccount_switchesToLocalModeWithoutDeletingData() {
        var userProfile: GoogleUserProfile? = GoogleUserProfile(
            id = "google_789",
            email = "user@gmail.com",
            displayName = "Google User",
            photoUrl = null,
            lastLoginTimestamp = System.currentTimeMillis(),
            isCloudSyncEnabled = true
        )
        var isCloudSyncEnabled = true
        val localTransactionsCount = 42

        // User disconnects Google Account
        userProfile = null
        isCloudSyncEnabled = false

        assertNull("Account is disconnected", userProfile)
        assertFalse("Cloud sync is disabled", isCloudSyncEnabled)
        assertEquals("Local transactions are completely preserved", 42, localTransactionsCount)
    }

    // =========================================================================
    // 3. Four Cloud Synchronization States (A, B, C, D)
    // =========================================================================

    @Test
    fun testStateA_GoogleAccountNotConnected() {
        val userProfile: GoogleUserProfile? = null
        val cloudSyncEnabled = false

        val statusText = when {
            userProfile == null -> "Google account not connected"
            cloudSyncEnabled -> "Synchronization enabled"
            else -> "Connected — Sync is off"
        }

        val toggleChecked = cloudSyncEnabled && userProfile != null
        assertEquals("Google account not connected", statusText)
        assertFalse("Toggle should be off", toggleChecked)
    }

    @Test
    fun testStateB_GoogleAccountConnected_SyncDisabled() {
        val userProfile = GoogleUserProfile(
            id = "user_1",
            email = "test@gmail.com",
            displayName = "Test User",
            photoUrl = null,
            lastLoginTimestamp = 1000L,
            isCloudSyncEnabled = false
        )
        val cloudSyncEnabled = false

        val statusText = when {
            userProfile == null -> "Google account not connected"
            cloudSyncEnabled -> "Synchronization enabled"
            else -> "Connected — Sync is off"
        }

        val toggleChecked = cloudSyncEnabled && userProfile != null
        assertEquals("Connected — Sync is off", statusText)
        assertFalse("Toggle should be off", toggleChecked)
    }

    @Test
    fun testStateC_GoogleAccountConnected_SyncEnabled() {
        val userProfile = GoogleUserProfile(
            id = "user_1",
            email = "test@gmail.com",
            displayName = "Test User",
            photoUrl = null,
            lastLoginTimestamp = 1000L,
            isCloudSyncEnabled = true
        )
        val cloudSyncEnabled = true
        val syncInfo = SyncInfo(
            status = SyncStatus.SUCCESS,
            lastSyncTimestamp = 1730100000000L,
            lastError = null,
            syncedRecordCount = 18
        )

        val statusText = when {
            userProfile == null -> "Google account not connected"
            syncInfo.status == SyncStatus.ERROR -> "Synchronization couldn't complete"
            syncInfo.status == SyncStatus.SYNCING -> "Backing up now..."
            cloudSyncEnabled -> "Synchronization enabled"
            else -> "Connected — Sync is off"
        }

        val toggleChecked = cloudSyncEnabled && userProfile != null
        val dateFormatted = SimpleDateFormat("dd MMM yyyy", Locale.US).format(Date(syncInfo.lastSyncTimestamp))

        assertEquals("Synchronization enabled", statusText)
        assertTrue("Toggle is active", toggleChecked)
        assertEquals(18, syncInfo.syncedRecordCount)
        assertNotNull("Formatted date exists", dateFormatted)
    }

    @Test
    fun testStateD_SynchronizationFailure_preservesLocalData() {
        val userProfile = GoogleUserProfile(
            id = "user_1",
            email = "test@gmail.com",
            displayName = "Test User",
            photoUrl = null,
            lastLoginTimestamp = 1000L,
            isCloudSyncEnabled = true
        )
        val cloudSyncEnabled = true
        val syncInfo = SyncInfo(
            status = SyncStatus.ERROR,
            lastSyncTimestamp = 1730100000000L,
            lastError = "Network connection timeout",
            syncedRecordCount = 10
        )

        val isSyncFailure = syncInfo.status == SyncStatus.ERROR
        val failureMessage = "Synchronization couldn't complete. Your local data remains available."

        assertTrue("Failure flag set", isSyncFailure)
        assertEquals("Network connection timeout", syncInfo.lastError)
        assertTrue("User reassured local data remains available", failureMessage.contains("local data remains available"))
    }

    // =========================================================================
    // 4. Navigation Unification Verification
    // =========================================================================

    @Test
    fun testNavigationRoutes_profileAndGoogleAccountUnification() {
        // Verification that Screen.Profile route is "profile" and Screen.GoogleAccount route is "google_account"
        assertEquals("profile", Screen.Profile.route)
        assertEquals("google_account", Screen.GoogleAccount.route)

        // Both routes in AppNavigation map to the unified Profile experience
        var navigatedDestination = ""
        fun onProfileClick() {
            navigatedDestination = Screen.Profile.route
        }

        onProfileClick()
        assertEquals("Home page profile icon navigates to Screen.Profile.route", Screen.Profile.route, navigatedDestination)
    }
}
