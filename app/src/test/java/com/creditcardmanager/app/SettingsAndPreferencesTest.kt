package com.creditcardmanager.app

import com.creditcardmanager.app.domain.calculation.CurrencyFormatter
import com.creditcardmanager.app.domain.detection.CardTransactionParser
import com.creditcardmanager.app.domain.model.AppThemeMode
import com.creditcardmanager.app.domain.model.CreditCard
import com.creditcardmanager.app.domain.model.DisplayDensity
import com.creditcardmanager.app.domain.model.FontScaleOption
import com.creditcardmanager.app.domain.model.MaintenancePeriod
import com.creditcardmanager.app.ui.util.AppHapticFeedback
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SettingsAndPreferencesTest {

    @Test
    fun testCurrencyFormattingRespectsDecimalDigitsPreference() {
        val amountMinor = 145050L // Rs. 1,450.50

        // Explicitly format with decimals
        val withDecimals = CurrencyFormatter.format(
            amountMinor = amountMinor,
            currencySymbol = "₹",
            currencyCode = "INR",
            includeDecimals = true
        )
        assertEquals("₹1,450.50", withDecimals)

        // Explicitly format without decimals
        val withoutDecimals = CurrencyFormatter.format(
            amountMinor = amountMinor,
            currencySymbol = "₹",
            currencyCode = "INR",
            includeDecimals = false
        )
        assertEquals("₹1,450", withoutDecimals)

        // Global flag test
        try {
            CurrencyFormatter.isHideAmountsEnabled = false
            CurrencyFormatter.isShowDecimalsEnabled = false
            val defaultNoDecimals = CurrencyFormatter.format(amountMinor = amountMinor)
            assertEquals("₹1,450", defaultNoDecimals)

            CurrencyFormatter.isShowDecimalsEnabled = true
            val defaultWithDecimals = CurrencyFormatter.format(amountMinor = amountMinor)
            assertEquals("₹1,450.50", defaultWithDecimals)
        } finally {
            CurrencyFormatter.isShowDecimalsEnabled = true
        }
    }

    @Test
    fun testHideAmountsModeMasksAndRestoresValues() {
        val amountMinor = 249900L // Rs. 2,499.00
        try {
            CurrencyFormatter.isHideAmountsEnabled = true
            val masked = CurrencyFormatter.format(amountMinor = amountMinor)
            assertEquals("₹••••••", masked)

            // When disabled, original amount is restored
            CurrencyFormatter.isHideAmountsEnabled = false
            val unmasked = CurrencyFormatter.format(amountMinor = amountMinor)
            assertEquals("₹2,499.00", unmasked)
        } finally {
            CurrencyFormatter.isHideAmountsEnabled = false
        }
    }

    @Test
    fun testHapticFeedbackStateToggle() {
        AppHapticFeedback.isHapticEnabled = true
        assertTrue(AppHapticFeedback.isHapticEnabled)

        AppHapticFeedback.isHapticEnabled = false
        assertFalse(AppHapticFeedback.isHapticEnabled)

        AppHapticFeedback.isHapticEnabled = true
        assertTrue(AppHapticFeedback.isHapticEnabled)
    }

    @Test
    fun testAutoDetectAccountsToggleBehavior() {
        val sms = "Alert: Spent Rs. 1,200.00 on your HDFC Bank Card ending 1234 at SWIGGY on 24-OCT-26."
        val card = CreditCard(
            id = "hdfc-card-1",
            bankName = "HDFC Bank",
            nickname = "HDFC Millennia",
            lastFourDigits = "1234",
            creditLimitMinor = 20000000L,
            statementDayOfMonth = 15,
            dueDayOfMonth = 5
        )

        // When autoDetectAccounts = true, card should be matched automatically
        val parsedWithAutoDetect = CardTransactionParser.parse(
            rawText = sms,
            cards = listOf(card),
            autoDetectAccounts = true
        )
        assertNotNull(parsedWithAutoDetect)
        assertEquals("hdfc-card-1", parsedWithAutoDetect?.matchedCardId)
        assertEquals("HDFC Millennia", parsedWithAutoDetect?.matchedCardName)

        // When autoDetectAccounts = false, automatic card linking is bypassed
        val parsedWithoutAutoDetect = CardTransactionParser.parse(
            rawText = sms,
            cards = listOf(card),
            autoDetectAccounts = false
        )
        assertNotNull(parsedWithoutAutoDetect)
        assertNull("Card matching should be skipped when autoDetectAccounts is disabled", parsedWithoutAutoDetect?.matchedCardId)
        assertNull(parsedWithoutAutoDetect?.matchedCardName)
    }

    @Test
    fun testSmartAiSuggestionsToggleBehavior() {
        val sms = "Alert: Spent Rs. 850.00 on your Axis Bank Card ending 4455 at SWIGGY on 24-OCT-26."

        // When smartAiSuggestions = true, category is predicted via AI/heuristics
        val parsedWithAi = CardTransactionParser.parse(
            rawText = sms,
            smartAiSuggestions = true
        )
        assertNotNull(parsedWithAi)
        assertEquals("cat_food", parsedWithAi?.predictedCategory)

        // When smartAiSuggestions = false, AI suggestions are disabled and defaults to "cat_other"
        val parsedWithoutAi = CardTransactionParser.parse(
            rawText = sms,
            smartAiSuggestions = false
        )
        assertNotNull(parsedWithoutAi)
        assertEquals("cat_other", parsedWithoutAi?.predictedCategory)
    }

    @Test
    fun testDisplayDensityEnums() {
        assertEquals("Comfortable", DisplayDensity.COMFORTABLE.displayName)
        assertEquals("Compact", DisplayDensity.COMPACT.displayName)
    }

    @Test
    fun testFontScaleOptions() {
        assertEquals(0.85f, FontScaleOption.SMALL.scale, 0.01f)
        assertEquals(1.0f, FontScaleOption.NORMAL.scale, 0.01f)
        assertEquals(1.15f, FontScaleOption.LARGE.scale, 0.01f)
    }

    @Test
    fun testMaintenancePeriodMonthResolution() {
        assertEquals(1, MaintenancePeriod.ONE_MONTH.months)
        assertEquals(3, MaintenancePeriod.THREE_MONTHS.months)
        assertEquals(6, MaintenancePeriod.SIX_MONTHS.months)
        assertEquals(12, MaintenancePeriod.ONE_YEAR.months)
        assertEquals(0, MaintenancePeriod.ALL_TIME.months)
    }
}

