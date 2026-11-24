package com.creditcardmanager.app.data.security

import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.Cipher
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.PBEKeySpec
import javax.crypto.spec.SecretKeySpec

/**
 * Military-grade Zero-Knowledge Envelope Encryption Engine for Google Drive and local backups.
 * Utilizes authenticated AES-256-GCM with PBKDF2 key derivation (100,000 rounds)
 * and cryptographic SHA-256 payload integrity verification.
 */
object DriveBackupCryptoEngine {

    private const val ALGORITHM = "AES/GCM/NoPadding"
    private const val KEY_DERIVATION_ALGORITHM = "PBKDF2WithHmacSHA256"
    private const val PBKDF2_ITERATIONS = 100000
    private const val KEY_LENGTH_BITS = 256
    private const val SALT_LENGTH_BYTES = 16
    private const val IV_LENGTH_BYTES = 12
    private const val TAG_LENGTH_BITS = 128
    private const val SHA256_HASH_LENGTH_BYTES = 32

    // 8-byte file magic for envelope format v2: "CCMBKP02"
    val MAGIC_HEADER = "CCMBKP02".toByteArray(Charsets.US_ASCII)

    /**
     * Encrypts plaintext database bytes with user's recovery passphrase.
     * Computes SHA-256 integrity checksum of unencrypted payload.
     * Output structure:
     * [8 bytes MAGIC: "CCMBKP02"] + [16 bytes SALT] + [12 bytes IV] + [32 bytes SHA-256 CHECKSUM] + [CIPHERTEXT + 16 bytes GCM TAG]
     */
    fun encryptWithPassphrase(data: ByteArray, passphrase: CharArray): ByteArray {
        val random = SecureRandom()
        val salt = ByteArray(SALT_LENGTH_BYTES).also { random.nextBytes(it) }
        val iv = ByteArray(IV_LENGTH_BYTES).also { random.nextBytes(it) }

        // Compute pre-encryption SHA-256 integrity checksum
        val md = MessageDigest.getInstance("SHA-256")
        val payloadChecksum = md.digest(data)

        // PBKDF2 Key Derivation
        val factory = SecretKeyFactory.getInstance(KEY_DERIVATION_ALGORITHM)
        val spec = PBEKeySpec(passphrase, salt, PBKDF2_ITERATIONS, KEY_LENGTH_BITS)
        val keyBytes = factory.generateSecret(spec).encoded
        val secretKey = SecretKeySpec(keyBytes, "AES")

        // AES-256-GCM Authenticated Encryption
        val cipher = Cipher.getInstance(ALGORITHM)
        val gcmSpec = GCMParameterSpec(TAG_LENGTH_BITS, iv)
        cipher.init(Cipher.ENCRYPT_MODE, secretKey, gcmSpec)

        // Additional Authenticated Data (AAD) binds the magic header and version
        cipher.updateAAD(MAGIC_HEADER)
        val ciphertextWithTag = cipher.doFinal(data)

        return MAGIC_HEADER + salt + iv + payloadChecksum + ciphertextWithTag
    }

    /**
     * Decrypts encrypted backup payload with user's recovery passphrase.
     * Automatically verifies:
     * 1. Magic header ("CCMBKP02")
     * 2. AES-256-GCM authentication tag (AEAD verification)
     * 3. Post-decryption SHA-256 integrity checksum
     */
    fun decryptWithPassphrase(encryptedPayload: ByteArray, passphrase: CharArray): ByteArray {
        val minHeaderSize = MAGIC_HEADER.size + SALT_LENGTH_BYTES + IV_LENGTH_BYTES + SHA256_HASH_LENGTH_BYTES + 16
        if (encryptedPayload.size < minHeaderSize) {
            throw IllegalArgumentException("Corrupted backup: Payload size is smaller than envelope header.")
        }

        // 1. Verify Magic Header
        var offset = 0
        val magic = encryptedPayload.copyOfRange(offset, offset + MAGIC_HEADER.size)
        offset += MAGIC_HEADER.size
        if (!magic.contentEquals(MAGIC_HEADER)) {
            // Check if legacy v1 format without magic header
            return decryptLegacyV1(encryptedPayload, passphrase)
        }

        // 2. Extract Header Components
        val salt = encryptedPayload.copyOfRange(offset, offset + SALT_LENGTH_BYTES)
        offset += SALT_LENGTH_BYTES
        val iv = encryptedPayload.copyOfRange(offset, offset + IV_LENGTH_BYTES)
        offset += IV_LENGTH_BYTES
        val expectedChecksum = encryptedPayload.copyOfRange(offset, offset + SHA256_HASH_LENGTH_BYTES)
        offset += SHA256_HASH_LENGTH_BYTES
        val ciphertextWithTag = encryptedPayload.copyOfRange(offset, encryptedPayload.size)

        // 3. Derive Key
        val factory = SecretKeyFactory.getInstance(KEY_DERIVATION_ALGORITHM)
        val spec = PBEKeySpec(passphrase, salt, PBKDF2_ITERATIONS, KEY_LENGTH_BITS)
        val keyBytes = factory.generateSecret(spec).encoded
        val secretKey = SecretKeySpec(keyBytes, "AES")

        // 4. Decrypt and Verify GCM Tag
        val decryptedData = try {
            val cipher = Cipher.getInstance(ALGORITHM)
            val gcmSpec = GCMParameterSpec(TAG_LENGTH_BITS, iv)
            cipher.init(Cipher.DECRYPT_MODE, secretKey, gcmSpec)
            cipher.updateAAD(MAGIC_HEADER)
            cipher.doFinal(ciphertextWithTag)
        } catch (e: Exception) {
            throw SecurityException("Decryption failed. Invalid recovery passphrase or corrupted cloud backup.", e)
        }

        // 5. Verify Cryptographic Integrity Checksum
        val md = MessageDigest.getInstance("SHA-256")
        val actualChecksum = md.digest(decryptedData)
        if (!actualChecksum.contentEquals(expectedChecksum)) {
            throw SecurityException("Integrity check failed: Decrypted payload checksum mismatch. Data may be corrupted.")
        }

        return decryptedData
    }

    /**
     * Fallback for decrypting legacy v1 backup files created by BackupCryptoEngine.
     */
    private fun decryptLegacyV1(encryptedPayload: ByteArray, passphrase: CharArray): ByteArray {
        val legacySaltLength = 16
        val legacyIvLength = 12
        if (encryptedPayload.size < (legacySaltLength + legacyIvLength + 16)) {
            throw IllegalArgumentException("Invalid legacy encrypted backup payload.")
        }
        val salt = encryptedPayload.copyOfRange(0, legacySaltLength)
        val iv = encryptedPayload.copyOfRange(legacySaltLength, legacySaltLength + legacyIvLength)
        val ciphertext = encryptedPayload.copyOfRange(legacySaltLength + legacyIvLength, encryptedPayload.size)

        val factory = SecretKeyFactory.getInstance(KEY_DERIVATION_ALGORITHM)
        val spec = PBEKeySpec(passphrase, salt, 65536, KEY_LENGTH_BITS)
        val keyBytes = factory.generateSecret(spec).encoded
        val secretKey = SecretKeySpec(keyBytes, "AES")

        val cipher = Cipher.getInstance(ALGORITHM)
        val gcmSpec = GCMParameterSpec(TAG_LENGTH_BITS, iv)
        cipher.init(Cipher.DECRYPT_MODE, secretKey, gcmSpec)
        return cipher.doFinal(ciphertext)
    }
}
