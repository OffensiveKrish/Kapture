package com.creditcardmanager.app.data.security

import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

/**
 * Android Keystore hardware-backed cryptographic provider.
 * Manages non-exportable hardware-bound master keys inside the device TEE / StrongBox.
 */
object AndroidKeystoreHelper {

    private const val ANDROID_KEYSTORE_PROVIDER = "AndroidKeyStore"
    private const val KEY_ALIAS = "CCM_HARDWARE_BACKUP_MASTER_KEY_V1"
    private const val ALGORITHM = "AES/GCM/NoPadding"
    private const val IV_LENGTH_BYTES = 12
    private const val TAG_LENGTH_BITS = 128

    init {
        ensureKeyExists()
    }

    private fun ensureKeyExists() {
        val keyStore = KeyStore.getInstance(ANDROID_KEYSTORE_PROVIDER).apply { load(null) }
        if (!keyStore.containsAlias(KEY_ALIAS)) {
            val keyGenerator = KeyGenerator.getInstance(
                KeyProperties.KEY_ALGORITHM_AES,
                ANDROID_KEYSTORE_PROVIDER
            )
            val keyGenSpec = KeyGenParameterSpec.Builder(
                KEY_ALIAS,
                KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
            )
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .setKeySize(256)
                .setRandomizedEncryptionRequired(true)
                .build()

            keyGenerator.init(keyGenSpec)
            keyGenerator.generateKey()
        }
    }

    private fun getSecretKey(): SecretKey {
        ensureKeyExists()
        val keyStore = KeyStore.getInstance(ANDROID_KEYSTORE_PROVIDER).apply { load(null) }
        return (keyStore.getEntry(KEY_ALIAS, null) as KeyStore.SecretKeyEntry).secretKey
    }

    /**
     * Encrypts data using hardware-backed AES-256-GCM.
     * Output format: [12 bytes IV] + [Ciphertext + 16 bytes GCM tag]
     */
    fun encryptWithKeystore(data: ByteArray): ByteArray {
        val cipher = Cipher.getInstance(ALGORITHM)
        cipher.init(Cipher.ENCRYPT_MODE, getSecretKey())
        val iv = cipher.iv
        val ciphertext = cipher.doFinal(data)
        return iv + ciphertext
    }

    /**
     * Decrypts data using hardware-backed AES-256-GCM.
     */
    fun decryptWithKeystore(encryptedData: ByteArray): ByteArray {
        if (encryptedData.size < (IV_LENGTH_BYTES + 16)) {
            throw IllegalArgumentException("Invalid encrypted payload size")
        }
        val iv = encryptedData.copyOfRange(0, IV_LENGTH_BYTES)
        val ciphertext = encryptedData.copyOfRange(IV_LENGTH_BYTES, encryptedData.size)

        val cipher = Cipher.getInstance(ALGORITHM)
        val spec = GCMParameterSpec(TAG_LENGTH_BITS, iv)
        cipher.init(Cipher.DECRYPT_MODE, getSecretKey(), spec)
        return cipher.doFinal(ciphertext)
    }

    /**
     * Checks if the device-bound hardware key is accessible and healthy.
     */
    fun isKeystoreAvailable(): Boolean {
        return try {
            val testData = "CCM_KEYSTORE_TEST".toByteArray(Charsets.UTF_8)
            val encrypted = encryptWithKeystore(testData)
            val decrypted = decryptWithKeystore(encrypted)
            decrypted.contentEquals(testData)
        } catch (_: Exception) {
            false
        }
    }
}
