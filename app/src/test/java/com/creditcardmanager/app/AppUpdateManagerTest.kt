package com.creditcardmanager.app

import com.creditcardmanager.app.data.update.AppUpdateManager
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AppUpdateManagerTest {

    @Test
    fun testVersionComparison_newerVersions() {
        // Minor version bump
        assertTrue(AppUpdateManager.isVersionNewer("2.1.1", "2.1.0"))
        assertTrue(AppUpdateManager.isVersionNewer("2.2.0", "2.1.0"))
        
        // Major version bump
        assertTrue(AppUpdateManager.isVersionNewer("3.0.0", "2.1.0"))
        assertTrue(AppUpdateManager.isVersionNewer("10.0.0", "2.9.9"))
        
        // Patch version bump with differing digit lengths
        assertTrue(AppUpdateManager.isVersionNewer("2.1.10", "2.1.2"))
        assertTrue(AppUpdateManager.isVersionNewer("2.10.0", "2.9.0"))
        
        // Prefixed with 'v' or 'V'
        assertTrue(AppUpdateManager.isVersionNewer("v2.1.1", "2.1.0"))
        assertTrue(AppUpdateManager.isVersionNewer("V2.2.0", "v2.1.0"))
        assertTrue(AppUpdateManager.isVersionNewer("2.1.1", "v2.1.0"))
        
        // Different number of segments
        assertTrue(AppUpdateManager.isVersionNewer("2.1.0.1", "2.1.0"))
        assertTrue(AppUpdateManager.isVersionNewer("2.2", "2.1.9"))
    }

    @Test
    fun testVersionComparison_olderOrEqualVersions() {
        // Exact same versions
        assertFalse(AppUpdateManager.isVersionNewer("2.1.0", "2.1.0"))
        assertFalse(AppUpdateManager.isVersionNewer("v2.1.0", "2.1.0"))
        assertFalse(AppUpdateManager.isVersionNewer("2.1.0", "v2.1.0"))
        assertFalse(AppUpdateManager.isVersionNewer("v2.1.0", "v2.1.0"))

        // Older versions
        assertFalse(AppUpdateManager.isVersionNewer("2.0.9", "2.1.0"))
        assertFalse(AppUpdateManager.isVersionNewer("1.9.9", "2.1.0"))
        assertFalse(AppUpdateManager.isVersionNewer("2.1.0", "2.1.1"))
        assertFalse(AppUpdateManager.isVersionNewer("2.0.0", "3.0.0"))

        // Blank or invalid
        assertFalse(AppUpdateManager.isVersionNewer("", "2.1.0"))
        assertFalse(AppUpdateManager.isVersionNewer("2.1.0", ""))
        assertFalse(AppUpdateManager.isVersionNewer("", ""))
    }

    @Test
    fun testConstants() {
        assertEquals("https://github.com/OffensiveKrish/Kapture", AppUpdateManager.GITHUB_REPO_URL)
        assertEquals("https://github.com/OffensiveKrish/Kapture/releases", AppUpdateManager.GITHUB_RELEASES_URL)
        assertEquals("https://api.github.com/repos/OffensiveKrish/Kapture/releases/latest", AppUpdateManager.GITHUB_API_LATEST_RELEASE)
    }
}
