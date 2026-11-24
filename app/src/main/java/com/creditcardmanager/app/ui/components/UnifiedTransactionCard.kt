package com.creditcardmanager.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.creditcardmanager.app.domain.calculation.CurrencyFormatter
import com.creditcardmanager.app.domain.model.Category
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Schedule
import com.creditcardmanager.app.domain.model.Payment
import com.creditcardmanager.app.domain.model.PaymentStatus
import com.creditcardmanager.app.domain.model.Statement
import com.creditcardmanager.app.domain.model.CreditCard
import com.creditcardmanager.app.domain.model.Transaction
import com.creditcardmanager.app.domain.model.TransactionType
import com.creditcardmanager.app.domain.model.UnifiedEntryType
import com.creditcardmanager.app.domain.model.UnifiedTransactionItem
import com.creditcardmanager.app.ui.theme.Amber500
import com.creditcardmanager.app.ui.theme.ElectricBlue
import com.creditcardmanager.app.ui.theme.Emerald500
import com.creditcardmanager.app.ui.theme.Indigo500
import com.creditcardmanager.app.ui.theme.Rose500
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Authoritative, reusable transaction presentation card for the entire application.
 * Guarantees consistent styling, merchant avatars, typography, category badges, and financial indicators.
 */
@Composable
fun UnifiedTransactionCard(
    item: UnifiedTransactionItem,
    card: CreditCard? = null,
    category: Category? = null,
    currencySymbol: String = "₹",
    onItemClick: () -> Unit,
    onCategoryClick: (() -> Unit)? = null,
    onNoteClick: (() -> Unit)? = null,
    onManageTransferClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val isPayment = item.entryType == UnifiedEntryType.PAYMENT
    val isRefund = item.entryType == UnifiedEntryType.REFUND
    val isTransfer = item.entryType == UnifiedEntryType.TRANSFER
    val isBankCredit = item.entryType == UnifiedEntryType.BANK_CREDIT
    val isBankDebit = item.entryType == UnifiedEntryType.BANK_DEBIT
    val isCredit = item.isCredit || isPayment || isRefund || isBankCredit
    val isEmiConverted = item.isEmiConverted

    val formattedAmount = CurrencyFormatter.format(item.amountMinor, currencySymbol, item.currencyCode)
    val spendColor = Rose500 // Clear red for spend
    val creditColor = Emerald500 // Clear green for payments / refunds

    val amountColor = when {
        isTransfer -> ElectricBlue
        isCredit -> creditColor
        isEmiConverted -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
        else -> spendColor
    }

    val categoryName = when {
        item.entryType == UnifiedEntryType.PAYMENT -> "Credit Card Bill"
        item.entryType == UnifiedEntryType.REFUND -> "Refund"
        item.entryType == UnifiedEntryType.TRANSFER -> "Internal Transfer"
        item.entryType == UnifiedEntryType.BANK_CREDIT -> category?.name ?: "Bank Deposit"
        category != null -> category.name
        item.categoryId != null -> item.categoryId.replace("cat_", "").replaceFirstChar { it.uppercase() }
        else -> "Uncategorised"
    }
    val categoryIcon = CategoryVisuals.getCategoryIcon(category?.iconKey, categoryName, item.categoryId)
    val categoryColor = CategoryVisuals.getCategoryColor(category?.colorHex, item.categoryId, categoryName)

    val displayDensity = com.creditcardmanager.app.ui.theme.LocalDisplayDensity.current
    val isCompact = displayDensity == com.creditcardmanager.app.domain.model.DisplayDensity.COMPACT
    val view = androidx.compose.ui.platform.LocalView.current

    Surface(
        shape = RoundedCornerShape(if (isCompact) 14.dp else 18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)),
        shadowElevation = 0.5.dp,
        modifier = modifier
            .fillMaxWidth()
            .clickable {
                com.creditcardmanager.app.ui.util.AppHapticFeedback.performClick(view)
                onItemClick()
            }
    ) {
        Column(
            modifier = Modifier.padding(
                horizontal = if (isCompact) 12.dp else 14.dp,
                vertical = if (isCompact) 7.dp else 12.dp
            )
        ) {
            // Line 1: Title & Amount
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f).padding(end = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(if (isCompact) 6.dp else 8.dp)
                ) {
                    if (isPayment) {
                        val (iconColor, iconVector) = when (item.paymentStatus) {
                            PaymentStatus.FAILED -> Rose500 to Icons.Default.Close
                            PaymentStatus.PENDING -> Amber500 to Icons.Default.Schedule
                            else -> Emerald500 to Icons.Default.CheckCircle
                        }
                        Surface(
                            shape = CircleShape,
                            color = iconColor.copy(alpha = 0.14f),
                            modifier = Modifier.size(if (isCompact) 26.dp else 30.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = iconVector,
                                    contentDescription = null,
                                    tint = iconColor,
                                    modifier = Modifier.size(if (isCompact) 16.dp else 18.dp)
                                )
                            }
                        }
                    } else {
                        MerchantBrandAssets.MerchantLogoAvatar(
                            merchantName = item.title,
                            category = categoryName,
                            size = if (isCompact) 24.dp else 28.dp
                        )
                    }
                    Text(
                        text = item.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 15.sp,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                // Amount: Clean card charge, +Refund, or Verified Bill Payment
                // Amount: Spend in Red with "-" icon; Payment / Refund in Green with "+" symbol
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Icon(
                        imageVector = if (isCredit) Icons.Default.Add else Icons.Default.Remove,
                        contentDescription = if (isCredit) "Payment / Refund (+)" else "Spend (-)",
                        tint = amountColor,
                        modifier = Modifier.size(15.dp)
                    )
                    Text(
                        text = formattedAmount,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = amountColor
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            // Line 2: Date & Time on Left, Bank Logo + Card on Right
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f, fill = false)) {
                    Text(
                        text = SimpleDateFormat("MMM dd, yyyy • hh:mm a", Locale.US).format(Date(item.date)),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.75f),
                        fontSize = 12.sp
                    )
                    val ref = item.rawPayment?.paymentReference?.takeIf { it.isNotBlank() }
                        ?: if (item.subtitle.startsWith("Ref:")) item.subtitle.removePrefix("Ref:").trim() else null
                    if (!ref.isNullOrBlank()) {
                        Text(
                            text = "Ref: $ref",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f),
                            fontSize = 10.5.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                // Right: Bank / Card Identity
                if (card != null) {
                    CreditCardIdentityBadge(
                        card = card,
                        compact = true,
                        showNetwork = false,
                        showBankNameOnly = true
                    )
                } else if (item.accountType == "BANK_ACCOUNT" || !item.accountName.isNullOrBlank() || !item.institutionName.isNullOrBlank()) {
                    val displayName = item.accountName ?: item.institutionName ?: "Bank Account"
                    val bankLogoKey = item.institutionName ?: displayName
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        OfficialBankLogo(
                            bankName = bankLogoKey,
                            modifier = Modifier.size(if (isCompact) 16.dp else 18.dp),
                            useContainer = false
                        )
                        Text(
                            text = displayName,
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 12.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                } else if (item.entryType == UnifiedEntryType.PAYMENT) {
                    Text(
                        text = item.paymentMethod?.displayName ?: "Bank Account",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 12.sp
                    )
                } else {
                    Text(
                        text = item.subtitle.ifBlank { "Account" },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                        fontSize = 12.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Line 3: Category Pill (Spending only, not Bill Payment) & Domain Badge
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (isPayment) {
                    // Bill Payment: Method Badge & Statement Allocation Badge
                    Row(
                        modifier = Modifier.weight(1f, fill = false).padding(end = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = Emerald500.copy(alpha = 0.10f),
                            border = BorderStroke(1.dp, Emerald500.copy(alpha = 0.25f))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.CreditCard,
                                    contentDescription = null,
                                    tint = Emerald500,
                                    modifier = Modifier.size(13.dp)
                                )
                                Text(
                                    text = item.paymentMethod?.displayName ?: "Credit Card Bill",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Emerald500,
                                    fontSize = 12.sp
                                )
                            }
                        }

                        if (item.billingStatusLabel.isNotBlank()) {
                            val (stmtBg, stmtBorder, stmtFg) = when {
                                item.statementId != null && item.statementId != "unbilled" -> Triple(
                                    MaterialTheme.colorScheme.primary.copy(alpha = 0.12f),
                                    MaterialTheme.colorScheme.primary.copy(alpha = 0.35f),
                                    MaterialTheme.colorScheme.primary
                                )
                                item.statementId == "unbilled" -> Triple(
                                    Amber500.copy(alpha = 0.12f),
                                    Amber500.copy(alpha = 0.35f),
                                    Amber500
                                )
                                else -> Triple(
                                    MaterialTheme.colorScheme.surfaceVariant,
                                    MaterialTheme.colorScheme.outlineVariant,
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = stmtBg,
                                border = BorderStroke(1.dp, stmtBorder)
                            ) {
                                Text(
                                    text = item.billingStatusLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 11.sp,
                                    color = stmtFg,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                } else {
                    // Spending Category Pill: [Category Icon + Category Name + Edit Pen]
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = categoryColor.copy(alpha = 0.12f),
                        border = BorderStroke(1.dp, categoryColor.copy(alpha = 0.35f)),
                        modifier = if (onCategoryClick != null) Modifier.clickable(onClick = onCategoryClick) else Modifier
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = categoryIcon,
                                contentDescription = null,
                                tint = categoryColor,
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = categoryName,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface,
                                fontSize = 12.sp
                            )
                            if (onCategoryClick != null) {
                                Icon(
                                    imageVector = Icons.Default.Edit,
                                    contentDescription = "Edit category",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                                    modifier = Modifier.size(11.dp)
                                )
                            }
                        }
                    }
                }

                // Right Side: Domain status badge & Note icon 💬
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    when {
                        isPayment -> {
                            val (statusBg, statusBorder, statusFg) = when (item.paymentStatus) {
                                PaymentStatus.COMPLETED, null -> Triple(
                                    Emerald500.copy(alpha = 0.12f),
                                    Emerald500.copy(alpha = 0.35f),
                                    Emerald500
                                )
                                PaymentStatus.PENDING -> Triple(
                                    Amber500.copy(alpha = 0.12f),
                                    Amber500.copy(alpha = 0.35f),
                                    Amber500
                                )
                                PaymentStatus.FAILED -> Triple(
                                    Rose500.copy(alpha = 0.12f),
                                    Rose500.copy(alpha = 0.35f),
                                    Rose500
                                )
                                PaymentStatus.CANCELLED -> Triple(
                                    Rose500.copy(alpha = 0.12f),
                                    Rose500.copy(alpha = 0.35f),
                                    Rose500
                                )
                                PaymentStatus.REVERSED -> Triple(
                                    Rose500.copy(alpha = 0.12f),
                                    Rose500.copy(alpha = 0.35f),
                                    Rose500
                                )
                                else -> Triple(
                                    MaterialTheme.colorScheme.surfaceVariant,
                                    MaterialTheme.colorScheme.outlineVariant,
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = statusBg,
                                border = BorderStroke(1.dp, statusBorder),
                                modifier = if (onManageTransferClick != null) Modifier.clickable(onClick = onManageTransferClick) else Modifier
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    if (item.paymentStatus == PaymentStatus.COMPLETED || item.paymentStatus == null) {
                                        Icon(
                                            imageVector = Icons.Default.CheckCircle,
                                            contentDescription = null,
                                            tint = Emerald500,
                                            modifier = Modifier.size(11.dp)
                                        )
                                    }
                                    Text(
                                        text = item.paymentStatus?.name ?: "COMPLETED",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 10.sp,
                                        color = statusFg
                                    )
                                }
                            }
                        }
                        isRefund -> {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = Emerald500.copy(alpha = 0.12f),
                                border = BorderStroke(1.dp, Emerald500.copy(alpha = 0.35f))
                            ) {
                                Text(
                                    text = "REFUND",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 10.sp,
                                    color = Emerald500,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }
                        item.entryType == UnifiedEntryType.EMI_INSTALLMENT -> {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = Indigo500.copy(alpha = 0.12f),
                                border = BorderStroke(1.dp, Indigo500.copy(alpha = 0.35f))
                            ) {
                                Text(
                                    text = if (item.isBilled) "✓ BILLED EMI" else "⚡ UNBILLED EMI",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 10.sp,
                                    color = Indigo500,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }
                        isEmiConverted -> {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                            ) {
                                Text(
                                    text = "EMI CONVERTED",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 10.sp,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }
                        item.accountType == "BANK_ACCOUNT" -> {
                            val isDeposit = item.isCredit || item.entryType == UnifiedEntryType.BANK_CREDIT
                            val badgeBg = if (isDeposit) Emerald500.copy(alpha = 0.12f) else MaterialTheme.colorScheme.surfaceVariant
                            val badgeBorder = if (isDeposit) Emerald500.copy(alpha = 0.35f) else MaterialTheme.colorScheme.outlineVariant
                            val badgeFg = if (isDeposit) Emerald500 else MaterialTheme.colorScheme.onSurfaceVariant
                            val label = if (isDeposit) "BANK CREDIT" else "BANK DEBIT"

                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = badgeBg,
                                border = BorderStroke(1.dp, badgeBorder)
                            ) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 10.sp,
                                    color = badgeFg,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }
                        item.isBilled -> {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = ElectricBlue.copy(alpha = 0.12f),
                                border = BorderStroke(1.dp, ElectricBlue.copy(alpha = 0.35f))
                            ) {
                                Text(
                                    text = "✓ BILLED",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 10.sp,
                                    color = ElectricBlue,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }
                        else -> {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = Amber500.copy(alpha = 0.12f),
                                border = BorderStroke(1.dp, Amber500.copy(alpha = 0.35f))
                            ) {
                                Text(
                                    text = "⚡ UNBILLED",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 10.sp,
                                    color = Amber500,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Adapter composable for raw Transaction entities, providing the identical UI/UX.
 */
@Composable
fun UnifiedTransactionCard(
    transaction: Transaction,
    card: CreditCard? = null,
    category: Category? = null,
    currencySymbol: String = "₹",
    isBilled: Boolean = false,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val entryType = when (transaction.transactionType) {
        TransactionType.PAYMENT -> UnifiedEntryType.PAYMENT
        TransactionType.REFUND, TransactionType.REVERSAL, TransactionType.CASHBACK -> UnifiedEntryType.REFUND
        TransactionType.TRANSFER -> UnifiedEntryType.TRANSFER
        TransactionType.EMI_INSTALLMENT -> UnifiedEntryType.EMI_INSTALLMENT
        TransactionType.CARD_FEE, TransactionType.ANNUAL_FEE, TransactionType.INTEREST_CHARGE -> UnifiedEntryType.FEE
        else -> UnifiedEntryType.PURCHASE
    }

    val item = UnifiedTransactionItem(
        id = transaction.id,
        entryType = entryType,
        date = transaction.transactionDate,
        amountMinor = transaction.amountMinor,
        currencyCode = transaction.currencyCode,
        isCredit = transaction.transactionType.isIncomeOrCredit,
        title = transaction.merchantName.ifBlank { transaction.description },
        subtitle = transaction.description,
        cardId = transaction.cardId,
        categoryId = transaction.categoryId,
        isBilled = isBilled || transaction.statementId != null,
        statementId = transaction.statementId,
        isEmiConverted = transaction.emiId != null,
        linkedEmiId = transaction.emiId,
        rawTransaction = transaction
    )

    UnifiedTransactionCard(
        item = item,
        card = card,
        category = category,
        currencySymbol = currencySymbol,
        onItemClick = onClick,
        modifier = modifier
    )
}

/**
 * Adapter composable for raw Payment entities, providing identical UI/UX consistency across the entire application.
 */
@Composable
fun UnifiedTransactionCard(
    payment: Payment,
    card: CreditCard? = null,
    statement: Statement? = null,
    currencySymbol: String = "₹",
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val stmtLabel = when {
        statement != null -> "Stmt of ${SimpleDateFormat("dd MMM", Locale.US).format(Date(statement.statementDate))}"
        payment.statementId == "unbilled" -> "Unbilled Spending"
        else -> "Unallocated"
    }

    val item = UnifiedTransactionItem(
        id = payment.id,
        entryType = UnifiedEntryType.PAYMENT,
        date = payment.paymentDate,
        amountMinor = payment.amountMinor,
        currencyCode = card?.currencyCode ?: "INR",
        isCredit = true,
        title = "Paid via ${payment.paymentMethod.displayName}",
        subtitle = if (payment.paymentReference.isNotBlank()) "Ref: ${payment.paymentReference}" else "Bill Payment",
        cardId = payment.cardId,
        categoryId = null,
        paymentMethod = payment.paymentMethod,
        paymentStatus = payment.paymentStatus,
        isBilled = statement != null,
        statementId = payment.statementId,
        billingStatusLabel = stmtLabel,
        rawPayment = payment
    )

    UnifiedTransactionCard(
        item = item,
        card = card,
        category = null,
        currencySymbol = currencySymbol,
        onItemClick = onClick,
        modifier = modifier
    )
}
