package com.creditcardmanager.app.domain.calculation

import com.creditcardmanager.app.domain.model.CreditCardEmi
import com.creditcardmanager.app.domain.model.EmiInstallmentSchedule
import com.creditcardmanager.app.domain.model.EmiStatus
import com.creditcardmanager.app.domain.model.ForeclosureQuote
import com.creditcardmanager.app.domain.model.Payment
import com.creditcardmanager.app.domain.model.Statement
import com.creditcardmanager.app.domain.model.Transaction
import com.creditcardmanager.app.domain.model.TransactionType
import java.util.Calendar
import kotlin.math.pow
import kotlin.math.roundToLong

enum class InstallmentLifecycleStatus(val displayName: String) {
    SCHEDULED("Scheduled"),
    BILLED("Billed"),
    PARTIALLY_PAID("Partially Paid"),
    PAID("Paid"),
    OVERDUE("Overdue"),
    CANCELLED("Cancelled")
}

data class DetailedEmiInstallment(
    val installmentNumber: Int,
    val emiId: String,
    val cardId: String,
    val dueDate: Long,
    val principalComponentMinor: Long,
    val interestComponentMinor: Long,
    val gstComponentMinor: Long,
    val totalInstallmentMinor: Long,
    val remainingPrincipalAfterMinor: Long,
    val status: InstallmentLifecycleStatus,
    val linkedTransactionId: String? = null,
    val linkedStatementId: String? = null,
    val linkedStatementDate: Long? = null,
    val isStatementSettled: Boolean = false
) {
    val principalMinor: Long get() = principalComponentMinor
    val interestMinor: Long get() = interestComponentMinor
    val gstOnInterestMinor: Long get() = gstComponentMinor
    val isPaid: Boolean get() = status == InstallmentLifecycleStatus.PAID
    val isBilled: Boolean get() = linkedTransactionId != null || linkedStatementId != null || status != InstallmentLifecycleStatus.SCHEDULED
}

data class NoCostEmiBreakdown(
    val mrpMinor: Long,
    val upfrontMerchantDiscountMinor: Long,
    val discountedLoanPrincipalMinor: Long,
    val monthlyInstallmentMinor: Long,
    val totalBankInterestMinor: Long,
    val totalBankGstMinor: Long,
    val netEffectiveCostMinor: Long
)

/**
 * Bank-accurate Credit Card EMI Amortization & Calculation Engine.
 * Supports standard reducing-balance calculations, No-Cost EMI merchant discount analysis,
 * month-by-month repayment schedule generation, and early foreclosure quotes.
 */
object EmiAmortizationEngine {

    const val STANDARD_GST_PERCENT = 18.0f

    /**
     * Calculates the monthly installment (EMI) amount in minor currency units (paise/cents).
     * Uses standard reducing-balance formula:
     * EMI = [P x r x (1+r)^n] / [(1+r)^n - 1]
     */
    fun calculateMonthlyInstallment(
        principalMinor: Long,
        annualRatePercent: Float,
        tenureMonths: Int
    ): Long {
        if (principalMinor <= 0L || tenureMonths <= 0) return 0L
        if (annualRatePercent <= 0.001f) {
            // Pure 0% / Linear split
            return (principalMinor + tenureMonths - 1) / tenureMonths
        }

        val monthlyRate = (annualRatePercent.toDouble() / (12.0 * 100.0))
        val compoundFactor = (1.0 + monthlyRate).pow(tenureMonths.toDouble())
        val emi = (principalMinor.toDouble() * monthlyRate * compoundFactor) / (compoundFactor - 1.0)
        return emi.roundToLong()
    }

    /**
     * Computes the total interest and 18% GST over the entire tenure.
     */
    fun calculateTotalInterestAndGst(
        principalMinor: Long,
        annualRatePercent: Float,
        tenureMonths: Int,
        gstPercent: Float = STANDARD_GST_PERCENT
    ): Pair<Long, Long> {
        if (principalMinor <= 0L || tenureMonths <= 0 || annualRatePercent <= 0.001f) {
            return Pair(0L, 0L)
        }

        val schedule = generateScheduleFromParams(
            principalMinor = principalMinor,
            annualRatePercent = annualRatePercent,
            tenureMonths = tenureMonths,
            startDate = System.currentTimeMillis(),
            installmentsPaid = 0,
            gstPercent = gstPercent
        )

        val totalInterest = schedule.sumOf { it.interestComponentMinor }
        val totalGst = schedule.sumOf { it.gstComponentMinor }
        return Pair(totalInterest, totalGst)
    }

    /**
     * Generates a complete month-by-month repayment schedule for an active EMI.
     */
    fun generateAmortizationSchedule(
        emi: CreditCardEmi,
        gstPercent: Float = STANDARD_GST_PERCENT
    ): List<EmiInstallmentSchedule> {
        return generateScheduleFromParams(
            principalMinor = emi.totalPrincipalMinor,
            annualRatePercent = emi.annualInterestRate,
            tenureMonths = emi.tenureMonths,
            startDate = emi.startDate,
            installmentsPaid = emi.installmentsPaid,
            gstPercent = gstPercent
        )
    }

    private fun generateScheduleFromParams(
        principalMinor: Long,
        annualRatePercent: Float,
        tenureMonths: Int,
        startDate: Long,
        installmentsPaid: Int,
        gstPercent: Float
    ): List<EmiInstallmentSchedule> {
        if (principalMinor <= 0L || tenureMonths <= 0) return emptyList()

        val monthlyInstallment = calculateMonthlyInstallment(principalMinor, annualRatePercent, tenureMonths)
        val monthlyRate = (annualRatePercent.toDouble() / (12.0 * 100.0))
        val gstFactor = (gstPercent.toDouble() / 100.0)

        var currentPrincipal = principalMinor
        val schedule = mutableListOf<EmiInstallmentSchedule>()

        val cal = Calendar.getInstance().apply { timeInMillis = startDate }

        for (i in 1..tenureMonths) {
            cal.add(Calendar.MONTH, 1)
            val dueDate = cal.timeInMillis

            val interestComponent: Long
            val principalComponent: Long
            val remainingAfter: Long

            if (annualRatePercent <= 0.001f) {
                // 0% interest
                interestComponent = 0L
                if (i == tenureMonths) {
                    principalComponent = currentPrincipal
                    remainingAfter = 0L
                } else {
                    principalComponent = (principalMinor / tenureMonths)
                    remainingAfter = (currentPrincipal - principalComponent).coerceAtLeast(0L)
                }
            } else {
                // Standard lender reducing-balance amortization closed-form balance
                if (i == tenureMonths) {
                    principalComponent = currentPrincipal
                    remainingAfter = 0L
                    interestComponent = (monthlyInstallment - principalComponent).coerceAtLeast(0L)
                } else {
                    val factorN = (1.0 + monthlyRate).pow(tenureMonths.toDouble())
                    val factorI = (1.0 + monthlyRate).pow(i.toDouble())
                    val exactRemainingAfter = principalMinor.toDouble() * (factorN - factorI) / (factorN - 1.0)
                    remainingAfter = exactRemainingAfter.roundToLong().coerceAtLeast(0L)
                    principalComponent = (currentPrincipal - remainingAfter).coerceIn(0L, currentPrincipal)
                    interestComponent = (monthlyInstallment - principalComponent).coerceAtLeast(0L)
                }
            }

            val gstComponent = if (interestComponent > 0L) {
                (interestComponent.toDouble() * gstFactor).roundToLong()
            } else {
                0L
            }

            val totalForMonth = principalComponent + interestComponent + gstComponent

            schedule.add(
                EmiInstallmentSchedule(
                    installmentNumber = i,
                    dueDate = dueDate,
                    principalComponentMinor = principalComponent,
                    interestComponentMinor = interestComponent,
                    gstComponentMinor = gstComponent,
                    totalInstallmentMinor = totalForMonth,
                    remainingPrincipalAfterMinor = remainingAfter,
                    isPaid = i <= installmentsPaid
                )
            )

            currentPrincipal = remainingAfter
        }

        return schedule
    }

    /**
     * Calculates the true remaining principal balance based on the reducing-balance amortization schedule.
     */
    fun calculateRemainingPrincipalMinor(emi: CreditCardEmi): Long {
        if (emi.status != EmiStatus.ACTIVE || emi.installmentsPaid >= emi.tenureMonths) return 0L
        val schedule = generateAmortizationSchedule(emi)
        return schedule.filter { !it.isPaid }.sumOf { it.principalComponentMinor }
    }

    /**
     * Calculates an early foreclosure / pre-closure quote for an active EMI.
     * Banks typically charge a 3% pre-closure fee on remaining principal + 18% GST.
     */
    fun calculateForeclosureQuote(
        emi: CreditCardEmi,
        foreclosureFeePercentage: Float = 3.0f,
        gstPercent: Float = STANDARD_GST_PERCENT
    ): ForeclosureQuote {
        val schedule = generateAmortizationSchedule(emi, gstPercent)
        val unpaidInstallments = schedule.filter { !it.isPaid }

        val remainingPrincipal = unpaidInstallments.sumOf { it.principalComponentMinor }
        val futureInterestSavings = unpaidInstallments.sumOf { it.interestComponentMinor }

        val foreclosureFee = if (foreclosureFeePercentage > 0f) {
            (remainingPrincipal.toDouble() * (foreclosureFeePercentage.toDouble() / 100.0)).roundToLong()
        } else {
            0L
        }

        val gstOnFee = if (foreclosureFee > 0L) {
            (foreclosureFee.toDouble() * (gstPercent.toDouble() / 100.0)).roundToLong()
        } else {
            0L
        }

        val totalSettlement = remainingPrincipal + foreclosureFee + gstOnFee

        return ForeclosureQuote(
            emiId = emi.id,
            remainingPrincipalMinor = remainingPrincipal,
            foreclosureFeePercentage = foreclosureFeePercentage,
            foreclosureFeeMinor = foreclosureFee,
            gstOnForeclosureFeeMinor = gstOnFee,
            totalSettlementPayableMinor = totalSettlement,
            interestSavingsMinor = futureInterestSavings
        )
    }

    /**
     * Breakdown of e-commerce "No Cost EMI" reality:
     * Merchant offers an upfront discount equivalent to the bank's interest charge so
     * that Discounted Price + Interest = Original MRP.
     * However, Indian tax law requires the bank to charge 18% GST on that interest.
     */
    fun calculateNoCostEmiBreakdown(
        mrpMinor: Long,
        bankAnnualRatePercent: Float = 15.0f,
        tenureMonths: Int = 6,
        gstPercent: Float = STANDARD_GST_PERCENT
    ): NoCostEmiBreakdown {
        val monthlyRate = (bankAnnualRatePercent.toDouble() / (12.0 * 100.0))
        val compoundFactor = (1.0 + monthlyRate).pow(tenureMonths.toDouble())
        val monthlyInstallmentTarget = mrpMinor / tenureMonths

        // Derived discounted loan amount such that installment equals mrp / tenure:
        val discountedLoanPrincipal = ((monthlyInstallmentTarget.toDouble() * (compoundFactor - 1.0)) / (monthlyRate * compoundFactor)).roundToLong()
        val upfrontDiscount = (mrpMinor - discountedLoanPrincipal).coerceAtLeast(0L)

        val (totalInterest, totalGst) = calculateTotalInterestAndGst(
            principalMinor = discountedLoanPrincipal,
            annualRatePercent = bankAnnualRatePercent,
            tenureMonths = tenureMonths,
            gstPercent = gstPercent
        )

        val netEffectiveCost = discountedLoanPrincipal + totalInterest + totalGst

        return NoCostEmiBreakdown(
            mrpMinor = mrpMinor,
            upfrontMerchantDiscountMinor = upfrontDiscount,
            discountedLoanPrincipalMinor = discountedLoanPrincipal,
            monthlyInstallmentMinor = monthlyInstallmentTarget,
            totalBankInterestMinor = totalInterest,
            totalBankGstMinor = totalGst,
            netEffectiveCostMinor = netEffectiveCost
        )
    }

    /**
     * Resolves the comprehensive, bank-grade lifecycle status of every installment for an EMI:
     * - SCHEDULED: Installment planned, not yet billed to any statement cycle.
     * - BILLED: Included in a statement obligation, awaiting payment.
     * - PARTIALLY_PAID: Linked statement has received partial payment.
     * - PAID: Statement is fully paid with valid payment records.
     * - OVERDUE: Statement due date has elapsed without full payment.
     */
    fun resolveDetailedInstallments(
        emi: CreditCardEmi,
        transactions: List<Transaction>,
        statements: List<Statement>,
        payments: List<Payment>,
        currentTime: Long = System.currentTimeMillis()
    ): List<DetailedEmiInstallment> {
        val schedule = generateAmortizationSchedule(emi)
        val emiTxs = transactions.filter {
            it.cardId == emi.cardId && it.emiId == emi.id && it.transactionType == TransactionType.EMI_INSTALLMENT
        }.sortedBy { it.transactionDate }

        val usedTxIds = mutableSetOf<String>()

        return schedule.map { item ->
            val num = item.installmentNumber

            // 1. Try finding transaction with exact installment index tag in notes or description
            var matchedTx = emiTxs.firstOrNull { tx ->
                !usedTxIds.contains(tx.id) &&
                        (tx.notes.contains("#$num of", ignoreCase = true) ||
                                tx.notes.contains("#$num ", ignoreCase = true) ||
                                tx.description.contains("($num/", ignoreCase = true) ||
                                tx.description.contains("($num of", ignoreCase = true))
            }

            // 2. Fallback: match by sequence if untagged
            if (matchedTx == null && (num - 1) < emiTxs.size) {
                val candidate = emiTxs[num - 1]
                if (!usedTxIds.contains(candidate.id)) {
                    matchedTx = candidate
                }
            }

            if (matchedTx != null) {
                usedTxIds.add(matchedTx.id)
            }

            val linkedStmtId = matchedTx?.statementId?.takeIf { it.isNotBlank() }
            val linkedStmt = linkedStmtId?.let { sId -> statements.firstOrNull { it.id == sId } }

            val status: InstallmentLifecycleStatus
            val isSettled: Boolean

            if (num <= emi.installmentsPaid) {
                status = InstallmentLifecycleStatus.PAID
                isSettled = true
            } else if (linkedStmt != null) {
                val paymentSummary = BillingCycleStatementEngine.calculateStatementPaymentSummary(
                    statement = linkedStmt,
                    payments = payments,
                    transactions = transactions,
                    emis = listOf(emi),
                    allStatements = statements,
                    currentTime = currentTime
                )
                isSettled = paymentSummary.isSettled
                status = when {
                    paymentSummary.isSettled || paymentSummary.paymentStatus == StatementPaymentStatus.PAID -> InstallmentLifecycleStatus.PAID
                    paymentSummary.paymentStatus == StatementPaymentStatus.PARTIALLY_PAID -> InstallmentLifecycleStatus.PARTIALLY_PAID
                    linkedStmt.paymentDueDate > 0L && currentTime > linkedStmt.paymentDueDate -> InstallmentLifecycleStatus.OVERDUE
                    else -> InstallmentLifecycleStatus.BILLED
                }
            } else if (matchedTx != null) {
                // Generated but unlinked / pending statement
                isSettled = false
                status = InstallmentLifecycleStatus.SCHEDULED
            } else {
                isSettled = false
                status = InstallmentLifecycleStatus.SCHEDULED
            }

            DetailedEmiInstallment(
                installmentNumber = num,
                emiId = emi.id,
                cardId = emi.cardId,
                dueDate = item.dueDate,
                principalComponentMinor = item.principalComponentMinor,
                interestComponentMinor = item.interestComponentMinor,
                gstComponentMinor = item.gstComponentMinor,
                totalInstallmentMinor = item.totalInstallmentMinor,
                remainingPrincipalAfterMinor = item.remainingPrincipalAfterMinor,
                status = status,
                linkedTransactionId = matchedTx?.id,
                linkedStatementId = linkedStmt?.id,
                linkedStatementDate = linkedStmt?.statementDate,
                isStatementSettled = isSettled
            )
        }
    }
}
