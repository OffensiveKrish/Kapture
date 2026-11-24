package com.creditcardmanager.app.domain.calculation

import com.creditcardmanager.app.domain.model.AnnualFeeWaiver
import com.creditcardmanager.app.domain.model.CreditCard
import com.creditcardmanager.app.domain.model.Transaction
import com.creditcardmanager.app.domain.model.TransactionType
import java.util.Calendar

/**
 * Calculates annual fee waiver eligibility, spending progress, and countdown deadlines.
 */
object FeeWaiverEngine {

    fun calculateWaiverProgress(
        card: CreditCard,
        transactions: List<Transaction>,
        currentTime: Long = System.currentTimeMillis()
    ): AnnualFeeWaiver? {
        if (card.annualFeeWaiverTargetMinor <= 0L) {
            return null
        }

        // Determine fee evaluation period
        val cal = Calendar.getInstance().apply { timeInMillis = currentTime }
        val currentYear = cal.get(Calendar.YEAR)

        val feeBillingDate = Calendar.getInstance().apply {
            clear()
            set(Calendar.YEAR, currentYear)
            set(Calendar.MONTH, (card.annualFeeBillingMonth - 1).coerceIn(0, 11))
            val targetDay = card.statementDayOfMonth.coerceAtLeast(1)
            val maxDay = getActualMaximum(Calendar.DAY_OF_MONTH)
            set(Calendar.DAY_OF_MONTH, targetDay.coerceAtMost(maxDay))
            set(Calendar.HOUR_OF_DAY, 23)
            set(Calendar.MINUTE, 59)
            set(Calendar.SECOND, 59)
            set(Calendar.MILLISECOND, 999)
        }

        // If current date has passed fee billing date this year, evaluation period is for next year
        val deadlineDateCal = if (cal.after(feeBillingDate)) {
            val nextCal = (feeBillingDate.clone() as Calendar).apply { add(Calendar.YEAR, 1) }
            nextCal
        } else {
            feeBillingDate
        }

        val startDateCal = (deadlineDateCal.clone() as Calendar).apply {
            add(Calendar.MONTH, -card.waiverEvaluationPeriodMonths)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
        }

        val startTime = startDateCal.timeInMillis
        val deadlineTime = deadlineDateCal.timeInMillis

        // Eligible spending: purchases within [startTime, deadlineTime], minus refunds
        var eligibleSpending = 0L
        for (tx in transactions) {
            if (tx.cardId == card.id && tx.transactionDate in startTime..deadlineTime && !tx.isExcludedFromWaiver) {
                when (tx.transactionType) {
                    TransactionType.PURCHASE -> {
                        // Exclude purchases converted to EMIs since their installments are counted separately
                        if (tx.emiId == null) {
                            eligibleSpending += tx.amountMinor
                        }
                    }
                    TransactionType.EMI_INSTALLMENT -> eligibleSpending += tx.amountMinor
                    TransactionType.REFUND, TransactionType.REVERSAL -> eligibleSpending -= tx.amountMinor
                    else -> { /* Fees, interest, cash advances excluded */ }
                }
            }
        }
        eligibleSpending = eligibleSpending.coerceAtLeast(0L)

        val target = card.annualFeeWaiverTargetMinor
        val remaining = (target - eligibleSpending).coerceAtLeast(0L)
        val progress = if (target > 0L) {
            ((eligibleSpending.toDouble() / target.toDouble()) * 100.0).toFloat().coerceIn(0f, 100f)
        } else {
            100f
        }

        val diffMillis = deadlineTime - currentTime
        val daysRemaining = (diffMillis / (1000 * 60 * 60 * 24)).toInt().coerceAtLeast(0)

        return AnnualFeeWaiver(
            cardId = card.id,
            feeAmountMinor = card.annualFeeMinor,
            targetSpendingMinor = target,
            eligibleSpendingRecordedMinor = eligibleSpending,
            remainingSpendingMinor = remaining,
            progressPercentage = progress,
            isWaiverAchieved = eligibleSpending >= target,
            evaluationDeadlineDate = deadlineTime,
            daysRemaining = daysRemaining,
            evaluationStartDate = startTime
        )
    }
}
