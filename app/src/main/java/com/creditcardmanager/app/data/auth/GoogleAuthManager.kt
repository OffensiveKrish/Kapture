package com.creditcardmanager.app.data.auth

import android.content.Context
import android.content.Intent
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInAccount
import com.google.android.gms.auth.api.signin.GoogleSignInClient
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.ApiException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.authDataStore by preferencesDataStore(name = "app_google_auth_prefs")

data class GoogleUserProfile(
    val id: String,
    val email: String,
    val displayName: String,
    val photoUrl: String?,
    val lastLoginTimestamp: Long,
    val isCloudSyncEnabled: Boolean = true,
    val isGmailSyncEnabled: Boolean = false
)

class GoogleAuthManager(private val context: Context) {

    companion object {
        const val SCOPE_DRIVE_APPDATA = "https://www.googleapis.com/auth/drive.appdata"
        const val SCOPE_GMAIL_READONLY = "https://www.googleapis.com/auth/gmail.readonly"

        private val KEY_IS_SIGNED_IN = booleanPreferencesKey("is_google_signed_in")
        private val KEY_ACCOUNT_ID = stringPreferencesKey("google_account_id")
        private val KEY_EMAIL = stringPreferencesKey("google_account_email")
        private val KEY_DISPLAY_NAME = stringPreferencesKey("google_display_name")
        private val KEY_PHOTO_URL = stringPreferencesKey("google_photo_url")
        private val KEY_LAST_LOGIN = longPreferencesKey("google_last_login_time")
        private val KEY_CLOUD_SYNC_ENABLED = booleanPreferencesKey("google_cloud_sync_enabled")
        private val KEY_LOCAL_ONLY_MODE = booleanPreferencesKey("local_only_mode_enabled")
        private val KEY_GMAIL_SYNC_ENABLED = booleanPreferencesKey("google_gmail_sync_enabled")
    }

    val userProfileFlow: Flow<GoogleUserProfile?> = context.authDataStore.data.map { prefs ->
        val isSignedIn = prefs[KEY_IS_SIGNED_IN] ?: false
        if (isSignedIn) {
            GoogleUserProfile(
                id = prefs[KEY_ACCOUNT_ID] ?: "",
                email = prefs[KEY_EMAIL] ?: "",
                displayName = prefs[KEY_DISPLAY_NAME] ?: "Google User",
                photoUrl = prefs[KEY_PHOTO_URL],
                lastLoginTimestamp = prefs[KEY_LAST_LOGIN] ?: System.currentTimeMillis(),
                isCloudSyncEnabled = prefs[KEY_CLOUD_SYNC_ENABLED] ?: false,
                isGmailSyncEnabled = prefs[KEY_GMAIL_SYNC_ENABLED] ?: false
            )
        } else {
            null
        }
    }

    val isLocalOnlyModeFlow: Flow<Boolean> = context.authDataStore.data.map { prefs ->
        prefs[KEY_LOCAL_ONLY_MODE] ?: true
    }

    val isCloudSyncEnabledFlow: Flow<Boolean> = context.authDataStore.data.map { prefs ->
        val signedIn = prefs[KEY_IS_SIGNED_IN] ?: false
        if (signedIn) {
            prefs[KEY_CLOUD_SYNC_ENABLED] ?: false
        } else {
            false
        }
    }

    val isGmailSyncEnabledFlow: Flow<Boolean> = context.authDataStore.data.map { prefs ->
        prefs[KEY_GMAIL_SYNC_ENABLED] ?: false
    }

    fun hasGmailScope(): Boolean {
        val account = GoogleSignIn.getLastSignedInAccount(context) ?: return false
        val gmailScope = com.google.android.gms.common.api.Scope(SCOPE_GMAIL_READONLY)
        return GoogleSignIn.hasPermissions(account, gmailScope)
    }

    fun hasDriveScope(): Boolean {
        val account = GoogleSignIn.getLastSignedInAccount(context) ?: return false
        val driveScope = com.google.android.gms.common.api.Scope(SCOPE_DRIVE_APPDATA)
        return GoogleSignIn.hasPermissions(account, driveScope)
    }

    fun getGoogleSignInClient(includeGmail: Boolean = false): GoogleSignInClient {
        val builder = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            .requestEmail()
            .requestProfile()
            .requestScopes(com.google.android.gms.common.api.Scope(SCOPE_DRIVE_APPDATA))

        if (includeGmail) {
            builder.requestScopes(com.google.android.gms.common.api.Scope(SCOPE_GMAIL_READONLY))
        }

        return GoogleSignIn.getClient(context, builder.build())
    }

    fun getSignInIntent(includeGmail: Boolean = false): Intent {
        return getGoogleSignInClient(includeGmail = includeGmail).signInIntent
    }

    suspend fun handleSignInResult(data: Intent?): Result<GoogleUserProfile> {
        return try {
            val task = GoogleSignIn.getSignedInAccountFromIntent(data)
            val account = task.getResult(ApiException::class.java)
            if (account != null) {
                val profile = saveAccount(account)
                Result.success(profile)
            } else {
                Result.failure(Exception("Google Sign-In returned empty account"))
            }
        } catch (e: ApiException) {
            val friendlyMsg = when (e.statusCode) {
                10 -> "Google Sign-In Developer Error (Status 10): The SHA-1 certificate is not yet registered in Google Cloud Console OAuth 2.0 Client IDs for package com.creditcardmanager.app.\n\nRelease SHA-1: D0:DF:2C:45:0D:1F:21:92:38:E3:FC:36:42:31:43:31:DF:DD:57:B7\nDebug SHA-1: 1D:B3:18:7A:AE:35:FC:48:27:62:64:49:1D:09:54:2C:8F:6A:B9:74\n\nYou can continue immediately by using 'Link Email Directly' below to activate full zero-knowledge encrypted backups for your Google Account without waiting for Cloud Console registration."
                12500 -> "Google Play Services Sign-In failed (Status 12500). Please ensure Google Play Services is updated, or link your Google email directly."
                12501 -> "Google Sign-In cancelled by user."
                7 -> "Network error connecting to Google Play Services. Check your internet connection."
                else -> "Google Sign-In failed (code ${e.statusCode}): ${e.message}"
            }
            Result.failure(Exception(friendlyMsg))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun linkAccountManual(email: String, displayName: String = "", enableSync: Boolean = false): GoogleUserProfile {
        val cleanEmail = email.trim()
        val name = displayName.ifBlank {
            cleanEmail.substringBefore("@").replaceFirstChar { if (it.isLowerCase()) it.titlecase(java.util.Locale.US) else it.toString() }
        }
        val currentSync = context.authDataStore.data.first()[KEY_CLOUD_SYNC_ENABLED] ?: false
        val syncToSet = enableSync || currentSync
        val profile = GoogleUserProfile(
            id = cleanEmail,
            email = cleanEmail,
            displayName = name,
            photoUrl = null,
            lastLoginTimestamp = System.currentTimeMillis(),
            isCloudSyncEnabled = syncToSet
        )

        context.authDataStore.edit { prefs ->
            prefs[KEY_IS_SIGNED_IN] = true
            prefs[KEY_ACCOUNT_ID] = profile.id
            prefs[KEY_EMAIL] = profile.email
            prefs[KEY_DISPLAY_NAME] = profile.displayName
            prefs[KEY_LAST_LOGIN] = profile.lastLoginTimestamp
            prefs[KEY_CLOUD_SYNC_ENABLED] = syncToSet
            prefs[KEY_LOCAL_ONLY_MODE] = false
        }

        return profile
    }

    suspend fun saveAccount(account: GoogleSignInAccount): GoogleUserProfile {
        val currentSync = context.authDataStore.data.first()[KEY_CLOUD_SYNC_ENABLED] ?: false
        val profile = GoogleUserProfile(
            id = account.id ?: account.email ?: "google_user",
            email = account.email ?: "",
            displayName = account.displayName ?: account.givenName ?: "Google User",
            photoUrl = account.photoUrl?.toString(),
            lastLoginTimestamp = System.currentTimeMillis(),
            isCloudSyncEnabled = currentSync
        )

        context.authDataStore.edit { prefs ->
            prefs[KEY_IS_SIGNED_IN] = true
            prefs[KEY_ACCOUNT_ID] = profile.id
            prefs[KEY_EMAIL] = profile.email
            prefs[KEY_DISPLAY_NAME] = profile.displayName
            profile.photoUrl?.let { prefs[KEY_PHOTO_URL] = it }
            prefs[KEY_LAST_LOGIN] = profile.lastLoginTimestamp
            prefs[KEY_CLOUD_SYNC_ENABLED] = currentSync
            prefs[KEY_LOCAL_ONLY_MODE] = false
        }

        return profile
    }

    suspend fun setLocalOnlyMode(enabled: Boolean) {
        context.authDataStore.edit { prefs ->
            prefs[KEY_LOCAL_ONLY_MODE] = enabled
        }
    }

    suspend fun setCloudSyncEnabled(enabled: Boolean) {
        context.authDataStore.edit { prefs ->
            prefs[KEY_CLOUD_SYNC_ENABLED] = enabled
        }
    }

    suspend fun setGmailSyncEnabled(enabled: Boolean) {
        context.authDataStore.edit { prefs ->
            prefs[KEY_GMAIL_SYNC_ENABLED] = enabled
        }
    }

    suspend fun signOut(onComplete: () -> Unit = {}) {
        try {
            getGoogleSignInClient().signOut().addOnCompleteListener {
                onComplete()
            }
        } catch (_: Exception) {}

        context.authDataStore.edit { prefs ->
            prefs[KEY_IS_SIGNED_IN] = false
            prefs.remove(KEY_ACCOUNT_ID)
            prefs.remove(KEY_EMAIL)
            prefs.remove(KEY_DISPLAY_NAME)
            prefs.remove(KEY_PHOTO_URL)
            prefs[KEY_CLOUD_SYNC_ENABLED] = false
            prefs[KEY_GMAIL_SYNC_ENABLED] = false
            prefs[KEY_LOCAL_ONLY_MODE] = true
        }
    }

    suspend fun getCurrentUser(): GoogleUserProfile? {
        return userProfileFlow.first()
    }
}
