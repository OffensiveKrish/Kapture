package com.creditcardmanager.app

import com.creditcardmanager.app.domain.bank.BankIntegrationChannel
import com.creditcardmanager.app.domain.bank.BankProviderRegistry
import com.creditcardmanager.app.domain.bank.InformationOrigin
import com.creditcardmanager.app.domain.bank.ProviderCoverageStatus
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class BankSyncEngineTest {

    @Test
    fun testProviderRegistryCoverage() {
        val hdfc = BankProviderRegistry.findProviderForCard("HDFC Bank")
        assertNotNull("HDFC Bank should be registered", hdfc)
        assertEquals("HDFC00000NAT01", hdfc!!.bbpsBillerId)
        assertEquals(ProviderCoverageStatus.LIVE_SUPPORTED, hdfc.coverageStatus)
        assertTrue(hdfc.supportedChannels.contains(BankIntegrationChannel.BBPS_BILLER_FETCH))
        assertTrue(hdfc.supportedChannels.contains(BankIntegrationChannel.ACCOUNT_AGGREGATOR))

        val sbi = BankProviderRegistry.findProviderForCard("SBI Card SimplyCLICK")
        assertNotNull("SBI Card should be matched by prefix/alias", sbi)
        assertEquals("SBIC00000NAT01", sbi!!.bbpsBillerId)

        val icici = BankProviderRegistry.findProviderForCard("ICICI Amazon Pay")
        assertNotNull("ICICI Bank should be found", icici)
        assertEquals("ICIC00000NAT01", icici!!.bbpsBillerId)

        val axis = BankProviderRegistry.findProviderForCard("Axis Bank Ace")
        assertNotNull("Axis Bank should be found", axis)
        assertEquals("AXIS00000NAT01", axis!!.bbpsBillerId)
    }

    @Test
    fun testInformationOriginDistinction() {
        val bbps = InformationOrigin.BANK_CONFIRMED_BBPS
        assertTrue(bbps.isBankAuthoritative)
        assertEquals("BBPS Confirmed", bbps.displayName)

        val estimate = InformationOrigin.CALCULATED_ESTIMATE
        assertFalse(estimate.isBankAuthoritative)
        assertEquals("Calculated Estimate", estimate.displayName)

        val api = InformationOrigin.BANK_CONFIRMED_API
        assertTrue(api.isBankAuthoritative)

        val alert = InformationOrigin.PARSED_INSTANT_ALERT
        assertFalse(alert.isBankAuthoritative)
    }

    @Test
    fun testProviderChannelCapabilities() {
        val providers = BankProviderRegistry.PROVIDERS
        assertTrue("Should support at least 10 major credit card issuers", providers.size >= 10)

        // Verify that BBPS bill fetch is explicitly recognized as NOT providing unbilled transaction feeds
        for (p in providers) {
            if (!p.supportedChannels.contains(BankIntegrationChannel.ACCOUNT_AGGREGATOR) &&
                !p.supportedChannels.contains(BankIntegrationChannel.DIRECT_OPEN_BANKING)) {
                assertFalse(
                    "BBPS alone should never claim unbilled transaction feed support: ${p.bankName}",
                    p.supportsUnbilledTransactions
                )
            }
        }
    }
}
