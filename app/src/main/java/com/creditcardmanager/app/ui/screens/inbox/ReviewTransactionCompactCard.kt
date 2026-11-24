package com.creditcardmanager.app.ui.screens.inbox

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.creditcardmanager.app.domain.calculation.CurrencyFormatter
import com.creditcardmanager.app.domain.inbox.ReviewStatus
import com.creditcardmanager.app.domain.inbox.UnifiedInboxItem
import com.creditcardmanager.app.domain.model.CreditCard
import com.creditcardmanager.app.domain.model.FinancialRecord
import com.creditcardmanager.app.domain.model.TransactionType
import com.creditcardmanager.app.ui.components.OfficialBankLogo
import com.creditcardmanager.app.ui.theme.Amber500
import com.creditcardmanager.app.ui.theme.ElectricBlue
import com.creditcardmanager.app.ui.theme.Emerald500
import com.creditcardmanager.app.ui.theme.Indigo500
import com.creditcardmanager.app.ui.theme.KapturePrimaryPurple
import com.creditcardmanager.app.ui.theme.Rose500
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun ReviewTransactionCompactCard(
    item: UnifiedInboxItem,
    cards: List<CreditCard>,
    bankAccounts: List<FinancialRecord>,
    isSelectionMode: Boolean = false,
    isSelected: Boolean = false,
    onToggleSelect: () -> Unit = {},
    onConfirmWithAccount: (accountId: String, accountName: String, isCreditCard: Boolean) -> Unit,
    onQuickConfirm: () -> Unit,
    onDismiss: () -> Unit,
    onDelete: () -> Unit,
    onRestore: () -> Unit,
    onAddNewCardClick: (bankName: String?, suffix: String?) -> Unit,
    onAddNewBankAccountClick: (item: UnifiedInboxItem) -> Unit
) {
    val isConfirmed = item.reviewStatus == ReviewStatus.CONFIRMED || item.reviewStatus == ReviewStatus.AUTO_PROCESSED
    val isNeedsAttention = item.reviewStatus == ReviewStatus.NEEDS_ATTENTION
    val isDismissed = item.reviewStatus == ReviewStatus.DISMISSED

    // Local account selection state for uncertain transactions
    var selectedAccountId by remember(item.id, item.matchedRecordId) {
        mutableStateOf(item.matchedRecordId ?: "")
    }
    var showAccountDropdown by remember { mutableStateOf(false) }
    var showCardMenu by remember { mutableStateOf(false) }
    var showSnippet by remember { mutableStateOf(false) }

    val activeCards = remember(cards) { cards.filter { !it.isArchived } }
    val activeBankAccounts = remember(bankAccounts) {
        bankAccounts.filter { it.category == com.creditcardmanager.app.domain.model.FinancialCategory.BANK_ACCOUNT && !it.isArchived }
    }

    val selectedCard = remember(selectedAccountId, activeCards) {
        activeCards.firstOrNull { it.id == selectedAccountId }
    }
    val selectedBank = remember(selectedAccountId, activeBankAccounts) {
        activeBankAccounts.firstOrNull { it.id == selectedAccountId }
    }

    val isAccountAssigned = selectedCard != null || selectedBank != null

    val borderColor = when {
        isSelected -> KapturePrimaryPurple
        isConfirmed -> Emerald500.copy(alpha = 0.35f)
        isNeedsAttention -> Amber500.copy(alpha = 0.55f)
        else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.18f)
    }

    val containerBg = when {
        isSelected -> KapturePrimaryPurple.copy(alpha = 0.08f)
        isConfirmed -> MaterialTheme.colorScheme.surface
        isNeedsAttention -> Amber500.copy(alpha = 0.03f)
        else -> MaterialTheme.colorScheme.surface
    }

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = containerBg,
        border = BorderStroke(if (isSelected || isNeedsAttention) 1.5.dp else 1.dp, borderColor),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = isSelectionMode, onClick = onToggleSelect)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {

            // 1. Header: Avatar + Title & Transaction Type Badge + Overflow Menu
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (isSelectionMode) {
                    Checkbox(
                        checked = isSelected,
                        onCheckedChange = { onToggleSelect() },
                        colors = CheckboxDefaults.colors(
                            checkedColor = KapturePrimaryPurple,
                            checkmarkColor = Color.White
                        )
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                }

                // Official Bank Logo or Category Avatar
                OfficialBankLogo(
                    bankName = item.institutionOrBank,
                    modifier = Modifier.size(36.dp)
                )

                Spacer(modifier = Modifier.width(10.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = item.title.ifBlank { if (item.isCreditCardTransaction) "Credit Card Transaction" else "Bank Transaction" },
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )

                        // Transaction Type Pill
                        TransactionTypeChip(
                            transactionType = item.transactionType,
                            isIncomeOrCredit = item.isIncomeOrCredit,
                            isCreditCard = item.isCreditCardTransaction
                        )
                    }

                    val dateStr = remember(item.timestamp) {
                        SimpleDateFormat("MMM dd, yyyy • hh:mm a", Locale.getDefault()).format(Date(item.timestamp))
                    }
                    Text(
                        text = dateStr,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                // Overflow Actions Menu
                if (!isSelectionMode) {
                    Box {
                        IconButton(
                            onClick = { showCardMenu = true },
                            modifier = Modifier.size(28.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.MoreVert,
                                contentDescription = "More Options",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        DropdownMenu(
                            expanded = showCardMenu,
                            onDismissRequest = { showCardMenu = false },
                            modifier = Modifier.heightIn(max = 280.dp)
                        ) {
                            DropdownMenuItem(
                                text = { Text(if (showSnippet) "Hide Source Message" else "View Source Message") },
                                onClick = {
                                    showCardMenu = false
                                    showSnippet = !showSnippet
                                },
                                leadingIcon = {
                                    Icon(Icons.Default.Info, contentDescription = null, tint = ElectricBlue)
                                }
                            )
                            if (isDismissed) {
                                DropdownMenuItem(
                                    text = { Text("Restore to Queue") },
                                    onClick = {
                                        showCardMenu = false
                                        onRestore()
                                    },
                                    leadingIcon = {
                                        Icon(Icons.Default.Restore, contentDescription = null, tint = Emerald500)
                                    }
                                )
                            } else {
                                DropdownMenuItem(
                                    text = { Text("Dismiss") },
                                    onClick = {
                                        showCardMenu = false
                                        onDismiss()
                                    },
                                    leadingIcon = {
                                        Icon(Icons.Default.Close, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                )
                            }
                            HorizontalDivider()
                            DropdownMenuItem(
                                text = { Text("Delete Alert", color = MaterialTheme.colorScheme.error) },
                                onClick = {
                                    showCardMenu = false
                                    onDelete()
                                },
                                leadingIcon = {
                                    Icon(Icons.Default.Delete, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                                }
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // 2. Amount Row + Review Status Badge
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                val formattedAmount = remember(item.amountMinor, item.currencyCode) {
                    if (item.amountMinor != null) CurrencyFormatter.format(item.amountMinor, item.currencyCode) else "₹0.00"
                }
                val isCredit = item.isIncomeOrCredit
                val prefix = if (isCredit) "+ " else "- "
                val amountColor = if (isCredit) Emerald500 else MaterialTheme.colorScheme.onSurface

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "$prefix$formattedAmount",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = amountColor
                    )
                }

                // Status Badge
                when {
                    isConfirmed -> {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = Emerald500.copy(alpha = 0.12f),
                            border = BorderStroke(1.dp, Emerald500.copy(alpha = 0.3f))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Emerald500, modifier = Modifier.size(13.dp))
                                Text("Confirmed", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Emerald500)
                            }
                        }
                    }
                    isNeedsAttention -> {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = Amber500.copy(alpha = 0.15f),
                            border = BorderStroke(1.dp, Amber500.copy(alpha = 0.4f))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(Icons.Default.Warning, contentDescription = null, tint = Amber500, modifier = Modifier.size(13.dp))
                                Text("Needs Attention", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Amber500)
                            }
                        }
                    }
                    else -> {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = KapturePrimaryPurple.copy(alpha = 0.12f),
                            border = BorderStroke(1.dp, KapturePrimaryPurple.copy(alpha = 0.3f))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(Icons.Default.Check, contentDescription = null, tint = KapturePrimaryPurple, modifier = Modifier.size(13.dp))
                                Text("Pending Review", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = KapturePrimaryPurple)
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // 3. Account Identification & Selection Section
            if (isConfirmed || (!isNeedsAttention && isAccountAssigned)) {
                // Confidently Matched / Confirmed Account Pill
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.12f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = if (item.isCreditCardTransaction) Icons.Default.CreditCard else Icons.Default.AccountBalance,
                                contentDescription = null,
                                tint = if (item.isCreditCardTransaction) KapturePrimaryPurple else ElectricBlue,
                                modifier = Modifier.size(16.dp)
                            )
                            val accountLabel = when {
                                item.isCreditCardTransaction -> selectedCard?.let { "${it.bankName} Credit Card •••• ${it.lastFourDigits}" } ?: item.subtitle
                                else -> selectedBank?.let { "${it.institutionOrIssuer} Bank Account •••• ${it.accountNumberMasked?.takeLast(4)}" } ?: item.subtitle
                            }
                            Text(
                                text = accountLabel,
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        if (!isConfirmed) {
                            TextButton(
                                onClick = { showAccountDropdown = true },
                                contentPadding = PaddingValues(horizontal = 6.dp, vertical = 0.dp),
                                modifier = Modifier.height(28.dp)
                            ) {
                                Text("Change", fontSize = 11.sp, color = KapturePrimaryPurple, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            } else {
                // Uncertain Account Section: Display reason + Highlighted Dropdown
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Amber500.copy(alpha = 0.08f),
                    border = BorderStroke(1.dp, Amber500.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(Icons.Default.Warning, contentDescription = null, tint = Amber500, modifier = Modifier.size(15.dp))
                            Text(
                                text = item.reviewReason ?: "Account could not be identified confidently",
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        // Account Selection Dropdown Box
                        Box(modifier = Modifier.fillMaxWidth()) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.2.dp, if (isAccountAssigned) KapturePrimaryPurple else Amber500),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { showAccountDropdown = true }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(
                                            imageVector = if (selectedCard != null) Icons.Default.CreditCard else if (selectedBank != null) Icons.Default.AccountBalance else if (item.isCreditCardTransaction) Icons.Default.CreditCard else Icons.Default.AccountBalance,
                                            contentDescription = null,
                                            tint = if (isAccountAssigned) KapturePrimaryPurple else Amber500,
                                            modifier = Modifier.size(16.dp)
                                        )

                                        val selectedLabel = when {
                                            selectedCard != null -> "${selectedCard.nickname} (${selectedCard.bankName} •••• ${selectedCard.lastFourDigits})"
                                            selectedBank != null -> "${selectedBank.accountName} (${selectedBank.institutionOrIssuer} •••• ${selectedBank.accountNumberMasked?.takeLast(4)})"
                                            item.isCreditCardTransaction -> "Select Credit Card"
                                            item.reviewReason?.contains("Account", ignoreCase = true) == true -> "Select Account"
                                            else -> "Select Bank Account"
                                        }

                                        Text(
                                            text = selectedLabel,
                                            style = MaterialTheme.typography.bodySmall,
                                            fontWeight = if (isAccountAssigned) FontWeight.Bold else FontWeight.Medium,
                                            color = if (isAccountAssigned) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }

                                    Icon(
                                        imageVector = Icons.Default.ArrowDropDown,
                                        contentDescription = "Expand account selection",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }

                            // Dropdown Menu for Account Selection
                            DropdownMenu(
                                expanded = showAccountDropdown,
                                onDismissRequest = { showAccountDropdown = false },
                                modifier = Modifier.fillMaxWidth(0.85f).heightIn(max = 340.dp)
                            ) {
                                if (item.isCreditCardTransaction) {
                                    Text(
                                        text = "Your Credit Cards",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                    )
                                    if (activeCards.isEmpty()) {
                                        DropdownMenuItem(
                                            text = { Text("No saved credit cards", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant) },
                                            onClick = { showAccountDropdown = false }
                                        )
                                    } else {
                                        activeCards.forEach { card ->
                                            DropdownMenuItem(
                                                text = {
                                                    Column {
                                                        Text(card.nickname, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                                        Text("${card.bankName} •••• ${card.lastFourDigits}", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                                    }
                                                },
                                                onClick = {
                                                    selectedAccountId = card.id
                                                    showAccountDropdown = false
                                                },
                                                leadingIcon = {
                                                    OfficialBankLogo(bankName = card.bankName, modifier = Modifier.size(24.dp))
                                                }
                                            )
                                        }
                                    }
                                    DropdownMenuItem(
                                        text = { Text("+ Add New Credit Card", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = KapturePrimaryPurple) },
                                        onClick = {
                                            showAccountDropdown = false
                                            onAddNewCardClick(item.institutionOrBank, item.accountOrCardSuffix)
                                        },
                                        leadingIcon = {
                                            Icon(Icons.Default.Add, contentDescription = null, tint = KapturePrimaryPurple, modifier = Modifier.size(18.dp))
                                        }
                                    )
                                    if (activeBankAccounts.isNotEmpty()) {
                                        HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                                        Text(
                                            text = "Your Bank Accounts",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                        )
                                        activeBankAccounts.forEach { acc ->
                                            DropdownMenuItem(
                                                text = {
                                                    Column {
                                                        Text(acc.accountName, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                                        Text("${acc.institutionOrIssuer} •••• ${acc.accountNumberMasked?.takeLast(4)}", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                                    }
                                                },
                                                onClick = {
                                                    selectedAccountId = acc.id
                                                    showAccountDropdown = false
                                                },
                                                leadingIcon = {
                                                    OfficialBankLogo(bankName = acc.institutionOrIssuer, modifier = Modifier.size(24.dp))
                                                }
                                            )
                                        }
                                    }
                                } else {
                                    Text(
                                        text = "Your Bank Accounts",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                    )
                                    if (activeBankAccounts.isEmpty()) {
                                        DropdownMenuItem(
                                            text = { Text("No saved bank accounts", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant) },
                                            onClick = { showAccountDropdown = false }
                                        )
                                    } else {
                                        activeBankAccounts.forEach { acc ->
                                            DropdownMenuItem(
                                                text = {
                                                    Column {
                                                        Text(acc.accountName, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                                        Text("${acc.institutionOrIssuer} •••• ${acc.accountNumberMasked?.takeLast(4)}", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                                    }
                                                },
                                                onClick = {
                                                    selectedAccountId = acc.id
                                                    showAccountDropdown = false
                                                },
                                                leadingIcon = {
                                                    OfficialBankLogo(bankName = acc.institutionOrIssuer, modifier = Modifier.size(24.dp))
                                                }
                                            )
                                        }
                                    }
                                    DropdownMenuItem(
                                        text = { Text("+ Add New Bank Account", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = ElectricBlue) },
                                        onClick = {
                                            showAccountDropdown = false
                                            onAddNewBankAccountClick(item)
                                        },
                                        leadingIcon = {
                                            Icon(Icons.Default.Add, contentDescription = null, tint = ElectricBlue, modifier = Modifier.size(18.dp))
                                        }
                                    )
                                    if (activeCards.isNotEmpty()) {
                                        HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                                        Text(
                                            text = "Your Credit Cards",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                        )
                                        activeCards.forEach { card ->
                                            DropdownMenuItem(
                                                text = {
                                                    Column {
                                                        Text(card.nickname, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                                        Text("${card.bankName} •••• ${card.lastFourDigits}", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                                    }
                                                },
                                                onClick = {
                                                    selectedAccountId = card.id
                                                    showAccountDropdown = false
                                                },
                                                leadingIcon = {
                                                    OfficialBankLogo(bankName = card.bankName, modifier = Modifier.size(24.dp))
                                                }
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 4. Expandable Source Message Snippet
            AnimatedVisibility(visible = showSnippet) {
                Column(modifier = Modifier.padding(top = 8.dp)) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.12f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text(
                                text = "ORIGINAL SOURCE MESSAGE",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = item.rawSnippet.ifBlank { item.explanation },
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 11.sp
                                ),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // 5. Actions Row (Confirm Account / Save / Dismiss)
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.End
            ) {
                if (isConfirmed) {
                    TextButton(
                        onClick = onDismiss,
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Icon(Icons.Default.Close, contentDescription = null, modifier = Modifier.size(14.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Remove from Review", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                } else {
                    OutlinedButton(
                        onClick = onDismiss,
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        modifier = Modifier.height(36.dp)
                    ) {
                        Text("Dismiss", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    if (isNeedsAttention) {
                        // Confirm selected account
                        Button(
                            onClick = {
                                if (isAccountAssigned) {
                                    val accId = selectedAccountId
                                    val isCard = selectedCard != null
                                    val accName = if (isCard) {
                                        selectedCard?.let { "${it.bankName} Credit Card •••• ${it.lastFourDigits}" } ?: ""
                                    } else {
                                        selectedBank?.let { "${it.institutionOrIssuer} Bank Account •••• ${it.accountNumberMasked?.takeLast(4)}" } ?: ""
                                    }
                                    onConfirmWithAccount(accId, accName, isCard)
                                } else {
                                    showAccountDropdown = true
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = if (isAccountAssigned) KapturePrimaryPurple else Amber500),
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                            modifier = Modifier.height(36.dp)
                        ) {
                            Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (isAccountAssigned) "Confirm Account" else "Select Account",
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp
                            )
                        }
                    } else {
                        // Confidently matched transaction
                        Button(
                            onClick = onQuickConfirm,
                            colors = ButtonDefaults.buttonColors(containerColor = KapturePrimaryPurple),
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                            modifier = Modifier.height(36.dp)
                        ) {
                            Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Confirm & Save", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TransactionTypeChip(
    transactionType: TransactionType?,
    isIncomeOrCredit: Boolean,
    isCreditCard: Boolean
) {
    val (label, bgColor, textColor) = when (transactionType) {
        TransactionType.PAYMENT -> Triple("Bill Payment", Emerald500.copy(alpha = 0.15f), Emerald500)
        TransactionType.CASHBACK -> Triple("Cashback", Emerald500.copy(alpha = 0.15f), Emerald500)
        TransactionType.REFUND, TransactionType.REVERSAL -> Triple("Refund", Emerald500.copy(alpha = 0.15f), Emerald500)
        TransactionType.EMI_INSTALLMENT -> Triple("EMI", Indigo500.copy(alpha = 0.15f), Indigo500)
        TransactionType.ANNUAL_FEE, TransactionType.CARD_FEE -> Triple("Fee", Rose500.copy(alpha = 0.15f), Rose500)
        TransactionType.INTEREST_CHARGE -> Triple("Interest", Amber500.copy(alpha = 0.15f), Amber500)
        TransactionType.CASH_ADVANCE -> Triple("ATM Cash", Rose500.copy(alpha = 0.15f), Rose500)
        TransactionType.TRANSFER -> Triple("Transfer", ElectricBlue.copy(alpha = 0.15f), ElectricBlue)
        else -> if (isIncomeOrCredit) {
            Triple("Credit", Emerald500.copy(alpha = 0.15f), Emerald500)
        } else if (isCreditCard) {
            Triple("Card Spend", KapturePrimaryPurple.copy(alpha = 0.12f), KapturePrimaryPurple)
        } else {
            Triple("Bank Debit", ElectricBlue.copy(alpha = 0.12f), ElectricBlue)
        }
    }

    Surface(
        shape = RoundedCornerShape(6.dp),
        color = bgColor
    ) {
        Text(
            text = label,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            color = textColor,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
        )
    }
}
