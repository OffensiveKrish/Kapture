package com.creditcardmanager.app.data.security

import android.content.Context
import android.os.Build
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity

class BiometricAuthManager(private val context: Context) {

    private val biometricManager = BiometricManager.from(context)
    private var currentPrompt: BiometricPrompt? = null

    enum class BiometricStatus {
        AVAILABLE,
        NOT_ENROLLED,
        HARDWARE_UNAVAILABLE,
        UNSUPPORTED
    }

    private fun getAllowedAuthenticators(): Int {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            BiometricManager.Authenticators.BIOMETRIC_STRONG or BiometricManager.Authenticators.DEVICE_CREDENTIAL
        } else {
            BiometricManager.Authenticators.BIOMETRIC_STRONG
        }
    }

    fun canAuthenticate(): BiometricStatus {
        val strongStatus = biometricManager.canAuthenticate(BiometricManager.Authenticators.BIOMETRIC_STRONG)
        val weakStatus = biometricManager.canAuthenticate(BiometricManager.Authenticators.BIOMETRIC_WEAK)
        if (strongStatus == BiometricManager.BIOMETRIC_SUCCESS || weakStatus == BiometricManager.BIOMETRIC_SUCCESS) {
            return BiometricStatus.AVAILABLE
        }
        if (strongStatus == BiometricManager.BIOMETRIC_ERROR_HW_UNAVAILABLE || weakStatus == BiometricManager.BIOMETRIC_ERROR_HW_UNAVAILABLE) {
            // Sensor temporarily busy; biometrics are present and available
            return BiometricStatus.AVAILABLE
        }
        val credStatus = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            biometricManager.canAuthenticate(BiometricManager.Authenticators.DEVICE_CREDENTIAL)
        } else {
            val keyguard = context.getSystemService(Context.KEYGUARD_SERVICE) as? android.app.KeyguardManager
            if (keyguard?.isDeviceSecure == true) BiometricManager.BIOMETRIC_SUCCESS else BiometricManager.BIOMETRIC_ERROR_NONE_ENROLLED
        }
        if (credStatus == BiometricManager.BIOMETRIC_SUCCESS) {
            return BiometricStatus.AVAILABLE
        }
        if (strongStatus == BiometricManager.BIOMETRIC_ERROR_NONE_ENROLLED && weakStatus == BiometricManager.BIOMETRIC_ERROR_NONE_ENROLLED) {
            return BiometricStatus.NOT_ENROLLED
        }
        if (strongStatus == BiometricManager.BIOMETRIC_ERROR_NO_HARDWARE && weakStatus == BiometricManager.BIOMETRIC_ERROR_NO_HARDWARE) {
            return BiometricStatus.UNSUPPORTED
        }
        return BiometricStatus.UNSUPPORTED
    }

    fun canAuthenticateDeviceCredential(): BiometricStatus {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            val status = biometricManager.canAuthenticate(BiometricManager.Authenticators.DEVICE_CREDENTIAL)
            if (status == BiometricManager.BIOMETRIC_SUCCESS) BiometricStatus.AVAILABLE else BiometricStatus.NOT_ENROLLED
        } else {
            val keyguard = context.getSystemService(Context.KEYGUARD_SERVICE) as? android.app.KeyguardManager
            if (keyguard?.isDeviceSecure == true) BiometricStatus.AVAILABLE else BiometricStatus.NOT_ENROLLED
        }
    }

    fun cancelAuthentication() {
        try {
            currentPrompt?.cancelAuthentication()
        } catch (_: Exception) {
        } finally {
            currentPrompt = null
        }
    }

    fun authenticate(
        activity: FragmentActivity,
        title: String = "Unlock Kapture",
        subtitle: String = "Scan your fingerprint, face, or enter phone lock to continue",
        onSuccess: () -> Unit,
        onError: (String) -> Unit,
        onCancel: () -> Unit = {}
    ) {
        if (currentPrompt != null) {
            // Prompt is already actively presenting or in progress; do not cancel or re-trigger
            return
        }
        showBiometricPrompt(
            activity = activity,
            title = title,
            subtitle = subtitle,
            onSuccess = onSuccess,
            onError = onError,
            onCancel = onCancel
        )
    }

    fun showBiometricPrompt(
        activity: FragmentActivity,
        title: String = "Unlock Kapture",
        subtitle: String = "Scan your fingerprint or face to continue",
        onSuccess: () -> Unit,
        onError: (String) -> Unit,
        onCancel: () -> Unit = {}
    ) {
        if (currentPrompt != null) {
            return
        }
        val executor = ContextCompat.getMainExecutor(activity)
        val prompt = BiometricPrompt(
            activity,
            executor,
            object : BiometricPrompt.AuthenticationCallback() {
                override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                    super.onAuthenticationSucceeded(result)
                    currentPrompt = null
                    onSuccess()
                }

                override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                    super.onAuthenticationError(errorCode, errString)
                    currentPrompt = null
                    if (errorCode == BiometricPrompt.ERROR_USER_CANCELED ||
                        errorCode == BiometricPrompt.ERROR_NEGATIVE_BUTTON ||
                        errorCode == BiometricPrompt.ERROR_CANCELED
                    ) {
                        onCancel()
                    } else {
                        onError(errString.toString())
                    }
                }

                override fun onAuthenticationFailed() {
                    super.onAuthenticationFailed()
                    onError("Biometric authentication not recognized. Try again.")
                }
            }
        )
        currentPrompt = prompt

        val promptInfoBuilder = BiometricPrompt.PromptInfo.Builder()
            .setTitle(title)
            .setSubtitle(subtitle)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            val strongStatus = biometricManager.canAuthenticate(BiometricManager.Authenticators.BIOMETRIC_STRONG)
            if (strongStatus == BiometricManager.BIOMETRIC_SUCCESS || strongStatus == BiometricManager.BIOMETRIC_ERROR_HW_UNAVAILABLE) {
                // Device has Strong Biometrics (Fingerprint) -> BIOMETRIC_STRONG or DEVICE_CREDENTIAL
                promptInfoBuilder.setAllowedAuthenticators(
                    BiometricManager.Authenticators.BIOMETRIC_STRONG or BiometricManager.Authenticators.DEVICE_CREDENTIAL
                )
            } else {
                val weakStatus = biometricManager.canAuthenticate(BiometricManager.Authenticators.BIOMETRIC_WEAK)
                if (weakStatus == BiometricManager.BIOMETRIC_SUCCESS || weakStatus == BiometricManager.BIOMETRIC_ERROR_HW_UNAVAILABLE) {
                    // Device has Class 2 Weak Biometric (e.g. Face / standard sensor)
                    promptInfoBuilder.setAllowedAuthenticators(BiometricManager.Authenticators.BIOMETRIC_WEAK)
                    promptInfoBuilder.setNegativeButtonText("Use pattern")
                } else {
                    // No biometrics enrolled, screen lock only
                    promptInfoBuilder.setAllowedAuthenticators(BiometricManager.Authenticators.DEVICE_CREDENTIAL)
                }
            }
        } else {
            promptInfoBuilder.setAllowedAuthenticators(BiometricManager.Authenticators.BIOMETRIC_STRONG)
            promptInfoBuilder.setNegativeButtonText("Cancel")
        }

        try {
            prompt.authenticate(promptInfoBuilder.build())
        } catch (e: Exception) {
            currentPrompt = null
            onError(e.message ?: "Failed to start biometric authentication.")
        }
    }

    fun showDeviceCredentialPrompt(
        activity: FragmentActivity,
        title: String = "Unlock Kapture",
        subtitle: String = "Enter your phone lock PIN, pattern, or password to continue",
        onSuccess: () -> Unit,
        onError: (String) -> Unit,
        onCancel: () -> Unit = {}
    ) {
        cancelAuthentication()
        val executor = ContextCompat.getMainExecutor(activity)
        val prompt = BiometricPrompt(
            activity,
            executor,
            object : BiometricPrompt.AuthenticationCallback() {
                override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                    super.onAuthenticationSucceeded(result)
                    currentPrompt = null
                    onSuccess()
                }

                override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                    super.onAuthenticationError(errorCode, errString)
                    currentPrompt = null
                    if (errorCode == BiometricPrompt.ERROR_USER_CANCELED ||
                        errorCode == BiometricPrompt.ERROR_NEGATIVE_BUTTON ||
                        errorCode == BiometricPrompt.ERROR_CANCELED
                    ) {
                        onCancel()
                    } else {
                        onError(errString.toString())
                    }
                }

                override fun onAuthenticationFailed() {
                    super.onAuthenticationFailed()
                    onError("Device credential not recognized. Try again.")
                }
            }
        )
        currentPrompt = prompt

        val promptInfoBuilder = BiometricPrompt.PromptInfo.Builder()
            .setTitle(title)
            .setSubtitle(subtitle)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            promptInfoBuilder.setAllowedAuthenticators(BiometricManager.Authenticators.DEVICE_CREDENTIAL)
        } else {
            promptInfoBuilder.setAllowedAuthenticators(BiometricManager.Authenticators.BIOMETRIC_STRONG)
            promptInfoBuilder.setNegativeButtonText("Cancel")
        }

        try {
            prompt.authenticate(promptInfoBuilder.build())
        } catch (e: Exception) {
            currentPrompt = null
            onError(e.message ?: "Failed to start device credential authentication.")
        }
    }

    fun getEnrollmentIntent(): android.content.Intent {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            android.content.Intent(android.provider.Settings.ACTION_BIOMETRIC_ENROLL).apply {
                putExtra(
                    android.provider.Settings.EXTRA_BIOMETRIC_AUTHENTICATORS_ALLOWED,
                    BiometricManager.Authenticators.BIOMETRIC_STRONG or BiometricManager.Authenticators.DEVICE_CREDENTIAL
                )
            }
        } else {
            android.content.Intent(android.provider.Settings.ACTION_SECURITY_SETTINGS)
        }
    }
}
