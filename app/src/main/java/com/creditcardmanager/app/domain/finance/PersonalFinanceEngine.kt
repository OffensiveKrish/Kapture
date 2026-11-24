package com.creditcardmanager.app.domain.finance

import com.creditcardmanager.app.domain.model.FinancialCategory
import com.creditcardmanager.app.domain.model.FinancialRecord
import com.creditcardmanager.app.domain.model.PortfolioSummary

data class NetWorthSummary(
    val totalAssetsMinor: Long,
    val totalLiquidAssetsMinor: Long,
    val totalLiabilitiesMinor: Long,
    val cardLiabilitiesMinor: Long,
    val loanLiabilitiesMinor: Long,
    val netWorthMinor: Long,
    val liquidRunwayMonths: Double?,
    val assetCount: Int,
    val liabilityCount: Int,
    val staleAccountsCount: Int,
    val categoryBreakdown: Map<FinancialCategory, Long>,
    val isPartialPortfolio: Boolean,
    val monthlyChangeMinor: Long? = null,
    val monthlyChangePercentage: Double? = null,
    val avgMonthlyEssentialExpensesMinor: Long = 0L,
    val liquidAssetPercentage: Double = 0.0,
    val illiquidAssetPercentage: Double = 0.0,
    val upcomingDueDatesCount: Int = 0,
    val upcomingMaturitiesCount: Int = 0,
    val liabilityBreakdown: Map<String, Long> = emptyMap()
)

object PersonalFinanceEngine {

    fun calculateSummary(
        records: List<FinancialRecord>,
        cardPortfolio: PortfolioSummary?,
        avgMonthlyCardSpendMinor: Long = 0L
    ): NetWorthSummary {
        val activeRecords = records.filter { !it.isArchived }

        val assetRecords = activeRecords.filter { it.isAsset }
        val liabilityRecords = activeRecords.filter { !it.isAsset }

        val totalAssetsMinor = assetRecords.sumOf { it.currentBalanceMinor }
        val totalLiquidAssetsMinor = assetRecords
            .filter { it.isLiquid || it.category == FinancialCategory.BANK_ACCOUNT || it.category == FinancialCategory.WALLET }
            .sumOf { it.currentBalanceMinor }

        val cardDuesMinor = (cardPortfolio?.totalEstimatedOutstandingMinor ?: 0L).coerceAtLeast(0L)
        // Guard against double counting: if card portfolio already provides live estimated outstanding dues,
        // do not double-count standalone CREDIT_CARD entries in financial_records.
        val nonCardLiabilities = liabilityRecords.filter { it.category != FinancialCategory.CREDIT_CARD }
        val standaloneCardLiabilities = if (cardDuesMinor == 0L) {
            liabilityRecords.filter { it.category == FinancialCategory.CREDIT_CARD }.sumOf { it.currentBalanceMinor }
        } else 0L
        val loanLiabilitiesMinor = nonCardLiabilities.sumOf { it.currentBalanceMinor } + standaloneCardLiabilities
        val totalLiabilitiesMinor = cardDuesMinor + loanLiabilitiesMinor

        val netWorthMinor = totalAssetsMinor - totalLiabilitiesMinor

        // Emergency runway: strictly requires positive liquid assets AND actual average monthly expenses
        val liquidRunwayMonths = if (totalLiquidAssetsMinor > 0L && avgMonthlyCardSpendMinor > 0L) {
            totalLiquidAssetsMinor.toDouble() / avgMonthlyCardSpendMinor.toDouble()
        } else null

        val staleCount = activeRecords.count { it.isStale }

        val categoryBreakdown = mutableMapOf<FinancialCategory, Long>()
        for (rec in assetRecords) {
            val curr = categoryBreakdown.getOrDefault(rec.category, 0L)
            categoryBreakdown[rec.category] = curr + rec.currentBalanceMinor
        }

        val liabilityMap = mutableMapOf<String, Long>()
        if (cardDuesMinor > 0L) {
            liabilityMap["Credit Cards"] = cardDuesMinor
        }
        if (loanLiabilitiesMinor > 0L) {
            liabilityMap["Loans & Borrowings"] = loanLiabilitiesMinor
        }

        // Liquidity percentages
        val liquidPercentage = if (totalAssetsMinor > 0L) {
            ((totalLiquidAssetsMinor.toDouble() / totalAssetsMinor.toDouble()) * 100.0).coerceIn(0.0, 100.0)
        } else 0.0
        val illiquidPercentage = (100.0 - liquidPercentage).coerceAtLeast(0.0)

        // Upcoming maturity count (FDs / RDs with maturity within 60 days)
        val now = System.currentTimeMillis()
        val sixtyDaysAhead = now + (60L * 24 * 60 * 60 * 1000L)
        val upcomingMaturities = activeRecords.count {
            it.maturityOrDueDate != null && it.maturityOrDueDate in now..sixtyDaysAhead
        }

        // Distinct categories tracked
        val distinctCategories = assetRecords.map { it.category }.distinct().size
        val isPartial = distinctCategories < 3

        // Estimated 30-day net worth delta: returns on investments + recent liquid changes
        val totalInvestmentReturns = assetRecords.sumOf { it.returnsMinor ?: 0L }
        val monthlyChange = if (totalInvestmentReturns != 0L) totalInvestmentReturns else null
        val monthlyChangePct = if (monthlyChange != null && (netWorthMinor - monthlyChange) > 0L) {
            (monthlyChange.toDouble() / (netWorthMinor - monthlyChange).toDouble()) * 100.0
        } else null

        return NetWorthSummary(
            totalAssetsMinor = totalAssetsMinor,
            totalLiquidAssetsMinor = totalLiquidAssetsMinor,
            totalLiabilitiesMinor = totalLiabilitiesMinor,
            cardLiabilitiesMinor = cardDuesMinor,
            loanLiabilitiesMinor = loanLiabilitiesMinor,
            netWorthMinor = netWorthMinor,
            liquidRunwayMonths = liquidRunwayMonths,
            assetCount = assetRecords.size,
            liabilityCount = liabilityRecords.size + (if (cardDuesMinor > 0L) 1 else 0),
            staleAccountsCount = staleCount,
            categoryBreakdown = categoryBreakdown,
            isPartialPortfolio = isPartial,
            monthlyChangeMinor = monthlyChange,
            monthlyChangePercentage = monthlyChangePct,
            avgMonthlyEssentialExpensesMinor = avgMonthlyCardSpendMinor,
            liquidAssetPercentage = liquidPercentage,
            illiquidAssetPercentage = illiquidPercentage,
            upcomingDueDatesCount = if (cardPortfolio?.upcomingPaymentObligationsMinor ?: 0L > 0L) 1 else 0,
            upcomingMaturitiesCount = upcomingMaturities,
            liabilityBreakdown = liabilityMap
        )
    }
}
