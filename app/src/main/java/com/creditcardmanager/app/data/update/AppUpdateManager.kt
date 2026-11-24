package com.creditcardmanager.app.data.update

import android.content.Context
import com.creditcardmanager.app.BuildConfig
import com.creditcardmanager.app.data.local.CreditCardDatabase
import com.creditcardmanager.app.data.local.entity.AppNotificationEntity
import com.creditcardmanager.app.data.notification.NotificationHelper
import com.creditcardmanager.app.domain.model.NotificationActionType
import com.creditcardmanager.app.domain.model.NotificationCategory
import com.creditcardmanager.app.domain.model.NotificationSeverity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL
import java.util.UUID

data class AppReleaseInfo(
    val tagName: String,
    val versionName: String,
    val releaseTitle: String,
    val releaseNotes: String,
    val htmlUrl: String,
    val apkDownloadUrl: String?,
    val publishedAt: String?,
    val isUpdateAvailable: Boolean
)

object AppUpdateManager {
    const val GITHUB_REPO_URL = "https://github.com/OffensiveKrish/Kapture"
    const val GITHUB_RELEASES_URL = "https://github.com/OffensiveKrish/Kapture/releases"
    const val GITHUB_API_LATEST_RELEASE =
        "https://api.github.com/repos/OffensiveKrish/Kapture/releases/latest"

    suspend fun checkLatestRelease(
        context: Context,
        notifyIfAvailable: Boolean = true
    ): Result<AppReleaseInfo> = withContext(Dispatchers.IO) {
        try {
            val url = URL(GITHUB_API_LATEST_RELEASE)
            val connection = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 15000
                readTimeout = 15000
                setRequestProperty("Accept", "application/vnd.github.v3+json")
                setRequestProperty("User-Agent", "Kapture-Android-App")
            }

            val responseCode = connection.responseCode
            if (responseCode !in 200..299) {
                return@withContext Result.failure(
                    Exception("Failed to check for updates: HTTP $responseCode")
                )
            }

            val reader = BufferedReader(InputStreamReader(connection.inputStream))
            val response = reader.use { it.readText() }
            connection.disconnect()

            val json = JSONObject(response)
            val tagName = json.optString("tag_name", "").trim()
            val releaseTitle = json.optString("name", "New Update")
            val releaseNotes = json.optString("body", "")
            val htmlUrl = json.optString("html_url", GITHUB_RELEASES_URL)
            val publishedAt = json.optString("published_at", null)

            // Look for APK in assets
            var apkUrl: String? = null
            val assetsArray = json.optJSONArray("assets")
            if (assetsArray != null) {
                for (i in 0 until assetsArray.length()) {
                    val asset = assetsArray.getJSONObject(i)
                    val name = asset.optString("name", "")
                    if (name.endsWith(".apk", ignoreCase = true)) {
                        apkUrl = asset.optString("browser_download_url", null)
                        break
                    }
                }
            }

            val cleanTagName = tagName.removePrefix("v").removePrefix("V").trim()
            val currentVersion = BuildConfig.VERSION_NAME.removePrefix("v").removePrefix("V").trim()

            val isUpdateAvailable = isVersionNewer(remote = cleanTagName, local = currentVersion)

            val releaseInfo = AppReleaseInfo(
                tagName = tagName,
                versionName = cleanTagName,
                releaseTitle = releaseTitle,
                releaseNotes = releaseNotes,
                htmlUrl = htmlUrl,
                apkDownloadUrl = apkUrl,
                publishedAt = publishedAt,
                isUpdateAvailable = isUpdateAvailable
            )

            if (isUpdateAvailable && notifyIfAvailable) {
                // 1. Post System Status Bar Notification
                try {
                    val notificationHelper = NotificationHelper(context)
                    notificationHelper.showAppUpdateNotification(
                        versionName = cleanTagName,
                        releaseNotes = releaseNotes,
                        releaseUrl = htmlUrl,
                        downloadUrl = apkUrl
                    )
                } catch (_: Exception) {}

                // 2. Insert into In-App Notification Center
                try {
                    val db = CreditCardDatabase.getInstance(context)
                    val notifDao = db.appNotificationDao()
                    val dedupe = "app_update_${cleanTagName}"
                    val inAppNotif = AppNotificationEntity(
                        id = UUID.randomUUID().toString(),
                        dedupeKey = dedupe,
                        category = NotificationCategory.SYSTEM_SYNC.name,
                        severity = NotificationSeverity.INFO.name,
                        title = "🎉 Update Available: v$cleanTagName",
                        message = "Kapture v$cleanTagName is available with the latest improvements. Tap to download from GitHub.",
                        timestamp = System.currentTimeMillis(),
                        isRead = false,
                        isActionRequired = true,
                        cardId = null,
                        cardBankName = null,
                        cardNickname = null,
                        cardLastFour = null,
                        cardColorHex = null,
                        amountMinor = null,
                        currencyCode = "INR",
                        deadlineTimestamp = null,
                        actionType = NotificationActionType.NONE.name,
                        actionLabel = "View Release",
                        actionTargetRoute = "about",
                        statementId = null,
                        transactionId = null,
                        emiId = null,
                        isDismissed = false,
                        isSystemDelivered = true,
                        systemDeliveredAt = System.currentTimeMillis()
                    )
                    notifDao.insertOrUpdate(inAppNotif)
                } catch (_: Exception) {}
            }

            Result.success(releaseInfo)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Compares semantic versioning strings: returns true if remote > local.
     */
    fun isVersionNewer(remote: String, local: String): Boolean {
        if (remote.isBlank() || local.isBlank()) return false
        val cleanRemote = remote.removePrefix("v").removePrefix("V").trim()
        val cleanLocal = local.removePrefix("v").removePrefix("V").trim()

        val remoteParts = cleanRemote.split(".").mapNotNull { it.toIntOrNull() }
        val localParts = cleanLocal.split(".").mapNotNull { it.toIntOrNull() }

        val maxLen = maxOf(remoteParts.size, localParts.size)
        for (i in 0 until maxLen) {
            val r = remoteParts.getOrElse(i) { 0 }
            val l = localParts.getOrElse(i) { 0 }
            if (r > l) return true
            if (r < l) return false
        }
        return false
    }
}
