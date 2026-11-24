package com.creditcardmanager.app

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.creditcardmanager.app.data.backup.BackupManager
import com.creditcardmanager.app.data.local.CreditCardDatabase
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import java.io.InputStream

@RunWith(AndroidJUnit4::class)
class DataSeederInstrumentationTest {

    @Test
    fun seedSixMonthsHistoricalDatasetIntoApplication() {
        val testContext = InstrumentationRegistry.getInstrumentation().context
        val targetContext = InstrumentationRegistry.getInstrumentation().targetContext

        // Read the verified 6-month historical backup dataset from assets
        val inputStream: InputStream = testContext.assets.open("credit_card_backup_6months.json")
        val backupManager = BackupManager(targetContext)

        // Perform safe restore into the actual application database with overwrite=true
        val restoredCount = runBlocking {
            backupManager.restoreBackup(
                inputStream = inputStream,
                password = null,
                overwrite = true
            )
        }

        println("==================================================================")
        println("AUDIT DATASET RESTORE SUCCESSFUL: Restored $restoredCount total records")
        println("==================================================================")
        assertTrue("Restored count should be greater than zero", restoredCount > 0)

        // Verify the database contents
        val db = CreditCardDatabase.getInstance(targetContext)
        val cards = runBlocking { db.creditCardDao().getAllCards() }
        val transactions = runBlocking { db.transactionDao().getAllTransactions() }
        val statements = runBlocking { db.statementDao().getAllStatements() }
        val payments = runBlocking { db.paymentDao().getAllPayments() }

        println("Verified Cards Count: ${cards.size}")
        println("Verified Transactions Count: ${transactions.size}")
        println("Verified Statements Count: ${statements.size}")
        println("Verified Payments Count: ${payments.size}")

        assertEquals("Expected exactly 15 unique credit cards", 15, cards.size)
        assertTrue("Expected at least 500 transactions", transactions.size >= 500)
        assertTrue("Expected at least 40 statements", statements.size >= 40)
        assertTrue("Expected at least 100 payments", payments.size >= 100)

        for (card in cards) {
            println(" -> Card: ${card.bankName} ${card.nickname} (Ending: ${card.lastFourDigits}) - Limit: ₹${card.creditLimitMinor / 100.0}")
        }
        println("==================================================================")
    }
}
