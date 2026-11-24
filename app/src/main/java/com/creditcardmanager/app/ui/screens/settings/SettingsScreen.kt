package com.creditcardmanager.app.ui.screens.settings

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.creditcardmanager.app.BuildConfig
import com.creditcardmanager.app.ui.components.AppTopBar
import com.creditcardmanager.app.ui.components.KaptureBottomSheet
import com.creditcardmanager.app.ui.components.KaptureConfirmationSheet
import com.creditcardmanager.app.ui.navigation.Screen
import com.creditcardmanager.app.ui.theme.*
import com.creditcardmanager.app.ui.viewmodel.AppViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    viewModel: AppViewModel,
    onLaunchGoogleSignIn: (includeGmail: Boolean) -> Unit = {},
    onNavigate: (String) -> Unit
) {
    val context = LocalContext.current
    val showDecimalDigits by viewModel.showDecimalDigits.collectAsState()
    val hapticFeedbackEnabled by viewModel.hapticFeedbackEnabled.collectAsState()
    val autoTagLocation by viewModel.autoTagLocation.collectAsState()
    val businessModeEnabled by viewModel.businessModeEnabled.collectAsState()
    val hideAmountsMode by viewModel.hideAmountsMode.collectAsState()
    val userProfile by viewModel.userProfile.collectAsState()
    val isPersonalFinanceEnabled by viewModel.isPersonalFinanceEnabled.collectAsState()
    val isFinancialVaultEnabled by viewModel.isFinancialVaultEnabled.collectAsState()

    var showSignOutConfirmDialog by remember { mutableStateOf(false) }
    var showFinanceInstructionDialog by remember { mutableStateOf(false) }
    var showVaultInstructionDialog by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // ─── Header: Settings & Sign In matching authoritative screenshot ───
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp, bottom = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Settings",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )

                if (userProfile != null) {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = Color(0xFF2563EB).copy(alpha = 0.12f),
                        border = BorderStroke(1.dp, Color(0xFF2563EB).copy(alpha = 0.35f)),
                        modifier = Modifier.clickable { onNavigate(Screen.Profile.route) }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.AccountCircle,
                                contentDescription = "Profile",
                                tint = Color(0xFF2563EB),
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = userProfile?.displayName?.split(" ")?.firstOrNull() ?: "Profile",
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF2563EB)
                            )
                        }
                    }
                } else {
                    Button(
                        onClick = { onLaunchGoogleSignIn(false) },
                        shape = RoundedCornerShape(18.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2563EB)),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                        modifier = Modifier.height(34.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.AccountCircle,
                            contentDescription = "Sign In",
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Sign In",
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }
            }

            // ─── 1. Profile (Replaces Secure Cloud Sync, CLOUD BACKUP header removed) ───
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                SettingsCategoryNavRow(
                    icon = Icons.Outlined.Person,
                    iconTint = Color(0xFF4F46E5),
                    title = "Profile",
                    subtitle = "Manage your personal information and account details",
                    onClick = { onNavigate(Screen.Profile.route) }
                )
            }

            // ─── 2. Configuration & Features ───
            SectionHeader("CONFIGURATION & FEATURES")
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column {
                    SettingsCategoryNavRow(
                        icon = Icons.Outlined.Palette,
                        iconTint = Color(0xFF4F46E5),
                        title = "General & Appearance",
                        subtitle = "Theme, display density, font size, currency & privacy",
                        onClick = { onNavigate(Screen.GeneralAppearanceSettings.route) }
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))
                    // Change 2: Replaces Credit Cards & Billing with Financial Details
                    SettingsCategoryNavRow(
                        icon = Icons.Outlined.AccountBalance,
                        iconTint = Color(0xFF10B981),
                        title = "Financial Details",
                        subtitle = "Manage your financial accounts, cards and details",
                        onClick = { onNavigate(Screen.PersonalFinanceHub.route) }
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))
                    SettingsCategoryNavRow(
                        icon = Icons.Outlined.SmartToy,
                        iconTint = Color(0xFFF97316),
                        title = "Automations & Integrations",
                        subtitle = "SMS sync, Gmail parsing, auto-detection & status",
                        onClick = { onNavigate(Screen.AutomationSettings.route) }
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))
                    SettingsCategoryNavRow(
                        icon = Icons.Outlined.Category,
                        iconTint = Color(0xFFA855F7),
                        title = "Categories & Rules",
                        subtitle = "Custom spending buckets, keyword rules & transfer exclusions",
                        onClick = { onNavigate(Screen.CategoriesRulesSettings.route) }
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))
                    SettingsCategoryNavRow(
                        icon = Icons.Outlined.Notifications,
                        iconTint = Color(0xFFF43F5E),
                        title = "Notifications & Reminders",
                        subtitle = "Bill due alerts, upcoming statement triggers & EMI reminders",
                        onClick = { onNavigate(Screen.NotificationSettings.route) }
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))
                    SettingsCategoryNavRow(
                        icon = Icons.Outlined.Lock,
                        iconTint = Color(0xFF3B82F6),
                        title = "Privacy & Security",
                        subtitle = "Pattern & biometric lock, hide amounts, session management",
                        onClick = { onNavigate(Screen.PrivacySecuritySettings.route) }
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))
                    SettingsCategoryNavRow(
                        icon = Icons.Outlined.FolderZip,
                        iconTint = Color(0xFF14B8A6),
                        title = "Data Management",
                        subtitle = "Import CSV/PDF, export history, local backup & recycle bin",
                        onClick = { onNavigate(Screen.DataManagement.route) }
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))
                    SettingsCategoryNavRow(
                        icon = Icons.Outlined.BuildCircle,
                        iconTint = Color(0xFFF59E0B),
                        title = "Maintenance & Reconciliation",
                        subtitle = "Rebuild cycles, smart recategorize, detect duplicates & audit",
                        onClick = { onNavigate(Screen.MaintenanceReconciliationSettings.route) }
                    )
                }
            }

            // ─── 3. Quick Preferences ───
            SectionHeader("QUICK PREFERENCES")
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column {
                    SettingsToggleRow(
                        icon = Icons.Outlined.Pin,
                        title = "Show decimal digits",
                        subtitle = "Show two-decimal digits on amounts (e.g. ₹1,250.00)",
                        checked = showDecimalDigits,
                        onCheckedChange = { viewModel.setShowDecimalDigits(it) }
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))
                    SettingsToggleRow(
                        icon = Icons.Outlined.Vibration,
                        title = "Haptic Feedback",
                        subtitle = "Vibrate on button taps and card interactions",
                        checked = hapticFeedbackEnabled,
                        onCheckedChange = { viewModel.setHapticFeedbackEnabled(it) }
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))
                    SettingsToggleRow(
                        icon = Icons.Outlined.LocationOn,
                        title = "Auto-tag Location",
                        subtitle = "Record coordinates for newly logged manual entries",
                        checked = autoTagLocation,
                        onCheckedChange = { viewModel.setAutoTagLocation(it) }
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))
                    SettingsToggleRow(
                        icon = Icons.Outlined.VisibilityOff,
                        title = "Hide Amounts Mode",
                        subtitle = "Mask card balances and expenses on dashboard screens",
                        checked = hideAmountsMode,
                        onCheckedChange = { viewModel.setHideAmountsMode(it) }
                    )
                }
            }

            // ─── 4. Additional Features ───
            SectionHeader("ADDITIONAL FEATURES")
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column {
                    SettingsToggleRow(
                        icon = Icons.Outlined.AccountBalanceWallet,
                        title = "Enable Personal Finance",
                        subtitle = "Active on Home screen • Tap for instructions",
                        badge = "BETA",
                        checked = isPersonalFinanceEnabled,
                        onCheckedChange = { viewModel.setPersonalFinanceEnabled(it) },
                        onClick = { showFinanceInstructionDialog = true }
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))
                    SettingsToggleRow(
                        icon = Icons.Outlined.Lock,
                        title = "Enable Financial Vault",
                        subtitle = if (isFinancialVaultEnabled) "Active on Home screen • Tap for instructions" else "Encrypted storage for statements, policies & legacy recovery",
                        badge = "SECURE",
                        checked = isFinancialVaultEnabled,
                        onCheckedChange = { enabled ->
                            viewModel.setFinancialVaultEnabled(enabled)
                            if (enabled) showVaultInstructionDialog = true
                        },
                        onClick = { showVaultInstructionDialog = true }
                    )
                }
            }

            // ─── 5. Support & About ───
            SectionHeader("SUPPORT & ABOUT")
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column {
                    SettingsCategoryNavRow(
                        icon = Icons.AutoMirrored.Filled.HelpOutline,
                        iconTint = Color(0xFF3B82F6),
                        title = "How Calculations Work",
                        subtitle = "Formulas for grace period, utilization, EMIs & billing dates",
                        onClick = { onNavigate(Screen.HelpGuide.route) }
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))
                    SettingsCategoryNavRow(
                        icon = Icons.Outlined.Info,
                        iconTint = MaterialTheme.colorScheme.onSurfaceVariant,
                        title = "About App",
                        subtitle = "Version ${BuildConfig.VERSION_NAME} • 100% Offline • Zero Trackers",
                        onClick = { onNavigate(Screen.About.route) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(56.dp))
        }
    }

    if (showSignOutConfirmDialog) {
        KaptureConfirmationSheet(
            title = "Sign Out of Account?",
            message = "You are currently signed in as ${userProfile?.displayName ?: "Google User"} (${userProfile?.email ?: ""}). Signing out switches the app back to local-only offline mode.",
            confirmText = "Sign Out",
            dismissText = "Cancel",
            isDestructive = true,
            icon = Icons.AutoMirrored.Outlined.Logout,
            onConfirm = {
                viewModel.logout()
                showSignOutConfirmDialog = false
                Toast.makeText(context, "Signed out successfully", Toast.LENGTH_SHORT).show()
            },
            onDismiss = { showSignOutConfirmDialog = false }
        )
    }

    if (showFinanceInstructionDialog) {
        KaptureBottomSheet(
            onDismissRequest = { showFinanceInstructionDialog = false },
            title = "Personal Finance Enabled"
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = "How to use this feature:",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Row(verticalAlignment = Alignment.Top) {
                    Text("• ", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = MaterialTheme.colorScheme.primary)
                    Text(
                        text = "A Personal Finance Snapshot card has been added to your Home screen.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Row(verticalAlignment = Alignment.Top) {
                    Text("• ", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = MaterialTheme.colorScheme.primary)
                    Text(
                        text = "Tap the snapshot card or 'Hub >' on the Home screen to view your net worth, add bank accounts, fixed deposits, mutual funds, gold, and loans.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Row(verticalAlignment = Alignment.Top) {
                    Text("• ", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = MaterialTheme.colorScheme.primary)
                    Text(
                        text = "Zero double-counting: Your credit card liabilities are automatically updated from your active cards.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Row(verticalAlignment = Alignment.Top) {
                    Text("• ", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = MaterialTheme.colorScheme.primary)
                    Text(
                        text = "100% offline & private: All financial records stay encrypted on your device with zero cloud tracking.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = { showFinanceInstructionDialog = false },
                        modifier = Modifier.weight(1f).height(48.dp),
                        shape = RoundedCornerShape(24.dp)
                    ) {
                        Text("Got It")
                    }
                    Button(
                        onClick = {
                            showFinanceInstructionDialog = false
                            onNavigate(Screen.Dashboard.route)
                        },
                        modifier = Modifier.weight(1f).height(48.dp),
                        shape = RoundedCornerShape(24.dp)
                    ) {
                        Text("Go to Home", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }

    if (showVaultInstructionDialog) {
        KaptureBottomSheet(
            onDismissRequest = { showVaultInstructionDialog = false },
            title = "Financial Vault & Legacy Recovery"
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = "How to use this feature:",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Row(verticalAlignment = Alignment.Top) {
                    Text("• ", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = MaterialTheme.colorScheme.primary)
                    Text(
                        text = "A Financial Vault Snapshot card has been added to your Home screen.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Row(verticalAlignment = Alignment.Top) {
                    Text("• ", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = MaterialTheme.colorScheme.primary)
                    Text(
                        text = "Tap the snapshot card or 'Vault >' on the Home screen to view your encrypted documents, statements, policy renewals, and legacy partner settings.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Row(verticalAlignment = Alignment.Top) {
                    Text("• ", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = MaterialTheme.colorScheme.primary)
                    Text(
                        text = "Physical Document Tracker: Record exact physical storage locations (safe, drawer, bank locker) so family can locate paper originals.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Row(verticalAlignment = Alignment.Top) {
                    Text("• ", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = MaterialTheme.colorScheme.primary)
                    Text(
                        text = "Partner Mode (Legacy Recovery): Nominate a trusted partner/nominee to access authorized documents with multi-stage verification safeguards.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Row(verticalAlignment = Alignment.Top) {
                    Text("• ", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = MaterialTheme.colorScheme.primary)
                    Text(
                        text = "100% offline & encrypted: Protected with hardware-backed AES-256-GCM via the Android Keystore.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = { showVaultInstructionDialog = false },
                        modifier = Modifier.weight(1f).height(48.dp),
                        shape = RoundedCornerShape(24.dp)
                    ) {
                        Text("Got It")
                    }
                    Button(
                        onClick = {
                            showVaultInstructionDialog = false
                            onNavigate(Screen.FinancialVault.route)
                        },
                        modifier = Modifier.weight(1f).height(48.dp),
                        shape = RoundedCornerShape(24.dp)
                    ) {
                        Text("Open Vault", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun SectionHeader(title: String, color: Color = MaterialTheme.colorScheme.primary) {
    Text(
        text = title,
        fontSize = 11.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = 1.sp,
        color = color,
        modifier = Modifier.padding(start = 8.dp, bottom = 4.dp)
    )
}

@Composable
private fun SettingsCategoryNavRow(
    icon: ImageVector,
    iconTint: Color,
    title: String,
    subtitle: String,
    badgeText: String? = null,
    titleColor: Color = MaterialTheme.colorScheme.onSurface,
    onClick: () -> Unit
) {
    val view = androidx.compose.ui.platform.LocalView.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable {
                com.creditcardmanager.app.ui.util.AppHapticFeedback.performClick(view)
                onClick()
            }
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(iconTint.copy(alpha = 0.12f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(imageVector = icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(22.dp))
        }

        Spacer(modifier = Modifier.width(16.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = titleColor)
            Spacer(modifier = Modifier.height(2.dp))
            Text(text = subtitle, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }

        if (badgeText != null) {
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = ElectricBlue.copy(alpha = 0.12f),
                modifier = Modifier.padding(end = 8.dp)
            ) {
                Text(
                    text = badgeText,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = ElectricBlue,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                )
            }
        }

        Icon(
            imageVector = Icons.Default.ChevronRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun SettingsToggleRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    badge: String? = null,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    onClick: (() -> Unit)? = null
) {
    val view = androidx.compose.ui.platform.LocalView.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .then(
                if (onClick != null) {
                    Modifier.clickable {
                        com.creditcardmanager.app.ui.util.AppHapticFeedback.performClick(view)
                        onClick()
                    }
                } else Modifier
            )
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(imageVector = icon, contentDescription = null, tint = MaterialTheme.colorScheme.onSurface, modifier = Modifier.size(20.dp))
        }

        Spacer(modifier = Modifier.width(14.dp))

        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(text = title, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                if (badge != null) {
                    Spacer(modifier = Modifier.width(6.dp))
                    Surface(
                        shape = RoundedCornerShape(4.dp),
                        color = ElectricBlue.copy(alpha = 0.15f)
                    ) {
                        Text(
                            text = badge,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = ElectricBlue,
                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(2.dp))
            Text(text = subtitle, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }

        if (onClick != null && checked) {
            Icon(
                imageVector = Icons.Outlined.Info,
                contentDescription = "Instructions",
                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                modifier = Modifier
                    .padding(end = 4.dp)
                    .size(20.dp)
            )
        }

        Switch(
            checked = checked,
            onCheckedChange = {
                com.creditcardmanager.app.ui.util.AppHapticFeedback.performClick(view)
                onCheckedChange(it)
            },
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = ElectricBlue
            )
        )
    }
}
