package com.creditcardmanager.app.ui.screens.settings

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.creditcardmanager.app.data.security.BiometricAuthManager
import com.creditcardmanager.app.ui.components.AppTopBar
import com.creditcardmanager.app.ui.components.KaptureBottomSheet
import com.creditcardmanager.app.ui.components.KaptureConfirmationSheet
import com.creditcardmanager.app.ui.navigation.Screen
import com.creditcardmanager.app.ui.theme.Amber500
import com.creditcardmanager.app.ui.theme.ElectricBlue
import com.creditcardmanager.app.ui.theme.Emerald500
import com.creditcardmanager.app.ui.theme.Purple500
import com.creditcardmanager.app.ui.theme.Rose500
import com.creditcardmanager.app.ui.viewmodel.AppViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PrivacySecuritySettingsScreen(
    viewModel: AppViewModel,
    onNavigate: (String) -> Unit,
    onNavigateUp: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val hideAmounts by viewModel.hideAmountsMode.collectAsState()
    val isBiometricEnabled by viewModel.isBiometricEnabled.collectAsState()
    val isLocalOnly by viewModel.isLocalOnlyMode.collectAsState()
    val userProfile by viewModel.userProfile.collectAsState()

    val biometricAuthManager = remember { BiometricAuthManager(context) }
    val biometricStatus = remember { biometricAuthManager.canAuthenticate() }

    var showNuclearResetDialog by remember { mutableStateOf(false) }
    var nuclearConfirmText by remember { mutableStateOf("") }
    var showBiometricNoticeDialog by remember { mutableStateOf<String?>(null) }
    var showDisableProtectionDialog by remember { mutableStateOf(false) }

    if (showDisableProtectionDialog) {
        KaptureConfirmationSheet(
            title = "Disable device protection?",
            message = "Your financial information will no longer require device authentication when opening Kapture. Are you sure you want to continue?",
            confirmText = "Disable Protection",
            dismissText = "Cancel",
            isDestructive = true,
            icon = Icons.Default.Lock,
            onConfirm = {
                showDisableProtectionDialog = false
                val activity = context as? androidx.fragment.app.FragmentActivity
                if (activity != null) {
                    biometricAuthManager.authenticate(
                        activity = activity,
                        title = "Disable device protection",
                        subtitle = "Authenticate to confirm turning off device protection",
                        onSuccess = {
                            scope.launch {
                                viewModel.securityManager.setBiometricEnabled(false)
                                viewModel.setAppUnlocked(true)
                            }
                            Toast.makeText(context, "Device protection disabled", Toast.LENGTH_SHORT).show()
                        },
                        onError = { err ->
                            Toast.makeText(context, "Authentication failed. Protection remains enabled.", Toast.LENGTH_SHORT).show()
                        },
                        onCancel = {
                            Toast.makeText(context, "Authentication cancelled. Protection remains enabled.", Toast.LENGTH_SHORT).show()
                        }
                    )
                } else {
                    scope.launch {
                        viewModel.securityManager.setBiometricEnabled(false)
                        viewModel.setAppUnlocked(true)
                    }
                }
            },
            onDismiss = { showDisableProtectionDialog = false }
        )
    }

    if (showBiometricNoticeDialog != null) {
        KaptureConfirmationSheet(
            title = "Biometric Authentication",
            message = showBiometricNoticeDialog ?: "",
            confirmText = if (biometricStatus == BiometricAuthManager.BiometricStatus.NOT_ENROLLED) "Open Phone Settings" else "Got It",
            dismissText = "Dismiss",
            icon = Icons.Default.Lock,
            onConfirm = {
                if (biometricStatus == BiometricAuthManager.BiometricStatus.NOT_ENROLLED) {
                    try {
                        context.startActivity(biometricAuthManager.getEnrollmentIntent())
                    } catch (_: Exception) {}
                }
                showBiometricNoticeDialog = null
            },
            onDismiss = { showBiometricNoticeDialog = null }
        )
    }

    Scaffold(
        topBar = {
            AppTopBar(title = "Privacy & Security", onBackClick = onNavigateUp)
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 1. PRIVACY ARCHITECTURE & ZERO-TRACKER GUARANTEE BANNER
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = Emerald500.copy(alpha = 0.08f),
                border = BorderStroke(1.dp, Emerald500.copy(alpha = 0.25f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(Emerald500.copy(alpha = 0.15f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Shield,
                            contentDescription = null,
                            tint = Emerald500,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Zero Telemetry & 100% Privacy",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "• No banking passwords, CVVs, card numbers, or OTPs are ever requested or stored.\n" +
                                    "• Zero external advertisements, tracking SDKs, analytics, or behavioral telemetry.\n" +
                                    "• All mathematical calculations and SMS parsing run entirely locally on-device.\n" +
                                    "• Local and Google Drive backups are secured with authenticated AES-256-GCM encryption.",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            lineHeight = 18.sp
                        )
                    }
                }
            }

            // 2. DISPLAY & FINANCIAL PRIVACY
            SectionHeader("DISPLAY & FINANCIAL PRIVACY")
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.12f))
            ) {
                SettingSwitchRow(
                    icon = Icons.Default.VisibilityOff,
                    iconTint = ElectricBlue,
                    title = "Hide Amounts",
                    subtitle = "Mask account balances and transactions with ••• across all screens",
                    checked = hideAmounts,
                    onCheckedChange = { viewModel.setHideAmountsMode(it) }
                )
            }

            // 3. APP LOCK & AUTHENTICATION
            SectionHeader("APP LOCK & AUTHENTICATION")
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.12f))
            ) {
                val biometricSubtitle = when (biometricStatus) {
                    BiometricAuthManager.BiometricStatus.AVAILABLE ->
                        if (isBiometricEnabled) "Native biometric or device screen lock active" else "Protect Kapture using your device's fingerprint, face, or screen lock"
                    BiometricAuthManager.BiometricStatus.NOT_ENROLLED ->
                        "No credentials enrolled • Tap to setup"
                    BiometricAuthManager.BiometricStatus.HARDWARE_UNAVAILABLE ->
                        "Biometric sensor hardware temporarily unavailable • Screen lock fallback available"
                    BiometricAuthManager.BiometricStatus.UNSUPPORTED ->
                        "Biometric sensors not supported • Uses native device screen lock"
                }

                SettingSwitchRow(
                    icon = Icons.Default.Fingerprint,
                    iconTint = Emerald500,
                    title = "Device Authentication",
                    subtitle = biometricSubtitle,
                    checked = isBiometricEnabled,
                    enabled = true,
                    onCheckedChange = { enable ->
                        val activity = context as? androidx.fragment.app.FragmentActivity
                        if (enable) {
                            if (activity != null) {
                                biometricAuthManager.authenticate(
                                    activity = activity,
                                    title = "Enable Device Protection",
                                    subtitle = "Scan your fingerprint, face, or enter device lock to protect Kapture",
                                    onSuccess = {
                                        scope.launch { viewModel.securityManager.setBiometricEnabled(true) }
                                        Toast.makeText(context, "Device protection enabled", Toast.LENGTH_SHORT).show()
                                    },
                                    onError = { err ->
                                        showBiometricNoticeDialog = err
                                    },
                                    onCancel = {
                                        Toast.makeText(context, "Setup cancelled. Protection not enabled.", Toast.LENGTH_SHORT).show()
                                    }
                                )
                            } else {
                                scope.launch { viewModel.securityManager.setBiometricEnabled(true) }
                            }
                        } else {
                            // Disabling protection requires confirmation and native device authentication
                            showDisableProtectionDialog = true
                        }
                    }
                )
            }

            // 4. CLOUD SYNCHRONIZATION
            SectionHeader("CLOUD SYNCHRONIZATION")
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.12f))
            ) {
                SettingSwitchRow(
                    icon = Icons.Default.CloudOff,
                    iconTint = Purple500,
                    title = "100% Offline (Local-Only Mode)",
                    subtitle = "Completely disables all cloud sync. Data never leaves your phone.",
                    checked = isLocalOnly,
                    onCheckedChange = { viewModel.setLocalOnlyMode(it) }
                )

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))

                SettingActionRow(
                    icon = Icons.Default.AccountCircle,
                    iconTint = ElectricBlue,
                    title = "Connected Account",
                    subtitle = userProfile?.email ?: "Not connected (Local mode)",
                    onClick = { onNavigate(Screen.Profile.route) }
                )
            }

            // 5. DANGER ZONE
            SectionHeader("DANGER ZONE", color = Rose500)
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = Rose500.copy(alpha = 0.06f),
                border = BorderStroke(1.dp, Rose500.copy(alpha = 0.22f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.Top
                    ) {
                        PastelIconBox(icon = Icons.Default.Delete, tint = Rose500)
                        Spacer(modifier = Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Permanent Application Data Erase",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = Rose500
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Irreversibly erase all stored credit cards, historical statements, transactions, payments, and biometric keys from this device.",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                lineHeight = 17.sp
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                    Button(
                        onClick = { showNuclearResetDialog = true },
                        colors = ButtonDefaults.buttonColors(containerColor = Rose500),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(44.dp)
                    ) {
                        Text(
                            text = "Erase All Application Data",
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                    }
                }
            }
        }
    }

    // Two-step Confirmation Bottom Sheet for Nuclear Reset
    if (showNuclearResetDialog) {
        KaptureBottomSheet(
            onDismissRequest = {
                showNuclearResetDialog = false
                nuclearConfirmText = ""
            },
            title = "Are you absolutely sure?"
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = "This operation cannot be undone. All database records will be permanently erased. Type DELETE below to proceed:",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                OutlinedTextField(
                    value = nuclearConfirmText,
                    onValueChange = { nuclearConfirmText = it },
                    placeholder = { Text("DELETE") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    singleLine = true
                )
                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            showNuclearResetDialog = false
                            nuclearConfirmText = ""
                        },
                        modifier = Modifier.weight(1f).height(48.dp),
                        shape = RoundedCornerShape(24.dp)
                    ) {
                        Text("Cancel")
                    }
                    Button(
                        onClick = {
                            if (nuclearConfirmText.trim().equals("DELETE", ignoreCase = true)) {
                                viewModel.deleteAllData {
                                    showNuclearResetDialog = false
                                    Toast.makeText(context, "All data wiped successfully", Toast.LENGTH_LONG).show()
                                    onNavigateUp()
                                }
                            }
                        },
                        enabled = nuclearConfirmText.trim().equals("DELETE", ignoreCase = true),
                        modifier = Modifier.weight(1f).height(48.dp),
                        shape = RoundedCornerShape(24.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Rose500)
                    ) {
                        Text("Wipe All Data", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun SectionHeader(title: String, color: Color = ElectricBlue) {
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
private fun PastelIconBox(
    icon: ImageVector,
    tint: Color,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .size(40.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(tint.copy(alpha = 0.12f)),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(22.dp)
        )
    }
}

@Composable
private fun SettingActionRow(
    icon: ImageVector,
    iconTint: Color,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        PastelIconBox(icon = icon, tint = iconTint)
        Spacer(modifier = Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
            Spacer(modifier = Modifier.height(2.dp))
            Text(text = subtitle, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Icon(
            imageVector = Icons.Default.ChevronRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun SettingSwitchRow(
    icon: ImageVector,
    iconTint: Color,
    title: String,
    subtitle: String,
    checked: Boolean,
    enabled: Boolean = true,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        PastelIconBox(icon = icon, tint = iconTint)
        Spacer(modifier = Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
            Spacer(modifier = Modifier.height(2.dp))
            Text(text = subtitle, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Switch(
            checked = checked,
            enabled = enabled,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = ElectricBlue
            )
        )
    }
}
