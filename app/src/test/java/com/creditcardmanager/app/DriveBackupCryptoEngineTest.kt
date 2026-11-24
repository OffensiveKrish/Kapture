package com.creditcardmanager.app

import com.creditcardmanager.app.data.security.DriveBackupCryptoEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test

class DriveBackupCryptoEngineTest {

    private val sampleJson = """
        {
          "schemaVersion": 2,
          "appName": "CreditCardManager",
          "cards": [
            { "id": "card_hdfc_1", "nickname": "Regalia Gold", "bankName": "HDFC Bank", "creditLimitMinor": 50000000 }
          ],
          "transactions": [
            { "id": "tx_1", "cardId": "card_hdfc_1", "amountMinor": 125000, "merchantName": "Amazon" }
          ]
        }
    """.trimIndent()

    @Test
    fun testEncryptionAndDecryptionRoundTrip() {
        val originalBytes = sampleJson.toByteArray(Charsets.UTF_8)
        val password = "StrongTestPassword#2026".toCharArray()

        val encrypted = DriveBackupCryptoEngine.encryptWithPassphrase(originalBytes, password)

        // Verify Magic Header is present at the beginning
        val magic = encrypted.copyOfRange(0, DriveBackupCryptoEngine.MAGIC_HEADER.size)
        assertTrue("Ciphertext must begin with CCMBKP02 magic header", magic.contentEquals(DriveBackupCryptoEngine.MAGIC_HEADER))
        assertFalse("Ciphertext must not be plaintext", String(encrypted).contains("Regalia Gold"))

        // Decrypt
        val decrypted = DriveBackupCryptoEngine.decryptWithPassphrase(encrypted, password)
        val decryptedStr = String(decrypted, Charsets.UTF_8)

        assertEquals("Decrypted JSON must exactly match original", sampleJson, decryptedStr)
    }

    @Test
    fun testWrongPassphraseRejection() {
        val originalBytes = sampleJson.toByteArray(Charsets.UTF_8)
        val correctPass = "CorrectPassphrase123".toCharArray()
        val wrongPass = "WrongPassphrase456".toCharArray()

        val encrypted = DriveBackupCryptoEngine.encryptWithPassphrase(originalBytes, correctPass)

        try {
            DriveBackupCryptoEngine.decryptWithPassphrase(encrypted, wrongPass)
            fail("Decryption with wrong password should fail with SecurityException")
        } catch (e: SecurityException) {
            assertTrue("Exception message should indicate authentication failure", e.message?.contains("Decryption failed") == true)
        }
    }

    @Test
    fun testCorruptedPayloadDetection() {
        val originalBytes = sampleJson.toByteArray(Charsets.UTF_8)
        val password = "TestPassphrase123".toCharArray()

        val encrypted = DriveBackupCryptoEngine.encryptWithPassphrase(originalBytes, password)

        // Corrupt a byte in the ciphertext body
        val corrupted = encrypted.copyOf()
        val targetIndex = corrupted.size - 5
        corrupted[targetIndex] = (corrupted[targetIndex].toInt() xor 0xFF).toByte()

        try {
            DriveBackupCryptoEngine.decryptWithPassphrase(corrupted, password)
            fail("Decryption of corrupted ciphertext must fail")
        } catch (e: SecurityException) {
            // Expected - GCM authentication tag verification fails
        }
    }

    @Test
    fun testCrossDeviceRecoverySimulation() {
        // Device A: Encrypts backup using user-chosen passphrase
        val deviceAData = sampleJson.toByteArray(Charsets.UTF_8)
        val userRecoveryPassphrase = "MySecretRecoveryPassphrase_789".toCharArray()
        val cloudUploadedBytes = DriveBackupCryptoEngine.encryptWithPassphrase(deviceAData, userRecoveryPassphrase)

        // Device B (Fresh install on new phone): Downloads encrypted blob and restores with user passphrase
        val deviceBDecrypted = DriveBackupCryptoEngine.decryptWithPassphrase(cloudUploadedBytes, userRecoveryPassphrase)
        val restoredText = String(deviceBDecrypted, Charsets.UTF_8)

        assertEquals(sampleJson, restoredText)
    }
}
