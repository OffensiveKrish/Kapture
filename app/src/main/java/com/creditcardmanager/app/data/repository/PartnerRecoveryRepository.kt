package com.creditcardmanager.app.data.repository

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.creditcardmanager.app.domain.model.PartnerRecoveryProfile
import com.creditcardmanager.app.domain.model.PartnerRelationship
import com.creditcardmanager.app.domain.model.RecoveryClaimStatus
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

private val Context.partnerRecoveryDataStore by preferencesDataStore(name = "partner_recovery_prefs")

class PartnerRecoveryRepository(private val context: Context) {

    companion object {
        private val KEY_ENABLED = booleanPreferencesKey("recovery_enabled")
        private val KEY_PARTNER_NAME = stringPreferencesKey("partner_name")
        private val KEY_RELATIONSHIP = stringPreferencesKey("relationship")
        private val KEY_PHONE_MASKED = stringPreferencesKey("phone_masked")
        private val KEY_EMAIL = stringPreferencesKey("email")
        private val KEY_ID_TYPE = stringPreferencesKey("id_type")
        private val KEY_ID_NUMBER_MASKED = stringPreferencesKey("id_number_masked")
        private val KEY_NOMINATION_DATE = longPreferencesKey("nomination_date")
        private val KEY_CONSENT_GIVEN = booleanPreferencesKey("consent_given")
        private val KEY_CONSENT_TIMESTAMP = longPreferencesKey("consent_timestamp")
        private val KEY_COOLING_OFF_DAYS = intPreferencesKey("cooling_off_days")
        private val KEY_SPECIAL_INSTRUCTIONS = stringPreferencesKey("special_instructions")
        private val KEY_SHARE_VAULT_DOCS = booleanPreferencesKey("share_vault_docs")
        private val KEY_SHARE_ACCOUNTS = booleanPreferencesKey("share_accounts")
        private val KEY_CLAIM_STATUS = stringPreferencesKey("claim_status")
        private val KEY_CLAIM_DATE = longPreferencesKey("claim_date")
        private val KEY_CLAIM_DEATH_CERT = stringPreferencesKey("claim_death_cert")
    }

    val recoveryProfileFlow: Flow<PartnerRecoveryProfile> = context.partnerRecoveryDataStore.data.map { prefs ->
        val relString = prefs[KEY_RELATIONSHIP] ?: PartnerRelationship.SPOUSE.name
        val relationship = runCatching { PartnerRelationship.valueOf(relString) }.getOrDefault(PartnerRelationship.SPOUSE)
        val claimString = prefs[KEY_CLAIM_STATUS] ?: RecoveryClaimStatus.NOT_CLAIMED.name
        val claimStatus = runCatching { RecoveryClaimStatus.valueOf(claimString) }.getOrDefault(RecoveryClaimStatus.NOT_CLAIMED)

        PartnerRecoveryProfile(
            isEnabled = prefs[KEY_ENABLED] ?: false,
            partnerName = prefs[KEY_PARTNER_NAME] ?: "",
            relationship = relationship,
            phoneMasked = prefs[KEY_PHONE_MASKED] ?: "",
            email = prefs[KEY_EMAIL] ?: "",
            idType = prefs[KEY_ID_TYPE] ?: "Aadhaar / PAN",
            idNumberMasked = prefs[KEY_ID_NUMBER_MASKED] ?: "",
            nominationDate = prefs[KEY_NOMINATION_DATE] ?: 0L,
            userConsentGiven = prefs[KEY_CONSENT_GIVEN] ?: false,
            userConsentTimestamp = prefs[KEY_CONSENT_TIMESTAMP] ?: 0L,
            coolingOffDays = prefs[KEY_COOLING_OFF_DAYS] ?: 7,
            specialInstructions = prefs[KEY_SPECIAL_INSTRUCTIONS] ?: "",
            shareVaultDocuments = prefs[KEY_SHARE_VAULT_DOCS] ?: true,
            shareAccountsOverview = prefs[KEY_SHARE_ACCOUNTS] ?: true,
            claimStatus = claimStatus,
            claimInitiatedDate = prefs[KEY_CLAIM_DATE],
            claimDeathCertNumber = prefs[KEY_CLAIM_DEATH_CERT]
        )
    }.flowOn(Dispatchers.IO)

    suspend fun saveNomination(profile: PartnerRecoveryProfile) = withContext(Dispatchers.IO) {
        context.partnerRecoveryDataStore.edit { prefs ->
            prefs[KEY_ENABLED] = profile.isEnabled
            prefs[KEY_PARTNER_NAME] = profile.partnerName.trim()
            prefs[KEY_RELATIONSHIP] = profile.relationship.name
            prefs[KEY_PHONE_MASKED] = profile.phoneMasked.trim()
            prefs[KEY_EMAIL] = profile.email.trim()
            prefs[KEY_ID_TYPE] = profile.idType.trim()
            prefs[KEY_ID_NUMBER_MASKED] = profile.idNumberMasked.trim()
            prefs[KEY_NOMINATION_DATE] = if (profile.nominationDate > 0) profile.nominationDate else System.currentTimeMillis()
            prefs[KEY_CONSENT_GIVEN] = profile.userConsentGiven
            prefs[KEY_CONSENT_TIMESTAMP] = if (profile.userConsentTimestamp > 0) profile.userConsentTimestamp else System.currentTimeMillis()
            prefs[KEY_COOLING_OFF_DAYS] = profile.coolingOffDays
            prefs[KEY_SPECIAL_INSTRUCTIONS] = profile.specialInstructions.trim()
            prefs[KEY_SHARE_VAULT_DOCS] = profile.shareVaultDocuments
            prefs[KEY_SHARE_ACCOUNTS] = profile.shareAccountsOverview
            prefs[KEY_CLAIM_STATUS] = profile.claimStatus.name
        }
    }

    suspend fun revokeNomination() = withContext(Dispatchers.IO) {
        context.partnerRecoveryDataStore.edit { prefs ->
            prefs[KEY_ENABLED] = false
            prefs[KEY_CONSENT_GIVEN] = false
            prefs[KEY_CLAIM_STATUS] = RecoveryClaimStatus.REVOKED.name
        }
    }

    suspend fun setClaimStatus(status: RecoveryClaimStatus, deathCertNumber: String? = null) = withContext(Dispatchers.IO) {
        context.partnerRecoveryDataStore.edit { prefs ->
            prefs[KEY_CLAIM_STATUS] = status.name
            if (deathCertNumber != null) {
                prefs[KEY_CLAIM_DEATH_CERT] = deathCertNumber
                prefs[KEY_CLAIM_DATE] = System.currentTimeMillis()
            }
        }
    }

    suspend fun resetClaimSimulation() = withContext(Dispatchers.IO) {
        context.partnerRecoveryDataStore.edit { prefs ->
            prefs[KEY_CLAIM_STATUS] = RecoveryClaimStatus.NOT_CLAIMED.name
            prefs.remove(KEY_CLAIM_DEATH_CERT)
            prefs.remove(KEY_CLAIM_DATE)
        }
    }
}
