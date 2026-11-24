package com.creditcardmanager.app.ui.screens.finance

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.creditcardmanager.app.domain.model.FinancialCategory
import com.creditcardmanager.app.ui.util.AppHapticFeedback
import com.creditcardmanager.app.ui.viewmodel.AppViewModel

/**
 * Financial Account Detection Preferences Bottom Sheet
 * Standard-height bottom sheet popup with clean enable/disable toggles
 * for Bank Accounts, Credit Cards, Wallets, Deposits/Schemes, Investments, and Loans/Assets.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FinancialAccountDetectionPreferencesBottomSheet(
    viewModel: AppViewModel,
    onDismissRequest: () -> Unit,
    onNavigateToDetails: (() -> Unit)? = null,
    onTriggerCategoryScan: ((FinancialCategory) -> Unit)? = null
) {
    val view = LocalView.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = false)

    val isCreditCardDetectionEnabled by viewModel.isCreditCardDetectionEnabled.collectAsState()
    val isBankAccountDetectionEnabled by viewModel.isBankAccountDetectionEnabled.collectAsState()
    val isWalletDetectionEnabled by viewModel.isWalletDetectionEnabled.collectAsState()
    val isDepositDetectionEnabled by viewModel.isDepositDetectionEnabled.collectAsState()
    val isInvestmentDetectionEnabled by viewModel.isInvestmentDetectionEnabled.collectAsState()
    val isOtherDetectionEnabled by viewModel.isOtherDetectionEnabled.collectAsState()

    val purplePrimary = Color(0xFF8B5CF6)
    val textPrimary = MaterialTheme.colorScheme.onSurface
    val textSecondary = MaterialTheme.colorScheme.onSurfaceVariant
    val cardBorderColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)

    ModalBottomSheet(
        onDismissRequest = onDismissRequest,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Header with Title, Subtitle, and Close 'X' button
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Financial Account Detection",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = textPrimary
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Enable or disable automatic discovery per category",
                        fontSize = 12.5.sp,
                        color = textSecondary,
                        lineHeight = 16.sp
                    )
                }

                IconButton(
                    onClick = onDismissRequest,
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Close",
                        tint = textSecondary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            // Clean Unified Toggle Container
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)),
                border = BorderStroke(1.dp, cardBorderColor)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 6.dp)
                ) {
                    // 1. Bank Accounts
                    DetectionToggleRow(
                        icon = Icons.Outlined.AccountBalance,
                        iconColor = Color(0xFF8B5CF6),
                        iconBg = Color(0xFF8B5CF6).copy(alpha = 0.12f),
                        title = "Bank Accounts",
                        subtitle = "Accounts, balances & banking alerts",
                        checked = isBankAccountDetectionEnabled,
                        onCheckedChange = { enable ->
                            AppHapticFeedback.performClick(view)
                            viewModel.setBankAccountDetectionEnabled(enable)
                        }
                    )

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.2f))

                    // 2. Credit Cards
                    DetectionToggleRow(
                        icon = Icons.Outlined.CreditCard,
                        iconColor = Color(0xFF0284C7),
                        iconBg = Color(0xFF0284C7).copy(alpha = 0.12f),
                        title = "Credit Cards",
                        subtitle = "Cards, limits & statement dates",
                        checked = isCreditCardDetectionEnabled,
                        onCheckedChange = { enable ->
                            AppHapticFeedback.performClick(view)
                            viewModel.setCreditCardDetectionEnabled(enable)
                        }
                    )

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.2f))

                    // 3. Digital Wallets
                    DetectionToggleRow(
                        icon = Icons.Outlined.AccountBalanceWallet,
                        iconColor = Color(0xFF06B6D4),
                        iconBg = Color(0xFF06B6D4).copy(alpha = 0.12f),
                        title = "Digital Wallets",
                        subtitle = "Paytm, Amazon Pay & wallet alerts",
                        checked = isWalletDetectionEnabled,
                        onCheckedChange = { enable ->
                            AppHapticFeedback.performClick(view)
                            viewModel.setWalletDetectionEnabled(enable)
                        }
                    )

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.2f))

                    // 4. Fixed Deposits & Govt Schemes
                    DetectionToggleRow(
                        icon = Icons.Outlined.Savings,
                        iconColor = Color(0xFF16A34A),
                        iconBg = Color(0xFF16A34A).copy(alpha = 0.12f),
                        title = "Fixed Deposits & Schemes",
                        subtitle = "Term deposits, PPF, EPF & NPS",
                        checked = isDepositDetectionEnabled,
                        onCheckedChange = { enable ->
                            AppHapticFeedback.performClick(view)
                            viewModel.setDepositDetectionEnabled(enable)
                        }
                    )

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.2f))

                    // 5. Investments & Gold
                    DetectionToggleRow(
                        icon = Icons.AutoMirrored.Filled.TrendingUp,
                        iconColor = Color(0xFF8B5CF6),
                        iconBg = Color(0xFF8B5CF6).copy(alpha = 0.12f),
                        title = "Investments & Gold",
                        subtitle = "Mutual funds, Demat & gold holdings",
                        checked = isInvestmentDetectionEnabled,
                        onCheckedChange = { enable ->
                            AppHapticFeedback.performClick(view)
                            viewModel.setInvestmentDetectionEnabled(enable)
                        }
                    )

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.2f))

                    // 6. Other Assets & Liabilities
                    DetectionToggleRow(
                        icon = Icons.AutoMirrored.Outlined.ReceiptLong,
                        iconColor = Color(0xFFE11D48),
                        iconBg = Color(0xFFE11D48).copy(alpha = 0.12f),
                        title = "Loans, Assets & Insurance",
                        subtitle = "Loans, EMI alerts & insurance policies",
                        checked = isOtherDetectionEnabled,
                        onCheckedChange = { enable ->
                            AppHapticFeedback.performClick(view)
                            viewModel.setOtherDetectionEnabled(enable)
                        }
                    )
                }
            }

            // Info note
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = purplePrimary.copy(alpha = 0.08f),
                border = BorderStroke(1.dp, purplePrimary.copy(alpha = 0.2f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Info,
                        contentDescription = null,
                        tint = purplePrimary,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "Disabling any category will pause its background discovery without removing existing records.",
                        fontSize = 11.5.sp,
                        color = textSecondary,
                        lineHeight = 15.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun DetectionToggleRow(
    icon: ImageVector,
    iconColor: Color,
    iconBg: Color,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    val textPrimary = MaterialTheme.colorScheme.onSurface
    val textSecondary = MaterialTheme.colorScheme.onSurfaceVariant
    val purplePrimary = Color(0xFF8B5CF6)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f)
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(iconBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconColor,
                    modifier = Modifier.size(18.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = title,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp,
                    color = textPrimary
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    fontSize = 11.5.sp,
                    color = textSecondary,
                    lineHeight = 15.sp
                )
            }
        }
        Spacer(modifier = Modifier.width(8.dp))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = purplePrimary
            )
        )
    }
}
