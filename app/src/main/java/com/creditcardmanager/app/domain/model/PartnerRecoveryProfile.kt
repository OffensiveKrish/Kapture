package com.creditcardmanager.app.domain.model

enum class PartnerRelationship(val displayName: String) {
    SPOUSE("Spouse"),
    CHILD("Son / Daughter"),
    PARENT("Parent"),
    SIBLING("Brother / Sister"),
    LEGAL_HEIR("Legal Heir (As designated in Will)"),
    TRUSTED_ADVISOR("Trusted Financial Advisor / Friend")
}

enum class RecoveryVerificationStage(val stageNumber: Int, val title: String, val description: String) {
    STAGE_1_IDENTITY(1, "Identity Verification", "Partner provides verified government ID matching nomination records."),
    STAGE_2_DEATH_EVIDENCE(2, "Evidence of Death", "Submission of official death certificate and municipal registration records."),
    STAGE_3_COOLING_OFF(3, "Security Waiting Period", "Mandatory cooling-off period (7 days) with real-time cancel alerts sent to the owner's devices."),
    STAGE_4_ACCESS_GRANTED(4, "Read-Only Access Granted", "Access strictly granted to designated accounts, documents, and step-by-step claim guides.")
}

enum class RecoveryClaimStatus {
    NOT_CLAIMED,
    PENDING_VERIFICATION,
    IN_COOLING_OFF,
    RECOVERY_GRANTED,
    REVOKED
}

data class PartnerRecoveryProfile(
    val isEnabled: Boolean = false,
    val partnerName: String = "",
    val relationship: PartnerRelationship = PartnerRelationship.SPOUSE,
    val phoneMasked: String = "",
    val email: String = "",
    val idType: String = "Aadhaar / PAN",
    val idNumberMasked: String = "",
    val nominationDate: Long = 0L,
    val userConsentGiven: Boolean = false,
    val userConsentTimestamp: Long = 0L,
    val coolingOffDays: Int = 7,
    val specialInstructions: String = "",
    val shareVaultDocuments: Boolean = true,
    val shareAccountsOverview: Boolean = true,
    val claimStatus: RecoveryClaimStatus = RecoveryClaimStatus.NOT_CLAIMED,
    val claimInitiatedDate: Long? = null,
    val claimDeathCertNumber: String? = null
) {
    val isConfigured: Boolean
        get() = isEnabled && partnerName.isNotBlank() && userConsentGiven
}
