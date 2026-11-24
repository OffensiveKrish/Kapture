package com.creditcardmanager.app.data.security

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.securityDataStore by preferencesDataStore(name = "app_security_prefs")

class AppSecurityManager(private val context: Context) {

    companion object {
        private val KEY_BIOMETRIC_ENABLED = booleanPreferencesKey("biometric_enabled")
        private val KEY_LOCK_TIMEOUT_SECONDS = intPreferencesKey("lock_timeout_seconds")
        private val KEY_HIDE_SENSITIVE_NOTIFICATIONS = booleanPreferencesKey("hide_sensitive_notifications")
    }

    val isBiometricEnabledFlow: Flow<Boolean> = context.securityDataStore.data.map { it[KEY_BIOMETRIC_ENABLED] ?: false }
    val isDeviceAuthenticationEnabledFlow: Flow<Boolean> = isBiometricEnabledFlow
    val lockTimeoutSecondsFlow: Flow<Int> = context.securityDataStore.data.map { it[KEY_LOCK_TIMEOUT_SECONDS] ?: 0 }
    val hideSensitiveInNotificationsFlow: Flow<Boolean> = context.securityDataStore.data.map { it[KEY_HIDE_SENSITIVE_NOTIFICATIONS] ?: true }

    suspend fun setBiometricEnabled(enabled: Boolean) {
        context.securityDataStore.edit { prefs ->
            prefs[KEY_BIOMETRIC_ENABLED] = enabled
        }
    }

    suspend fun setDeviceAuthenticationEnabled(enabled: Boolean) {
        setBiometricEnabled(enabled)
    }

    suspend fun setLockTimeoutSeconds(seconds: Int) {
        context.securityDataStore.edit { prefs ->
            prefs[KEY_LOCK_TIMEOUT_SECONDS] = seconds
        }
    }

    suspend fun setHideSensitiveInNotifications(hide: Boolean) {
        context.securityDataStore.edit { prefs ->
            prefs[KEY_HIDE_SENSITIVE_NOTIFICATIONS] = hide
        }
    }
}
