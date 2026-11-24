package com.creditcardmanager.app.data.backup

import android.content.Context
import com.google.android.gms.auth.GoogleAuthUtil
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.BufferedReader
import java.io.ByteArrayOutputStream
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Metadata representation of a cloud backup snapshot stored in Google Drive AppData folder.
 */
data class DriveBackupFile(
    val fileId: String,
    val name: String,
    val sizeBytes: Long,
    val modifiedTimeEpochMillis: Long,
    val description: String?,
    val isEncrypted: Boolean = true
)

/**
 * Direct HTTPS client for Google Drive v3 REST API targeting the hidden AppDataFolder.
 * Operates with least-privilege scope: 'https://www.googleapis.com/auth/drive.appdata'.
 * Files stored here are isolated to this application and cannot be accessed by other Drive apps or seen in Drive web UI.
 */
class GoogleDriveClient(private val context: Context) {

    companion object {
        private const val DRIVE_API_BASE = "https://www.googleapis.com/drive/v3"
        private const val DRIVE_UPLOAD_BASE = "https://www.googleapis.com/upload/drive/v3"
        const val DRIVE_APPDATA_SCOPE = "oauth2:https://www.googleapis.com/auth/drive.appdata"
        private const val MAX_VERSION_HISTORY = 5
    }

    /**
     * Retrieves an OAuth2 access token for the given Google Account email.
     */
    suspend fun getAccessToken(accountEmail: String): String = withContext(Dispatchers.IO) {
        try {
            GoogleAuthUtil.getToken(context, accountEmail, DRIVE_APPDATA_SCOPE)
        } catch (e: Exception) {
            throw SecurityException("Failed to acquire Google Drive authorization token: ${e.message}", e)
        }
    }

    /**
     * Lists existing backup files stored inside the user's Google Drive AppData folder.
     */
    suspend fun listBackups(accountEmail: String): List<DriveBackupFile> = withContext(Dispatchers.IO) {
        val token = getAccessToken(accountEmail)
        val query = "spaces=appDataFolder&fields=files(id,name,size,modifiedTime,description)&orderBy=createdTime desc"
        val url = URL("$DRIVE_API_BASE/files?$query")

        val conn = (url.openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            setRequestProperty("Authorization", "Bearer $token")
            setRequestProperty("Accept", "application/json")
            connectTimeout = 10000
            readTimeout = 10000
        }

        val responseCode = conn.responseCode
        if (responseCode == HttpURLConnection.HTTP_OK) {
            val responseText = BufferedReader(InputStreamReader(conn.inputStream)).use { it.readText() }
            val root = JSONObject(responseText)
            val filesArray = root.optJSONArray("files") ?: return@withContext emptyList()

            val results = mutableListOf<DriveBackupFile>()
            val isoDateFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.US)

            for (i in 0 until filesArray.length()) {
                val obj = filesArray.getJSONObject(i)
                val modifiedStr = obj.optString("modifiedTime", "")
                val modifiedMillis = try {
                    isoDateFormat.parse(modifiedStr)?.time ?: System.currentTimeMillis()
                } catch (_: Exception) {
                    System.currentTimeMillis()
                }

                results.add(
                    DriveBackupFile(
                        fileId = obj.getString("id"),
                        name = obj.getString("name"),
                        sizeBytes = obj.optLong("size", 0L),
                        modifiedTimeEpochMillis = modifiedMillis,
                        description = if (obj.has("description") && !obj.isNull("description")) obj.getString("description") else null,
                        isEncrypted = true
                    )
                )
            }
            results
        } else if (responseCode == HttpURLConnection.HTTP_UNAUTHORIZED) {
            GoogleAuthUtil.clearToken(context, token)
            throw SecurityException("Google Account authorization expired. Please sign in again.")
        } else {
            val err = BufferedReader(InputStreamReader(conn.errorStream ?: conn.inputStream)).use { it.readText() }
            throw IllegalStateException("Google Drive API error ($responseCode): $err")
        }
    }

    /**
     * Uploads an AES-256-GCM encrypted backup payload to Google Drive AppData folder.
     */
    suspend fun uploadBackup(
        accountEmail: String,
        encryptedBytes: ByteArray,
        fileName: String,
        description: String
    ): DriveBackupFile = withContext(Dispatchers.IO) {
        val token = getAccessToken(accountEmail)
        val boundary = "==CCM_BOUNDARY_${System.currentTimeMillis()}=="

        val metadataJson = JSONObject().apply {
            put("name", fileName)
            put("parents", org.json.JSONArray().put("appDataFolder"))
            put("description", description)
            put("mimeType", "application/octet-stream")
        }

        val url = URL("$DRIVE_UPLOAD_BASE/files?uploadType=multipart")
        val conn = (url.openConnection() as HttpURLConnection).apply {
            requestMethod = "POST"
            setRequestProperty("Authorization", "Bearer $token")
            setRequestProperty("Content-Type", "multipart/related; boundary=$boundary")
            setRequestProperty("Accept", "application/json")
            doOutput = true
            connectTimeout = 15000
            readTimeout = 25000
        }

        val os = conn.outputStream
        val lineEnd = "\r\n"

        // Part 1: Metadata JSON
        os.write(("--$boundary$lineEnd").toByteArray(Charsets.UTF_8))
        os.write(("Content-Type: application/json; charset=UTF-8$lineEnd$lineEnd").toByteArray(Charsets.UTF_8))
        os.write(metadataJson.toString().toByteArray(Charsets.UTF_8))
        os.write(lineEnd.toByteArray(Charsets.UTF_8))

        // Part 2: Encrypted Binary Payload
        os.write(("--$boundary$lineEnd").toByteArray(Charsets.UTF_8))
        os.write(("Content-Type: application/octet-stream$lineEnd$lineEnd").toByteArray(Charsets.UTF_8))
        os.write(encryptedBytes)
        os.write(lineEnd.toByteArray(Charsets.UTF_8))

        // End boundary
        os.write(("--$boundary--$lineEnd").toByteArray(Charsets.UTF_8))
        os.flush()

        val responseCode = conn.responseCode
        if (responseCode == HttpURLConnection.HTTP_OK || responseCode == HttpURLConnection.HTTP_CREATED) {
            val responseText = BufferedReader(InputStreamReader(conn.inputStream)).use { it.readText() }
            val resObj = JSONObject(responseText)

            val createdFile = DriveBackupFile(
                fileId = resObj.getString("id"),
                name = resObj.getString("name"),
                sizeBytes = encryptedBytes.size.toLong(),
                modifiedTimeEpochMillis = System.currentTimeMillis(),
                description = description,
                isEncrypted = true
            )

            // Automatically prune older versions beyond retention limit
            try {
                pruneOldVersions(accountEmail)
            } catch (_: Exception) {}

            createdFile
        } else {
            val err = BufferedReader(InputStreamReader(conn.errorStream ?: conn.inputStream)).use { it.readText() }
            throw IllegalStateException("Google Drive upload failed ($responseCode): $err")
        }
    }

    /**
     * Downloads an encrypted backup file from Google Drive AppData folder.
     */
    suspend fun downloadBackup(accountEmail: String, fileId: String): ByteArray = withContext(Dispatchers.IO) {
        val token = getAccessToken(accountEmail)
        val url = URL("$DRIVE_API_BASE/files/$fileId?alt=media")

        val conn = (url.openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            setRequestProperty("Authorization", "Bearer $token")
            connectTimeout = 15000
            readTimeout = 25000
        }

        val responseCode = conn.responseCode
        if (responseCode == HttpURLConnection.HTTP_OK) {
            val bos = ByteArrayOutputStream()
            conn.inputStream.use { input ->
                input.copyTo(bos)
            }
            bos.toByteArray()
        } else {
            val err = BufferedReader(InputStreamReader(conn.errorStream ?: conn.inputStream)).use { it.readText() }
            throw IllegalStateException("Failed to download backup from Google Drive ($responseCode): $err")
        }
    }

    /**
     * Deletes a specific backup snapshot by file ID.
     */
    suspend fun deleteBackup(accountEmail: String, fileId: String) = withContext(Dispatchers.IO) {
        val token = getAccessToken(accountEmail)
        val url = URL("$DRIVE_API_BASE/files/$fileId")

        val conn = (url.openConnection() as HttpURLConnection).apply {
            requestMethod = "DELETE"
            setRequestProperty("Authorization", "Bearer $token")
            connectTimeout = 10000
            readTimeout = 10000
        }

        val responseCode = conn.responseCode
        if (responseCode != HttpURLConnection.HTTP_NO_CONTENT && responseCode != HttpURLConnection.HTTP_OK) {
            val err = BufferedReader(InputStreamReader(conn.errorStream ?: conn.inputStream)).use { it.readText() }
            throw IllegalStateException("Failed to delete file from Drive ($responseCode): $err")
        }
    }

    /**
     * Enforces version history limits by pruning snapshots beyond MAX_VERSION_HISTORY (keeps 5 most recent).
     */
    private suspend fun pruneOldVersions(accountEmail: String) {
        val files = listBackups(accountEmail)
        if (files.size > MAX_VERSION_HISTORY) {
            val sorted = files.sortedByDescending { it.modifiedTimeEpochMillis }
            val toDelete = sorted.drop(MAX_VERSION_HISTORY)
            for (f in toDelete) {
                try {
                    deleteBackup(accountEmail, f.fileId)
                } catch (_: Exception) {}
            }
        }
    }
}
