package com.creditcardmanager.app.ui.screens.account

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material.icons.filled.SwitchAccount
import androidx.compose.material.icons.outlined.Badge
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material.icons.outlined.CloudSync
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Security
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.creditcardmanager.app.data.sync.SyncStatus
import com.creditcardmanager.app.ui.components.AppTopBar
import com.creditcardmanager.app.ui.components.GoogleAccountAvatar
import com.creditcardmanager.app.ui.navigation.Screen
import com.creditcardmanager.app.ui.theme.Amber500
import com.creditcardmanager.app.ui.theme.KaptureLightCardBorder
import com.creditcardmanager.app.ui.theme.KaptureLightPurple
import com.creditcardmanager.app.ui.theme.KapturePrimaryPurple
import com.creditcardmanager.app.ui.theme.KaptureSecondaryPurple
import com.creditcardmanager.app.ui.theme.KaptureTealSuccess
import com.creditcardmanager.app.ui.theme.Rose500
import com.creditcardmanager.app.ui.viewmodel.AppViewModel
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Unified Profile, Google Account & Cloud Synchronization Screen for Kapture.
 * Consolidates profile identity, Google account connection, security shortcuts,
 * and authoritative cloud synchronization controls into one cohesive experience.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    viewModel: AppViewModel,
    onLaunchGoogleSignIn: () -> Unit = {},
    onNavigate: (String) -> Unit = {},
    onNavigateUp: () -> Unit = {}
) {
    val context = LocalContext.current

    val userProfile by viewModel.userProfile.collectAsState()
    val localUserName by viewModel.localUserName.collectAsState()
    val cloudSyncEnabled by viewModel.cloudSyncEnabled.collectAsState()
    val isBiometricEnabled by viewModel.isBiometricEnabled.collectAsState()
    val syncInfo by viewModel.syncInfo.collectAsState()
    val googleAuthError by viewModel.googleAuthError.collectAsState()

    var isManualSyncing by remember { mutableStateOf(false) }

    // Dialog state management
    var showEditNameDialog by rememberSaveable { mutableStateOf(false) }
    var nameInput by rememberSaveable { mutableStateOf("") }

    var showConnectOptionsDialog by rememberSaveable { mutableStateOf(false) }
    var showDirectLinkDialog by rememberSaveable { mutableStateOf(false) }
    var directEmailInput by rememberSaveable { mutableStateOf("") }

    var showAuthRequiredDialog by rememberSaveable { mutableStateOf(false) }
    var showConfirmEnableSyncDialog by rememberSaveable { mutableStateOf(false) }
    var showTurnOffSyncConfirmDialog by rememberSaveable { mutableStateOf(false) }
    var showManageAccountDialog by rememberSaveable { mutableStateOf(false) }
    var showDisconnectConfirmDialog by rememberSaveable { mutableStateOf(false) }

    // Track previously connected user to detect when account connection newly succeeds
    var previouslyConnectedUserEmail by rememberSaveable { mutableStateOf(userProfile?.email) }

    LaunchedEffect(userProfile) {
        val currentEmail = userProfile?.email
        if (previouslyConnectedUserEmail == null && currentEmail != null) {
            // User just signed in - prompt to enable cloud synchronization if not already enabled
            if (!cloudSyncEnabled) {
                showConfirmEnableSyncDialog = true
            }
        }
        previouslyConnectedUserEmail = currentEmail
    }

    val isSyncRunning = isManualSyncing || syncInfo.status == SyncStatus.SYNCING
    val isSyncFailure = syncInfo.status == SyncStatus.ERROR

    // Identity display resolution according to rules:
    // 1. If Google account is connected, display Google account name and photo
    // 2. If user configured a local display name, use that when Google identity is unavailable
    // 3. If no name configured, use "Personal Profile"
    val headerDisplayName = when {
        userProfile != null && userProfile!!.displayName.isNotBlank() -> userProfile!!.displayName
        localUserName.isNotBlank() -> localUserName
        else -> "Personal Profile"
    }

    Scaffold(
        topBar = {
            AppTopBar(
                title = "Profile",
                onBackClick = onNavigateUp
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(padding)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // ─── Profile Header: Avatar & Primary Identity ───
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    if (userProfile != null) {
                        GoogleAccountAvatar(
                            userProfile = userProfile,
                            onClick = { showManageAccountDialog = true },
                            size = 72.dp,
                            showConnectedBadge = true,
                            syncStatus = syncInfo.status,
                            localUserName = localUserName
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .size(72.dp)
                                .clip(CircleShape)
                                .background(KapturePrimaryPurple.copy(alpha = 0.12f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Person,
                                contentDescription = "Profile",
                                tint = KapturePrimaryPurple,
                                modifier = Modifier.size(38.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Text(
                        text = headerDisplayName,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = userProfile?.email ?: "Offline Local Profile",
                        fontSize = 13.5.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (userProfile != null) KaptureTealSuccess.copy(alpha = 0.14f) else KapturePrimaryPurple.copy(alpha = 0.12f)
                    ) {
                        Text(
                            text = if (userProfile != null) "✓ Connected to Google" else "🔒 100% Offline & Private",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (userProfile != null) KaptureTealSuccess else KapturePrimaryPurple,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }
            }

            // ─── Section 1: Personal Information ───
            Text(
                text = "PERSONAL INFORMATION",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = KapturePrimaryPurple,
                letterSpacing = 0.5.sp,
                modifier = Modifier.padding(start = 4.dp, top = 4.dp)
            )

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column {
                    // Display Name row
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                nameInput = localUserName.ifBlank { userProfile?.displayName ?: "" }
                                showEditNameDialog = true
                            }
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(KapturePrimaryPurple.copy(alpha = 0.12f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Badge,
                                contentDescription = null,
                                tint = KapturePrimaryPurple,
                                modifier = Modifier.size(22.dp)
                            )
                        }

                        Spacer(modifier = Modifier.width(16.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Display Name",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = localUserName.ifBlank { userProfile?.displayName ?: "Tap to set name" },
                                fontSize = 13.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = "Edit name",
                            tint = KapturePrimaryPurple,
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))

                    // Account Email / Google Connection row
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                if (userProfile == null) {
                                    showConnectOptionsDialog = true
                                } else {
                                    showManageAccountDialog = true
                                }
                            }
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(
                                    if (userProfile != null) KaptureTealSuccess.copy(alpha = 0.12f)
                                    else KapturePrimaryPurple.copy(alpha = 0.12f)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Email,
                                contentDescription = null,
                                tint = if (userProfile != null) KaptureTealSuccess else KapturePrimaryPurple,
                                modifier = Modifier.size(22.dp)
                            )
                        }

                        Spacer(modifier = Modifier.width(16.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Account Email",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = userProfile?.email ?: "Not connected",
                                fontSize = 13.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        if (userProfile == null) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = KapturePrimaryPurple.copy(alpha = 0.10f)
                            ) {
                                Text(
                                    text = "Connect Google Account",
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = KapturePrimaryPurple,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(4.dp))
                        } else {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = KaptureTealSuccess.copy(alpha = 0.12f)
                            ) {
                                Text(
                                    text = "Connected",
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = KaptureTealSuccess,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(4.dp))
                        }

                        Icon(
                            imageVector = Icons.Default.ChevronRight,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // ─── Section 2: Security & Storage ───
            Text(
                text = "SECURITY & STORAGE",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = KapturePrimaryPurple,
                letterSpacing = 0.5.sp,
                modifier = Modifier.padding(start = 4.dp, top = 4.dp)
            )

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column {
                    // Device Protection & App Lock Row
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onNavigate(Screen.PrivacySecuritySettings.route) }
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(KapturePrimaryPurple.copy(alpha = 0.12f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Security,
                                contentDescription = null,
                                tint = KapturePrimaryPurple,
                                modifier = Modifier.size(22.dp)
                            )
                        }

                        Spacer(modifier = Modifier.width(16.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Device Protection & App Lock",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = if (isBiometricEnabled) "Biometric & device lock active" else "Not configured",
                                fontSize = 13.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        Icon(
                            imageVector = Icons.Default.ChevronRight,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))

                    // Data Management Row (Export, Trash, Database)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onNavigate(Screen.DataManagement.route) }
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(KaptureSecondaryPurple.copy(alpha = 0.12f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Storage,
                                contentDescription = null,
                                tint = KaptureSecondaryPurple,
                                modifier = Modifier.size(22.dp)
                            )
                        }

                        Spacer(modifier = Modifier.width(16.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Data Management",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "Export CSV, view Trash, and manage database",
                                fontSize = 13.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        Icon(
                            imageVector = Icons.Default.ChevronRight,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // ─── Section 3: Cloud Synchronization ───
            Column(modifier = Modifier.fillMaxWidth().padding(start = 4.dp, top = 4.dp)) {
                Text(
                    text = "CLOUD SYNCHRONIZATION",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = KapturePrimaryPurple,
                    letterSpacing = 0.5.sp
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "Securely back up and synchronize your Kapture data.",
                    fontSize = 12.5.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // Authoritative Cloud Synchronization Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(
                    1.dp,
                    if (isSyncFailure) Rose500.copy(alpha = 0.4f)
                    else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                ),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    // Header Row with Authoritative Toggle
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val iconTint = when {
                            isSyncFailure -> Rose500
                            userProfile != null && cloudSyncEnabled -> KaptureTealSuccess
                            userProfile != null -> KapturePrimaryPurple
                            else -> MaterialTheme.colorScheme.onSurfaceVariant
                        }
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(iconTint.copy(alpha = 0.12f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (userProfile != null && cloudSyncEnabled) Icons.Outlined.CloudSync else Icons.Outlined.CloudOff,
                                contentDescription = null,
                                tint = iconTint,
                                modifier = Modifier.size(24.dp)
                            )
                        }

                        Spacer(modifier = Modifier.width(14.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Cloud Synchronization",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(2.dp))

                            val statusText = when {
                                userProfile == null -> "Google account not connected"
                                isSyncFailure -> "Synchronization couldn't complete"
                                isSyncRunning -> "Backing up now..."
                                cloudSyncEnabled -> "Synchronization enabled"
                                else -> "Connected — Sync is off"
                            }
                            val statusColor = when {
                                isSyncFailure -> Rose500
                                isSyncRunning -> KapturePrimaryPurple
                                userProfile != null && cloudSyncEnabled -> KaptureTealSuccess
                                else -> MaterialTheme.colorScheme.onSurfaceVariant
                            }

                            Text(
                                text = statusText,
                                fontSize = 12.sp,
                                fontWeight = if (userProfile != null && cloudSyncEnabled) FontWeight.SemiBold else FontWeight.Normal,
                                color = statusColor
                            )
                        }

                        // The single authoritative toggle
                        Switch(
                            checked = cloudSyncEnabled && userProfile != null,
                            onCheckedChange = { willEnable ->
                                if (willEnable) {
                                    if (userProfile == null) {
                                        showAuthRequiredDialog = true
                                    } else {
                                        viewModel.setCloudSyncEnabled(true) { success, err ->
                                            if (success) {
                                                Toast.makeText(context, "Cloud synchronization enabled", Toast.LENGTH_SHORT).show()
                                            } else {
                                                Toast.makeText(context, err ?: "Sync initialization failed", Toast.LENGTH_SHORT).show()
                                            }
                                        }
                                    }
                                } else {
                                    showTurnOffSyncConfirmDialog = true
                                }
                            },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = KapturePrimaryPurple,
                                uncheckedThumbColor = MaterialTheme.colorScheme.outline,
                                uncheckedTrackColor = MaterialTheme.colorScheme.surfaceVariant
                            )
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.25f))
                    Spacer(modifier = Modifier.height(14.dp))

                    // ─── STATE A: Google account not connected ───
                    if (userProfile == null) {
                        Text(
                            text = "Connect your Google account to automatically back up encrypted card data and synchronize seamlessly across your devices.",
                            fontSize = 12.5.sp,
                            lineHeight = 18.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        Button(
                            onClick = onLaunchGoogleSignIn,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(44.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = KapturePrimaryPurple)
                        ) {
                            Icon(
                                imageVector = Icons.Default.AccountCircle,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Connect Google Account",
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.5.sp
                            )
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        TextButton(
                            onClick = { showDirectLinkDialog = true },
                            modifier = Modifier.align(Alignment.CenterHorizontally)
                        ) {
                            Text(
                                text = "Or Link Google Email Directly (Zero-Knowledge)",
                                fontSize = 12.sp,
                                color = KapturePrimaryPurple,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }

                    // ─── STATE B: Google account connected, synchronization disabled ───
                    if (userProfile != null && !cloudSyncEnabled) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(
                                    text = "Connected as ${userProfile!!.email}",
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "Synchronization is currently switched off. All card details and transactions remain strictly offline on this device. Switch the toggle on above to start backing up to Google Drive.",
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    lineHeight = 17.sp
                                )
                            }
                        }
                    }

                    // ─── STATE C & D: Google account connected, synchronization enabled / error ───
                    if (userProfile != null && cloudSyncEnabled) {
                        // Error banner if last sync failed
                        if (isSyncFailure) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = Rose500.copy(alpha = 0.10f),
                                border = BorderStroke(1.dp, Rose500.copy(alpha = 0.25f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.ErrorOutline,
                                        contentDescription = null,
                                        tint = Rose500,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "Synchronization couldn't complete. Your local data remains available.",
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = Rose500
                                        )
                                        syncInfo.lastError?.let { err ->
                                            Spacer(modifier = Modifier.height(2.dp))
                                            Text(
                                                text = err,
                                                fontSize = 11.sp,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(12.dp))
                        }

                        // Sync metadata row and manual trigger
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "LAST SYNC STATUS",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.8.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                val syncDateStr = if (syncInfo.lastSyncTimestamp > 0L) {
                                    SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.US).format(Date(syncInfo.lastSyncTimestamp))
                                } else {
                                    "Up to date"
                                }
                                val countStr = if (syncInfo.syncedRecordCount > 0) " • ${syncInfo.syncedRecordCount} records" else ""
                                Text(
                                    text = if (isSyncRunning) "Backing up now..." else "$syncDateStr$countStr",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (isSyncRunning) KapturePrimaryPurple else MaterialTheme.colorScheme.onSurface
                                )
                            }

                            Button(
                                onClick = {
                                    isManualSyncing = true
                                    viewModel.performManualCloudSync { success, err ->
                                        isManualSyncing = false
                                        if (success) {
                                            Toast.makeText(context, "Cloud backup completed", Toast.LENGTH_SHORT).show()
                                        } else {
                                            Toast.makeText(context, err ?: "Sync failed", Toast.LENGTH_SHORT).show()
                                        }
                                    }
                                },
                                enabled = !isSyncRunning,
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = KapturePrimaryPurple),
                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                                modifier = Modifier.height(36.dp)
                            ) {
                                if (isSyncRunning) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(14.dp),
                                        strokeWidth = 2.dp,
                                        color = Color.White
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Syncing...", fontSize = 12.sp)
                                } else if (isSyncFailure) {
                                    Icon(
                                        imageVector = Icons.Default.Refresh,
                                        contentDescription = null,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Retry", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                } else {
                                    Icon(
                                        imageVector = Icons.Default.CloudUpload,
                                        contentDescription = null,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Sync Now", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }

            // ─── Section 4: Zero-Knowledge Cloud Security ───
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Shield,
                            contentDescription = null,
                            tint = KaptureTealSuccess,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "Zero-Knowledge Cloud Security",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "• Client-Side Encryption: All data is encrypted locally with AES-256-GCM before uploading to Google Drive.",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "• Private AppData Folder: Files reside in Google Drive's hidden app container, completely isolated from other applications.",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "• Automatic Seamless Decryption: Your Google account credentials automatically unlock and fetch your data on any device you use.",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))
        }
    }

    // ─── Dialogs ───

    // 1. Edit Display Name Dialog
    if (showEditNameDialog) {
        AlertDialog(
            onDismissRequest = { showEditNameDialog = false },
            title = { Text("Edit Display Name", fontWeight = FontWeight.Bold) },
            text = {
                OutlinedTextField(
                    value = nameInput,
                    onValueChange = { nameInput = it },
                    label = { Text("Display Name") },
                    placeholder = { Text("e.g. John Doe") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.setLocalUserName(nameInput.trim())
                        showEditNameDialog = false
                        Toast.makeText(context, "Display name updated", Toast.LENGTH_SHORT).show()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = KapturePrimaryPurple)
                ) {
                    Text("Save")
                }
            },
            dismissButton = {
                TextButton(onClick = { showEditNameDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    // 2. Connect Google Account Options Dialog (when clicking Account Email while disconnected)
    if (showConnectOptionsDialog) {
        AlertDialog(
            onDismissRequest = { showConnectOptionsDialog = false },
            title = { Text("Connect Google Account", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Connecting your Google account establishes your identity and enables zero-knowledge encrypted backups to Google Drive.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        showConnectOptionsDialog = false
                        onLaunchGoogleSignIn()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = KapturePrimaryPurple)
                ) {
                    Icon(Icons.Default.AccountCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Sign In with Google")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showConnectOptionsDialog = false
                        showDirectLinkDialog = true
                    }
                ) {
                    Text("Link Email Directly", color = KapturePrimaryPurple)
                }
            }
        )
    }

    // 3. Direct Google Email Connection Dialog
    if (showDirectLinkDialog) {
        AlertDialog(
            onDismissRequest = { showDirectLinkDialog = false },
            title = { Text("Link Google Account Email", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Enter your Google account email to link your account directly with client-side zero-knowledge encryption.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedTextField(
                        value = directEmailInput,
                        onValueChange = { directEmailInput = it },
                        label = { Text("Google Email Address") },
                        placeholder = { Text("you@gmail.com") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val trimmed = directEmailInput.trim()
                        if (trimmed.isNotBlank() && trimmed.contains("@")) {
                            viewModel.linkGoogleAccountDirectly(trimmed, enableSync = false) {
                                Toast.makeText(context, "Google account linked", Toast.LENGTH_SHORT).show()
                                showConfirmEnableSyncDialog = true
                            }
                            showDirectLinkDialog = false
                        }
                    },
                    enabled = directEmailInput.isNotBlank() && directEmailInput.contains("@"),
                    colors = ButtonDefaults.buttonColors(containerColor = KapturePrimaryPurple)
                ) {
                    Text("Link Account")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDirectLinkDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    // 4. Google Auth Required Dialog (when trying to toggle sync without an account)
    if (showAuthRequiredDialog) {
        AlertDialog(
            onDismissRequest = { showAuthRequiredDialog = false },
            icon = { Icon(Icons.Outlined.CloudSync, contentDescription = null, tint = KapturePrimaryPurple) },
            title = { Text("Google Account Required", fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    text = "Cloud synchronization requires a connected Google account to securely back up and synchronize your encrypted financial data via Google Drive.\n\nPlease connect your Google account to proceed.",
                    fontSize = 13.5.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showAuthRequiredDialog = false
                        onLaunchGoogleSignIn()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = KapturePrimaryPurple)
                ) {
                    Text("Connect Google Account")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAuthRequiredDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    // 5. Confirmation to Enable Sync After Sign-In
    if (showConfirmEnableSyncDialog && userProfile != null) {
        AlertDialog(
            onDismissRequest = { showConfirmEnableSyncDialog = false },
            icon = { Icon(Icons.Default.CloudDone, contentDescription = null, tint = KaptureTealSuccess) },
            title = { Text("Enable Cloud Synchronization?", fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    text = "Your Google account (${userProfile!!.email}) is connected.\n\nWould you like to enable automatic zero-knowledge cloud backups to Google Drive now?",
                    fontSize = 13.5.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showConfirmEnableSyncDialog = false
                        viewModel.setCloudSyncEnabled(true) { success, err ->
                            if (success) {
                                Toast.makeText(context, "Cloud synchronization enabled", Toast.LENGTH_SHORT).show()
                            } else {
                                Toast.makeText(context, err ?: "Sync failed", Toast.LENGTH_SHORT).show()
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = KapturePrimaryPurple)
                ) {
                    Text("Enable Sync")
                }
            },
            dismissButton = {
                TextButton(onClick = { showConfirmEnableSyncDialog = false }) {
                    Text("Not Now")
                }
            }
        )
    }

    // 6. Turn Off Sync Confirmation Dialog
    if (showTurnOffSyncConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showTurnOffSyncConfirmDialog = false },
            icon = { Icon(Icons.Outlined.CloudOff, contentDescription = null, tint = Amber500) },
            title = { Text("Turn Off Cloud Synchronization?", fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    text = "Future cards and transactions will no longer be automatically backed up to Google Drive.\n\nYour local data remains completely intact and your Google account stays connected.",
                    fontSize = 13.5.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.setCloudSyncEnabled(false)
                        showTurnOffSyncConfirmDialog = false
                        Toast.makeText(context, "Cloud synchronization disabled", Toast.LENGTH_SHORT).show()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Amber500)
                ) {
                    Text("Turn Off", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { showTurnOffSyncConfirmDialog = false }) {
                    Text("Keep On")
                }
            }
        )
    }

    // 7. Manage Connected Google Account Dialog
    if (showManageAccountDialog && userProfile != null) {
        AlertDialog(
            onDismissRequest = { showManageAccountDialog = false },
            title = { Text("Connected Google Account", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        GoogleAccountAvatar(
                            userProfile = userProfile,
                            onClick = {},
                            size = 52.dp,
                            showConnectedBadge = true
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = userProfile!!.displayName,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = userProfile!!.email,
                                fontSize = 13.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = if (cloudSyncEnabled) "Cloud Sync: Enabled" else "Cloud Sync: Off",
                                fontSize = 12.sp,
                                color = if (cloudSyncEnabled) KaptureTealSuccess else MaterialTheme.colorScheme.onSurfaceVariant,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))

                    OutlinedButton(
                        onClick = {
                            showManageAccountDialog = false
                            onLaunchGoogleSignIn()
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(Icons.Default.SwitchAccount, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Switch Google Account")
                    }

                    OutlinedButton(
                        onClick = {
                            showManageAccountDialog = false
                            showDisconnectConfirmDialog = true
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, Rose500.copy(alpha = 0.45f)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Rose500)
                    ) {
                        Icon(Icons.AutoMirrored.Outlined.Logout, contentDescription = null, modifier = Modifier.size(16.dp), tint = Rose500)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Disconnect Account", fontWeight = FontWeight.Bold)
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showManageAccountDialog = false }) {
                    Text("Close")
                }
            }
        )
    }

    // 8. Disconnect Google Account Confirmation Dialog
    if (showDisconnectConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showDisconnectConfirmDialog = false },
            icon = { Icon(Icons.AutoMirrored.Outlined.Logout, contentDescription = null, tint = Rose500) },
            title = { Text("Disconnect Google Account?", fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    text = "Disconnecting will switch Kapture back to local-only offline mode.\n\n• Your local cards, transactions, and settings remain safe on this device.\n• Existing backups in your Google Drive will not be deleted.",
                    fontSize = 13.5.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    lineHeight = 19.sp
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.signOutGoogle {
                            Toast.makeText(context, "Google account disconnected", Toast.LENGTH_SHORT).show()
                        }
                        showDisconnectConfirmDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Rose500),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text("Disconnect Account", color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDisconnectConfirmDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    // 9. Google Sign-In Error Dialog
    if (googleAuthError != null) {
        AlertDialog(
            onDismissRequest = { viewModel.clearGoogleAuthError() },
            title = { Text("Google Account Setup", fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    text = googleAuthError!!,
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.clearGoogleAuthError()
                        showDirectLinkDialog = true
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = KapturePrimaryPurple)
                ) {
                    Text("Link Email Directly")
                }
            },
            dismissButton = {
                TextButton(onClick = { viewModel.clearGoogleAuthError() }) {
                    Text("Dismiss")
                }
            }
        )
    }
}
