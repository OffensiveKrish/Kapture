package com.creditcardmanager.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Payment
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.CreditCard
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Payment
import androidx.compose.material.icons.outlined.Receipt
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.ui.graphics.luminance
import com.creditcardmanager.app.ui.theme.*
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.material.icons.filled.Home
import com.creditcardmanager.app.ui.navigation.Screen
import com.creditcardmanager.app.ui.theme.Amber500
import com.creditcardmanager.app.ui.theme.ElectricBlue
import com.creditcardmanager.app.ui.theme.Emerald500
import com.creditcardmanager.app.ui.theme.Purple500
import com.creditcardmanager.app.ui.theme.Rose500
import com.creditcardmanager.app.ui.theme.KaptureSectionHeader

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppTopBar(
    title: String,
    onBackClick: (() -> Unit)? = null,
    actions: @Composable () -> Unit = {}
) {
    TopAppBar(
        title = {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        },
        navigationIcon = {
            if (onBackClick != null) {
                IconButton(onClick = onBackClick) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back"
                    )
                }
            }
        },
        actions = { actions() },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.background,
            titleContentColor = MaterialTheme.colorScheme.onBackground
        )
    )
}

private data class NavigationItemData(
    val label: String,
    val route: String,
    val selected: Boolean,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val color: Color
)

@Composable
fun SectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    action: @Composable (() -> Unit)? = null
) {
    KaptureSectionHeader(
        title = title,
        modifier = modifier,
        subtitle = subtitle,
        action = action
    )
}

@Composable
fun AppBottomBar(
    currentRoute: String?,
    onNavigate: (String) -> Unit
) {
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    val activeBrandColor = MaterialTheme.colorScheme.primary
    val inactiveColor = if (isDark) Color(0xFF94A3B8) else Color(0xFF64748B)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 8.dp,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 4.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceAround,
                verticalAlignment = Alignment.CenterVertically
            ) {
                val items = listOf(
                    // 1. Home
                    NavigationItemData(
                        label = "Home",
                        route = Screen.Dashboard.route,
                        selected = currentRoute == Screen.Dashboard.route,
                        selectedIcon = Icons.Filled.Home,
                        unselectedIcon = Icons.Outlined.Home,
                        color = activeBrandColor
                    ),
                    // 2. Transactions
                    NavigationItemData(
                        label = "Transactions",
                        route = Screen.TransactionHistory.createRoute(),
                        selected = currentRoute?.startsWith("transactions") == true ||
                                currentRoute?.startsWith("payments") == true ||
                                currentRoute?.startsWith("payment_details") == true ||
                                currentRoute?.startsWith("transaction_details") == true ||
                                currentRoute?.startsWith("unified_inbox") == true ||
                                currentRoute?.startsWith("detected_transactions") == true ||
                                currentRoute?.startsWith("detected_statements") == true ||
                                currentRoute?.startsWith("detected_accounts") == true,
                        selectedIcon = Icons.Filled.Receipt,
                        unselectedIcon = Icons.Outlined.Receipt,
                        color = activeBrandColor
                    ),
                    // 3. Insights
                    NavigationItemData(
                        label = "Insights",
                        route = Screen.Reports.route,
                        selected = currentRoute == Screen.Reports.route ||
                                currentRoute?.startsWith("reconciliation") == true ||
                                currentRoute?.startsWith("fee_waiver") == true ||
                                currentRoute?.startsWith("credit_limit_monitor") == true ||
                                currentRoute?.startsWith("interest_rate_compare") == true ||
                                currentRoute?.startsWith("interest_free_sort") == true,
                        selectedIcon = Icons.Filled.BarChart,
                        unselectedIcon = Icons.Outlined.BarChart,
                        color = activeBrandColor
                    ),
                    // 4. Accounts (Credit Card & Bank Account Management)
                    NavigationItemData(
                        label = "Accounts",
                        route = Screen.MyCards.route,
                        selected = currentRoute == Screen.MyCards.route ||
                                (currentRoute?.startsWith("card_details") == true) ||
                                (currentRoute?.startsWith("billing_cycle") == true) ||
                                (currentRoute?.startsWith("statement") == true) ||
                                (currentRoute?.startsWith("settlement") == true) ||
                                currentRoute == Screen.BankAccounts.route ||
                                (currentRoute?.startsWith("bank_account") == true) ||
                                currentRoute == Screen.WalletsModule.route ||
                                currentRoute == Screen.DepositsSchemesModule.route ||
                                currentRoute == Screen.InvestmentsGoldModule.route ||
                                currentRoute == Screen.OtherAssetsLiabilitiesModule.route,
                        selectedIcon = Icons.Filled.AccountBalanceWallet,
                        unselectedIcon = Icons.Outlined.AccountBalanceWallet,
                        color = activeBrandColor
                    ),
                    // 5. Settings
                    NavigationItemData(
                        label = "Settings",
                        route = Screen.Settings.route,
                        selected = currentRoute == Screen.Settings.route ||
                                currentRoute == Screen.Profile.route ||
                                currentRoute == Screen.GoogleAccount.route ||
                                currentRoute == Screen.GmailSync.route ||
                                (currentRoute?.startsWith("settings") == true) ||
                                (currentRoute?.endsWith("_settings") == true) ||
                                currentRoute == Screen.FinancialDetails.route ||
                                currentRoute == Screen.FinancialAccountDetection.route ||
                                (currentRoute?.startsWith("financial_") == true) ||
                                currentRoute == Screen.AutoTrackTransactions.route ||
                                currentRoute == Screen.BackgroundReliability.route ||
                                currentRoute == Screen.SyncStatus.route ||
                                currentRoute == Screen.DataManagement.route ||
                                currentRoute == Screen.Trash.route ||
                                currentRoute == Screen.HelpGuide.route ||
                                currentRoute == Screen.About.route ||
                                currentRoute == Screen.NotificationsCenter.route ||
                                currentRoute == Screen.Reminders.route ||
                                currentRoute == Screen.ReminderSettings.route ||
                                currentRoute == Screen.Categories.route ||
                                (currentRoute?.startsWith("recurring") == true) ||
                                currentRoute == Screen.Backup.route ||
                                currentRoute == Screen.Restore.route ||
                                currentRoute == Screen.ExportData.route ||
                                currentRoute == Screen.ImportData.route ||
                                
                                currentRoute == Screen.AutomationSettings.route ||
                                currentRoute == Screen.PartnerRecoverySettings.route ||
                                currentRoute == Screen.MaintenanceReconciliationSettings.route ||
                                (currentRoute?.startsWith("data_") == true) ||
                                (currentRoute?.startsWith("backup") == true) ||
                                (currentRoute?.startsWith("restore") == true),
                        selectedIcon = Icons.Filled.Settings,
                        unselectedIcon = Icons.Outlined.Settings,
                        color = activeBrandColor
                    )
                )

                items.forEach { item ->
                    KaptureBottomNavigationItem(
                        item = item,
                        isDark = isDark,
                        inactiveColor = inactiveColor,
                        onClick = { onNavigate(item.route) }
                    )
                }
            }
        }
    }
}

@Composable
private fun RowScope.KaptureBottomNavigationItem(
    item: NavigationItemData,
    isDark: Boolean,
    inactiveColor: Color,
    onClick: () -> Unit
) {
    val activeBgColor = if (isDark) {
        Color(0xFF7938F5) // Solid vibrant purple in dark theme
    } else {
        Color(0xFFEDE4FF) // Soft light purple in light theme
    }
    val activeIconTint = if (isDark) {
        Color.White
    } else {
        Color(0xFF7938F5)
    }

    val icon = if (item.selected) item.selectedIcon else item.unselectedIcon
    val iconTint = if (item.selected) activeIconTint else inactiveColor
    val labelColor = if (item.selected) {
        if (isDark) Color(0xFFA78BFA) else Color(0xFF7938F5)
    } else {
        inactiveColor
    }

    Column(
        modifier = Modifier
            .weight(1f)
            .clip(RoundedCornerShape(16.dp))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick
            )
            .padding(vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .defaultMinSize(minWidth = 46.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(
                    if (item.selected) activeBgColor else Color.Transparent
                )
                .padding(horizontal = 12.dp, vertical = 4.dp),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = item.label,
                tint = iconTint,
                modifier = Modifier.size(22.dp)
            )
        }
        Spacer(modifier = Modifier.height(3.dp))
        Text(
            text = item.label,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = if (item.selected) FontWeight.Bold else FontWeight.Medium,
            color = labelColor,
            fontSize = 10.5.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun EmptyStateView(
    icon: ImageVector,
    title: String,
    description: String,
    actionButtonText: String? = null,
    onActionClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(72.dp)
                .clip(CircleShape)
                .background(
                    if (isDark) Color(0xFF1E1B4B) else Color(0xFFF3E8FF)
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(36.dp)
            )
        }
        Spacer(modifier = Modifier.height(18.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = description,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
        if (actionButtonText != null && onActionClick != null) {
            Spacer(modifier = Modifier.height(20.dp))
            Button(
                onClick = onActionClick,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                modifier = Modifier.defaultMinSize(minHeight = 46.dp)
            ) {
                Text(actionButtonText, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

/**
 * Standard Kapture Bottom Sheet Container conforming to design specifications:
 * - Rounded top corners (28.dp)
 * - Container color adapts to Light / Dark themes
 * - Theme-matched drag handle
 * - Edge-to-edge navigation insets protection
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KaptureBottomSheet(
    onDismissRequest: () -> Unit,
    title: String? = null,
    subtitle: String? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f

    ModalBottomSheet(
        onDismissRequest = onDismissRequest,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        containerColor = if (isDark) KaptureDarkCard else KaptureLightCard,
        contentColor = if (isDark) KaptureDarkTextPrimary else KaptureLightTextPrimary,
        dragHandle = {
            BottomSheetDefaults.DragHandle(
                color = if (isDark) Color(0xFF3B4168) else Color(0xFFD4CCEA)
            )
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 24.dp, vertical = 8.dp)
        ) {
            if (title != null) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = if (isDark) KaptureDarkTextPrimary else KaptureLightTextPrimary
                )
                if (subtitle != null) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (isDark) KaptureDarkTextMuted else KaptureLightTextMuted
                    )
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
            content()
        }
    }
}

/**
 * Standard Kapture Confirmation Bottom Sheet:
 * Replaces centered AlertDialogs with modern, thumb-friendly bottom sheets.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KaptureConfirmationSheet(
    title: String,
    message: String,
    confirmText: String = "Confirm",
    dismissText: String = "Cancel",
    isDestructive: Boolean = false,
    icon: ImageVector? = null,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        containerColor = if (isDark) KaptureDarkCard else KaptureLightCard,
        contentColor = if (isDark) KaptureDarkTextPrimary else KaptureLightTextPrimary,
        dragHandle = {
            BottomSheetDefaults.DragHandle(
                color = if (isDark) Color(0xFF3B4168) else Color(0xFFD4CCEA)
            )
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 24.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            val badgeIcon = icon ?: if (isDestructive) androidx.compose.material.icons.Icons.Default.Delete else androidx.compose.material.icons.Icons.Default.Warning
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(
                        if (isDestructive) KaptureRedError.copy(alpha = 0.12f) else KapturePrimaryPurple.copy(alpha = 0.12f)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = badgeIcon,
                    contentDescription = null,
                    tint = if (isDestructive) KaptureRedError else KapturePrimaryPurple,
                    modifier = Modifier.size(28.dp)
                )
            }
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = if (isDark) KaptureDarkTextPrimary else KaptureLightTextPrimary,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = if (isDark) KaptureDarkTextMuted else KaptureLightTextMuted,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(24.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, if (isDark) KaptureDarkCardBorder else KaptureLightCardBorder),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = if (isDark) KaptureDarkTextPrimary else KaptureLightTextPrimary
                    )
                ) {
                    Text(dismissText, fontWeight = FontWeight.SemiBold)
                }
                Button(
                    onClick = onConfirm,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isDestructive) KaptureRedError else KapturePrimaryPurple,
                        contentColor = Color.White
                    )
                ) {
                    Text(confirmText, fontWeight = FontWeight.Bold)
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

@Composable
fun ConfirmDeleteDialog(
    title: String,
    message: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    // Delegates to KaptureConfirmationSheet for modern bottom-sheet UX
    KaptureConfirmationSheet(
        title = title,
        message = message,
        confirmText = "Delete",
        dismissText = "Cancel",
        isDestructive = true,
        icon = androidx.compose.material.icons.Icons.Default.Delete,
        onConfirm = onConfirm,
        onDismiss = onDismiss
    )
}
