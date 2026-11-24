package com.creditcardmanager.app.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.creditcardmanager.app.domain.model.FinancialCategory
import com.creditcardmanager.app.domain.model.FinancialRecord
import com.creditcardmanager.app.domain.model.FinancialRecordProviderStatus
import com.creditcardmanager.app.domain.model.FinancialRecordSource

@Entity(
    tableName = "financial_records",
    indices = [
        Index("category"),
        Index("isAsset"),
        Index("isLiquid"),
        Index("isArchived")
    ]
)
data class FinancialRecordEntity(
    @PrimaryKey
    val id: String,
    val category: String,
    val institutionOrIssuer: String,
    val accountName: String,
    val accountNumberMasked: String?,
    val currentBalanceMinor: Long,
    val investedAmountMinor: Long?,
    val interestRateOrApr: Double?,
    val maturityOrDueDate: Long?,
    val maturityAmountMinor: Long?,
    val currencyCode: String,
    val isAsset: Boolean,
    val isLiquid: Boolean,
    val source: String,
    val lastUpdatedTimestamp: Long,
    val notes: String,
    val isArchived: Boolean,
    /** Provider-confirmed balance; NULL when manually entered. */
    val balanceReportedByProvider: Long? = null,
    /** Epoch ms of the provider-confirmed balance; NULL when not provider-linked. */
    val balanceReportedAt: Long? = null,
    /** Connection lifecycle: MANUAL | CONNECTED | STALE | DISCONNECTED | DEMO */
    val providerStatus: String = "MANUAL"
)

fun FinancialRecordEntity.toDomain(): FinancialRecord = FinancialRecord(
    id = id,
    category = runCatching { FinancialCategory.valueOf(category) }.getOrDefault(FinancialCategory.OTHER),
    institutionOrIssuer = institutionOrIssuer,
    accountName = accountName,
    accountNumberMasked = accountNumberMasked,
    currentBalanceMinor = currentBalanceMinor,
    investedAmountMinor = investedAmountMinor,
    interestRateOrApr = interestRateOrApr,
    maturityOrDueDate = maturityOrDueDate,
    maturityAmountMinor = maturityAmountMinor,
    currencyCode = currencyCode,
    isAsset = isAsset,
    isLiquid = isLiquid,
    source = runCatching { FinancialRecordSource.valueOf(source) }.getOrDefault(FinancialRecordSource.MANUAL),
    lastUpdatedTimestamp = lastUpdatedTimestamp,
    notes = notes,
    isArchived = isArchived,
    balanceReportedByProvider = balanceReportedByProvider,
    balanceReportedAt = balanceReportedAt,
    providerStatus = runCatching { FinancialRecordProviderStatus.valueOf(providerStatus) }.getOrDefault(FinancialRecordProviderStatus.MANUAL)
)

fun FinancialRecord.toEntity(): FinancialRecordEntity = FinancialRecordEntity(
    id = id,
    category = category.name,
    institutionOrIssuer = institutionOrIssuer,
    accountName = accountName,
    accountNumberMasked = accountNumberMasked,
    currentBalanceMinor = currentBalanceMinor,
    investedAmountMinor = investedAmountMinor,
    interestRateOrApr = interestRateOrApr,
    maturityOrDueDate = maturityOrDueDate,
    maturityAmountMinor = maturityAmountMinor,
    currencyCode = currencyCode,
    isAsset = isAsset,
    isLiquid = isLiquid,
    source = source.name,
    lastUpdatedTimestamp = lastUpdatedTimestamp,
    notes = notes,
    isArchived = isArchived,
    balanceReportedByProvider = balanceReportedByProvider,
    balanceReportedAt = balanceReportedAt,
    providerStatus = providerStatus.name
)
