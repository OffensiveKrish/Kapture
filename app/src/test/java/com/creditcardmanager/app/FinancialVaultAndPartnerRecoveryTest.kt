package com.creditcardmanager.app

import com.creditcardmanager.app.domain.model.*
import org.junit.Assert.*
import org.junit.Test
import java.util.UUID

class FinancialVaultAndPartnerRecoveryTest {

    // ========================================================
    // 1. FINANCIAL VAULT DOCUMENT & EXPIRY LOGIC TESTS
    // ========================================================

    @Test
    fun testVaultDocumentCreationAndExpiryStatus() {
        val now = System.currentTimeMillis()
        val oneDayMs = 24L * 60 * 60 * 1000

        // 1. Expired document (10 days in past)
        val expiredDoc = FinancialVaultDocument(
            id = UUID.randomUUID().toString(),
            title = "Expired Term Plan",
            category = VaultDocumentCategory.INSURANCE_POLICIES,
            documentType = "Policy Bond",
            institutionName = "HDFC Life",
            accountOrPolicyNumberMasked = "•••• 1234",
            originalLocation = "Master bedroom safe, Folder #2",
            expiryDate = now - (10 * oneDayMs)
        )
        val expiredStatus = expiredDoc.getExpiryStatus()
        assertNotNull(expiredStatus)
        assertTrue(expiredStatus is ExpiryStatus.EXPIRED)
        assertTrue(expiredStatus!!.isUrgent)
        assertEquals(10, (expiredStatus as ExpiryStatus.EXPIRED).daysAgo)

        // 2. Critical expiring document (expires in 15 days)
        val criticalDoc = FinancialVaultDocument(
            id = UUID.randomUUID().toString(),
            title = "Car Insurance Policy",
            category = VaultDocumentCategory.INSURANCE_POLICIES,
            documentType = "Motor Insurance",
            institutionName = "ICICI Lombard",
            accountOrPolicyNumberMasked = "•••• 5678",
            originalLocation = "Glove box & digital locker",
            expiryDate = now + (15 * oneDayMs)
        )
        val criticalStatus = criticalDoc.getExpiryStatus()
        assertNotNull(criticalStatus)
        assertTrue(criticalStatus is ExpiryStatus.EXPIRING_CRITICAL)
        assertTrue(criticalStatus!!.isUrgent)
        assertEquals(15, (criticalStatus as ExpiryStatus.EXPIRING_CRITICAL).daysLeft)

        // 3. Expiring soon document (expires in 60 days)
        val soonDoc = FinancialVaultDocument(
            id = UUID.randomUUID().toString(),
            title = "SBI 1-Year FD Certificate",
            category = VaultDocumentCategory.DEPOSIT_CERTIFICATES,
            documentType = "Fixed Deposit Receipt",
            institutionName = "State Bank of India",
            accountOrPolicyNumberMasked = "•••• 9012",
            originalLocation = "Bank locker",
            expiryDate = now + (60 * oneDayMs)
        )
        val soonStatus = soonDoc.getExpiryStatus()
        assertNotNull(soonStatus)
        assertTrue(soonStatus is ExpiryStatus.EXPIRING_SOON)
        assertFalse(soonStatus!!.isUrgent)

        // 4. Valid document (expires in 300 days)
        val validDoc = FinancialVaultDocument(
            id = UUID.randomUUID().toString(),
            title = "Passport & Visa",
            category = VaultDocumentCategory.IDENTITY_TAX,
            documentType = "Passport Copy",
            institutionName = "Govt of India",
            originalLocation = "Bedroom locker",
            expiryDate = now + (300 * oneDayMs)
        )
        val validStatus = validDoc.getExpiryStatus()
        assertNotNull(validStatus)
        assertTrue(validStatus is ExpiryStatus.VALID)
        assertFalse(validStatus!!.isUrgent)

        // 5. Document without expiry
        val noExpiryDoc = FinancialVaultDocument(
            id = UUID.randomUUID().toString(),
            title = "House Deed & Registered Will",
            category = VaultDocumentCategory.LEGAL_ESTATE,
            documentType = "Registered Will",
            institutionName = "Sub-Registrar Office",
            originalLocation = "Bank locker #42",
            expiryDate = null
        )
        assertNull(noExpiryDoc.getExpiryStatus())
    }

    @Test
    fun testVaultDocumentAccountLinkingAndLegacySharing() {
        val doc = FinancialVaultDocument(
            id = "doc_hdfc_regalia",
            title = "HDFC Regalia Statement Jan 2026",
            category = VaultDocumentCategory.BANK_STATEMENTS,
            documentType = "Credit Card Statement",
            institutionName = "HDFC Bank",
            accountOrPolicyNumberMasked = "•••• 0628",
            originalLocation = "Downloads / Cloud Vault",
            linkedCardId = "card_123",
            linkedAccountName = "HDFC Regalia Gold (•••• 0628)",
            isSharedWithLegacyPartner = true,
            notes = "Annual fee waiver threshold reached in Dec."
        )

        assertEquals("card_123", doc.linkedCardId)
        assertEquals("HDFC Regalia Gold (•••• 0628)", doc.linkedAccountName)
        assertTrue(doc.isSharedWithLegacyPartner)
        assertTrue(doc.isEncrypted)
    }

    // ========================================================
    // 2. PARTNER MODE — FINANCIAL LEGACY RECOVERY TESTS
    // ========================================================

    @Test
    fun testPartnerRecoveryNominationConfigurationAndValidation() {
        // Unconfigured initial profile
        val emptyProfile = PartnerRecoveryProfile()
        assertFalse(emptyProfile.isEnabled)
        assertFalse(emptyProfile.isConfigured)

        // Fully configured partner profile with explicit consent
        val configuredProfile = PartnerRecoveryProfile(
            isEnabled = true,
            partnerName = "Priya Sharma",
            relationship = PartnerRelationship.SPOUSE,
            phoneMasked = "+91 98765 43210",
            email = "priya@example.com",
            idType = "Aadhaar",
            idNumberMasked = "•••• 4321",
            nominationDate = System.currentTimeMillis(),
            userConsentGiven = true,
            userConsentTimestamp = System.currentTimeMillis(),
            coolingOffDays = 7,
            shareVaultDocuments = true,
            shareAccountsOverview = true,
            claimStatus = RecoveryClaimStatus.NOT_CLAIMED
        )

        assertTrue(configuredProfile.isEnabled)
        assertTrue(configuredProfile.isConfigured)
        assertTrue(configuredProfile.userConsentGiven)
        assertEquals(7, configuredProfile.coolingOffDays)
        assertEquals("Priya Sharma", configuredProfile.partnerName)
        assertEquals(PartnerRelationship.SPOUSE, configuredProfile.relationship)

        // Missing consent invalidates configuration
        val noConsentProfile = configuredProfile.copy(userConsentGiven = false)
        assertFalse(noConsentProfile.isConfigured)

        // Blank name invalidates configuration
        val blankNameProfile = configuredProfile.copy(partnerName = "")
        assertFalse(blankNameProfile.isConfigured)
    }

    @Test
    fun testPartnerRecoveryRevocationAndClaimWorkflow() {
        val profile = PartnerRecoveryProfile(
            isEnabled = true,
            partnerName = "Aman Verma",
            relationship = PartnerRelationship.LEGAL_HEIR,
            phoneMasked = "+91 98111 22233",
            userConsentGiven = true,
            claimStatus = RecoveryClaimStatus.NOT_CLAIMED
        )

        // 1. Simulation of claim initiation with death certificate
        val claimInitiated = profile.copy(
            claimStatus = RecoveryClaimStatus.IN_COOLING_OFF,
            claimDeathCertNumber = "MCD-2026-987654",
            claimInitiatedDate = System.currentTimeMillis()
        )
        assertEquals(RecoveryClaimStatus.IN_COOLING_OFF, claimInitiated.claimStatus)
        assertEquals("MCD-2026-987654", claimInitiated.claimDeathCertNumber)

        // 2. Claim verified after cooling-off period
        val accessGranted = claimInitiated.copy(
            claimStatus = RecoveryClaimStatus.RECOVERY_GRANTED
        )
        assertEquals(RecoveryClaimStatus.RECOVERY_GRANTED, accessGranted.claimStatus)

        // 3. User revocation while alive
        val revoked = accessGranted.copy(
            isEnabled = false,
            userConsentGiven = false,
            claimStatus = RecoveryClaimStatus.REVOKED
        )
        assertFalse(revoked.isEnabled)
        assertFalse(revoked.isConfigured)
        assertEquals(RecoveryClaimStatus.REVOKED, revoked.claimStatus)
    }

    // ========================================================
    // 3. FINANCIAL VAULT REMINDERS & SORTING TESTS
    // ========================================================

    @Test
    fun testVaultReminderSchedulerRequestCodeAndTiming() {
        val docId = "doc_test_12345"
        val code1 = com.creditcardmanager.app.data.notification.VaultReminderScheduler.getRequestCode(docId)
        val code2 = com.creditcardmanager.app.data.notification.VaultReminderScheduler.getRequestCode(docId)
        assertEquals(code1, code2)
        assertTrue(code1 > 0)

        // Document with expiry in 14 days and reminder set to 7 days before
        val now = System.currentTimeMillis()
        val oneDayMs = 24L * 60 * 60 * 1000
        val expiry = now + (14 * oneDayMs)
        val expectedReminder = expiry - (7 * oneDayMs)

        val docWithReminder = FinancialVaultDocument(
            id = docId,
            title = "Life Insurance Policy",
            category = VaultDocumentCategory.INSURANCE_POLICIES,
            documentType = "Term Insurance",
            institutionName = "Max Life",
            expiryDate = expiry,
            hasReminder = true,
            reminderDate = expectedReminder
        )

        assertTrue(docWithReminder.hasReminder)
        assertNotNull(docWithReminder.reminderDate)
        assertTrue(docWithReminder.reminderDate!! > now)
        assertTrue(docWithReminder.reminderDate!! < expiry)
    }

    @Test
    fun testVaultSortingLogic() {
        val now = System.currentTimeMillis()
        val oneDayMs = 24L * 60 * 60 * 1000

        val docA = FinancialVaultDocument(
            id = "1",
            title = "Zebra Insurance",
            category = VaultDocumentCategory.INSURANCE_POLICIES,
            documentType = "Policy",
            institutionName = "Zebra",
            expiryDate = now + (10 * oneDayMs),
            createdAt = 100L
        )

        val docB = FinancialVaultDocument(
            id = "2",
            title = "Alpha FD",
            category = VaultDocumentCategory.DEPOSIT_CERTIFICATES,
            documentType = "FD",
            institutionName = "Alpha",
            expiryDate = now + (2 * oneDayMs),
            createdAt = 200L
        )

        val docC = FinancialVaultDocument(
            id = "3",
            title = "Beta Demat",
            category = VaultDocumentCategory.INVESTMENTS_DEMAT,
            documentType = "Demat",
            institutionName = "Beta",
            expiryDate = null,
            createdAt = 300L
        )

        val list = listOf(docA, docB, docC)

        // Sort by Title A-Z
        val sortedByTitle = list.sortedBy { it.title.lowercase() }
        assertEquals("Alpha FD", sortedByTitle[0].title)
        assertEquals("Beta Demat", sortedByTitle[1].title)
        assertEquals("Zebra Insurance", sortedByTitle[2].title)

        // Sort by Expiry Soonest (with nulls last)
        val sortedByExpiry = list.sortedWith(
            compareBy(
                { it.expiryDate == null },
                { it.expiryDate ?: Long.MAX_VALUE }
            )
        )
        assertEquals("Alpha FD", sortedByExpiry[0].title)
        assertEquals("Zebra Insurance", sortedByExpiry[1].title)
        assertEquals("Beta Demat", sortedByExpiry[2].title)

        // Sort by Newest Added
        val sortedByNewest = list.sortedByDescending { it.createdAt }
        assertEquals("Beta Demat", sortedByNewest[0].title)
        assertEquals("Alpha FD", sortedByNewest[1].title)
        assertEquals("Zebra Insurance", sortedByNewest[2].title)
    }

    @Test
    fun testMultiStageVerificationStagesDefinitions() {
        val stages = RecoveryVerificationStage.values()
        assertEquals(4, stages.size)

        assertEquals(1, RecoveryVerificationStage.STAGE_1_IDENTITY.stageNumber)
        assertEquals(2, RecoveryVerificationStage.STAGE_2_DEATH_EVIDENCE.stageNumber)
        assertEquals(3, RecoveryVerificationStage.STAGE_3_COOLING_OFF.stageNumber)
        assertEquals(4, RecoveryVerificationStage.STAGE_4_ACCESS_GRANTED.stageNumber)
    }
}
