package com.creditcardmanager.app.domain.calculation

import com.creditcardmanager.app.domain.model.CardBalanceInfo

enum class CardSortOption(val displayName: String) {
    LONGEST_GRACE_PERIOD("Longest Grace Period First"),
    SHORTEST_GRACE_PERIOD("Shortest Grace Period First"),
    EARLIEST_DUE_DATE("Earliest Due Date First"),
    HIGHEST_BALANCE("Highest Balance First"),
    LOWEST_BALANCE("Lowest Balance First"),
    HIGHEST_UTILIZATION("Highest Utilization First"),
    LOWEST_UTILIZATION("Lowest Utilization First"),
    LOWEST_APR("Lowest APR First"),
    HIGHEST_APR("Highest APR First"),
    HIGHEST_LIMIT("Highest Credit Limit First"),
    CARD_NAME("Card Name (A-Z)")
}

object InterestFreeEngine {

    fun sortCards(cardInfos: List<CardBalanceInfo>, sortOption: CardSortOption): List<CardBalanceInfo> {
        return when (sortOption) {
            CardSortOption.LONGEST_GRACE_PERIOD -> cardInfos.sortedWith(
                compareByDescending<CardBalanceInfo> { !it.billingCycleInfo.isOverdue }
                    .thenByDescending { it.availableCreditMinor > 0 }
                    .thenByDescending { it.billingCycleInfo.estimatedInterestFreeDaysRemaining }
                    .thenByDescending { it.billingCycleInfo.currentCycleStartDate }
                    .thenByDescending { it.availableCreditMinor }
                    .thenBy { it.creditUtilizationPercentage }
                    .thenBy { it.card.nickname.lowercase() }
            )
            CardSortOption.SHORTEST_GRACE_PERIOD -> cardInfos.sortedWith(
                compareBy<CardBalanceInfo> { it.billingCycleInfo.estimatedInterestFreeDaysRemaining }
                    .thenBy { it.availableCreditMinor }
                    .thenByDescending { it.creditUtilizationPercentage }
                    .thenBy { it.card.nickname.lowercase() }
            )
            CardSortOption.EARLIEST_DUE_DATE -> cardInfos.sortedBy { it.billingCycleInfo.paymentDueDate }
            CardSortOption.HIGHEST_BALANCE -> cardInfos.sortedByDescending { it.estimatedCurrentBalanceMinor }
            CardSortOption.LOWEST_BALANCE -> cardInfos.sortedBy { it.estimatedCurrentBalanceMinor }
            CardSortOption.HIGHEST_UTILIZATION -> cardInfos.sortedByDescending { it.creditUtilizationPercentage }
            CardSortOption.LOWEST_UTILIZATION -> cardInfos.sortedBy { it.creditUtilizationPercentage }
            CardSortOption.LOWEST_APR -> cardInfos.sortedBy { it.card.aprPercentage }
            CardSortOption.HIGHEST_APR -> cardInfos.sortedByDescending { it.card.aprPercentage }
            CardSortOption.HIGHEST_LIMIT -> cardInfos.sortedByDescending { it.card.creditLimitMinor }
            CardSortOption.CARD_NAME -> cardInfos.sortedBy { it.card.nickname.lowercase() }
        }
    }
}
