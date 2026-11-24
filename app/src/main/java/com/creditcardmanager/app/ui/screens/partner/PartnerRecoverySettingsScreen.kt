package com.creditcardmanager.app.ui.screens.partner

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.creditcardmanager.app.domain.model.PartnerRecoveryProfile
import com.creditcardmanager.app.domain.model.PartnerRelationship
import com.creditcardmanager.app.domain.model.RecoveryClaimStatus
import com.creditcardmanager.app.domain.model.RecoveryVerificationStage
import com.creditcardmanager.app.ui.navigation.Screen
import com.creditcardmanager.app.ui.theme.KapturePrimaryPurple
import com.creditcardmanager.app.ui.viewmodel.AppViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PartnerRecoverySettingsScreen(
    viewModel: AppViewModel,
    onNavigate: (String) -> Unit,
    onNavigateUp: () -> Unit
) {
    val profile by viewModel.partnerRecoveryProfile.collectAsState()

    var partnerName by remember(profile) { mutableStateOf(profile.partnerName) }
    var relationship by remember(profile) { mutableStateOf(profile.relationship) }
    var phone by remember(profile) { mutableStateOf(profile.phoneMasked) }
    var email by remember(profile) { mutableStateOf(profile.email) }
    var idType by remember(profile) { mutableStateOf(profile.idType) }
    var idNumber by remember(profile) { mutableStateOf(profile.idNumberMasked) }
    var shareVaultDocs by remember(profile) { mutableStateOf(profile.shareVaultDocuments) }
    var shareAccounts by remember(profile) { mutableStateOf(profile.shareAccountsOverview) }
    var consentGiven by remember(profile) { mutableStateOf(profile.userConsentGiven) }

    var showRelationshipDropdown by remember { mutableStateOf(false) }
    var showRevokeConfirmDialog by remember { mutableStateOf(false) }
    var showSavedSnackbar by remember { mutableStateOf(false) }

    val dateFormat = remember { SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Partner Mode", fontWeight = FontWeight.Bold, fontSize = 20.sp)
                        Text("Financial Legacy Recovery", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateUp) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Core Philosophy & Legal Distinction Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFFEF3C7).copy(alpha = 0.5f)),
                border = BorderStroke(1.dp, Color(0xFFF59E0B).copy(alpha = 0.4f))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Outlined.Gavel, contentDescription = null, tint = Color(0xFFB45309), modifier = Modifier.size(20.dp))
                        Text(
                            "Vital Legal & Custody Distinction",
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = Color(0xFF92400E)
                        )
                    }
                    Text(
                        "Nomination & Legacy Recovery provides discovery assistance and step-by-step claim guidance for designated accounts and documents in the event of death.",
                        fontSize = 12.sp,
                        lineHeight = 17.sp,
                        color = Color(0xFF78350F)
                    )
                    Text(
                        "• No account credentials, passwords, PINs, or OTPs are ever shared.\n" +
                        "• Recovery does NOT grant transaction authority or change legal ownership.\n" +
                        "• All claims require verified death certificates and a mandatory 7-day cooling-off window.",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        lineHeight = 16.sp,
                        color = Color(0xFF92400E)
                    )
                }
            }

            // Current Nomination Status Banner
            if (profile.isConfigured) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFECFDF5)),
                    border = BorderStroke(1.dp, Color(0xFF10B981).copy(alpha = 0.4f))
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(Icons.Outlined.CheckCircle, contentDescription = null, tint = Color(0xFF059669), modifier = Modifier.size(28.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Nominee Active: ${profile.partnerName}", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color(0xFF065F46))
                            Text(
                                "Designated ${profile.relationship.displayName} • Nominated on ${dateFormat.format(Date(profile.nominationDate))}",
                                fontSize = 11.sp,
                                color = Color(0xFF047857)
                            )
                        }
                    }
                }
            }

            // Nominee Information Section Header
            Text(
                "NOMINATED PARTNER DETAILS",
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
                letterSpacing = 1.sp,
                color = KapturePrimaryPurple
            )

            // Partner Full Name
            OutlinedTextField(
                value = partnerName,
                onValueChange = { partnerName = it },
                label = { Text("Partner Legal Name *") },
                placeholder = { Text("e.g. Priya Sharma") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = KapturePrimaryPurple,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
                )
            )

            // Relationship Selector
            Box {
                OutlinedTextField(
                    value = relationship.displayName,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Relationship *") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { showRelationshipDropdown = true },
                    shape = RoundedCornerShape(12.dp),
                    trailingIcon = {
                        IconButton(onClick = { showRelationshipDropdown = true }) {
                            Icon(Icons.Outlined.ArrowDropDown, contentDescription = null)
                        }
                    },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = KapturePrimaryPurple,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
                    )
                )
                DropdownMenu(
                    expanded = showRelationshipDropdown,
                    onDismissRequest = { showRelationshipDropdown = false },
                    modifier = Modifier.fillMaxWidth(0.9f)
                ) {
                    PartnerRelationship.values().forEach { rel ->
                        DropdownMenuItem(
                            text = { Text(rel.displayName) },
                            onClick = {
                                relationship = rel
                                showRelationshipDropdown = false
                            }
                        )
                    }
                }
            }

            // Phone & Email
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = { Text("Phone Number *") },
                    placeholder = { Text("+91 98765 43210") },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = KapturePrimaryPurple,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
                    )
                )
                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("Email Address") },
                    placeholder = { Text("partner@example.com") },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = KapturePrimaryPurple,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
                    )
                )
            }

            // Verification ID Type & Number
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = idType,
                    onValueChange = { idType = it },
                    label = { Text("Verification ID Type") },
                    placeholder = { Text("Aadhaar / PAN") },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = KapturePrimaryPurple,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
                    )
                )
                OutlinedTextField(
                    value = idNumber,
                    onValueChange = { idNumber = it },
                    label = { Text("Masked ID Identifier") },
                    placeholder = { Text("•••• 4321") },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = KapturePrimaryPurple,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
                    )
                )
            }

            // Scope of Authorization
            Text(
                "DESIGNATED SCOPE OF RECOVERY ACCESS",
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
                letterSpacing = 1.sp,
                color = KapturePrimaryPurple
            )

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Designated Vault Documents", fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                            Text("Insurance policies, deposit receipts, and wills explicitly tagged for legacy recovery.", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Switch(
                            checked = shareVaultDocs,
                            onCheckedChange = { shareVaultDocs = it },
                            colors = SwitchDefaults.colors(checkedThumbColor = KapturePrimaryPurple, checkedTrackColor = KapturePrimaryPurple.copy(alpha = 0.4f))
                        )
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Financial Accounts Overview", fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                            Text("Summary of bank accounts, credit cards, and investments with branch contacts and masked numbers.", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Switch(
                            checked = shareAccounts,
                            onCheckedChange = { shareAccounts = it },
                            colors = SwitchDefaults.colors(checkedThumbColor = KapturePrimaryPurple, checkedTrackColor = KapturePrimaryPurple.copy(alpha = 0.4f))
                        )
                    }
                }
            }

            // Multi-Stage Verification Safeguards Accordion
            Text(
                "MULTI-STAGE RECOVERY SAFEGUARDS",
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
                letterSpacing = 1.sp,
                color = KapturePrimaryPurple
            )

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    RecoveryVerificationStage.values().forEach { stage ->
                        Row(
                            verticalAlignment = Alignment.Top,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(24.dp)
                                    .clip(CircleShape)
                                    .background(KapturePrimaryPurple.copy(alpha = 0.15f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("${stage.stageNumber}", fontWeight = FontWeight.Bold, fontSize = 11.sp, color = KapturePrimaryPurple)
                            }
                            Column {
                                Text(stage.title, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                                Text(stage.description, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }

            // Explicit User Consent Checkbox
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = if (consentGiven) KapturePrimaryPurple.copy(alpha = 0.08f) else MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, if (consentGiven) KapturePrimaryPurple.copy(alpha = 0.35f) else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { consentGiven = !consentGiven }
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Checkbox(
                        checked = consentGiven,
                        onCheckedChange = { consentGiven = it },
                        colors = CheckboxDefaults.colors(checkedColor = KapturePrimaryPurple)
                    )
                    Text(
                        "I explicitly authorize this nominated partner to request financial legacy assistance and view authorized discovery records strictly upon official evidence of death and completion of the 7-day cooling-off review window.",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        lineHeight = 16.sp
                    )
                }
            }

            // Action Buttons
            Button(
                onClick = {
                    if (partnerName.isBlank() || phone.isBlank() || !consentGiven) return@Button
                    val updatedProfile = PartnerRecoveryProfile(
                        isEnabled = true,
                        partnerName = partnerName.trim(),
                        relationship = relationship,
                        phoneMasked = phone.trim(),
                        email = email.trim(),
                        idType = idType.trim().ifBlank { "Aadhaar / PAN" },
                        idNumberMasked = idNumber.trim().ifBlank { "•••• 0000" },
                        nominationDate = if (profile.nominationDate > 0) profile.nominationDate else System.currentTimeMillis(),
                        userConsentGiven = true,
                        userConsentTimestamp = System.currentTimeMillis(),
                        coolingOffDays = 7,
                        shareVaultDocuments = shareVaultDocs,
                        shareAccountsOverview = shareAccounts,
                        claimStatus = profile.claimStatus
                    )
                    viewModel.savePartnerNomination(updatedProfile) {
                        showSavedSnackbar = true
                        onNavigateUp()
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                enabled = partnerName.isNotBlank() && phone.isNotBlank() && consentGiven,
                colors = ButtonDefaults.buttonColors(containerColor = KapturePrimaryPurple),
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(Icons.Default.Check, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Save Nominee Designation", fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }

            // Preview Partner Experience
            OutlinedButton(
                onClick = { onNavigate(Screen.PartnerRecoveryPreview.route) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, KapturePrimaryPurple)
            ) {
                Icon(Icons.Outlined.Visibility, contentDescription = null, tint = KapturePrimaryPurple)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Simulate / Preview Partner View", fontWeight = FontWeight.SemiBold, color = KapturePrimaryPurple)
            }

            // Revoke Nomination Button
            if (profile.isConfigured) {
                OutlinedButton(
                    onClick = { showRevokeConfirmDialog = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.5f))
                ) {
                    Icon(Icons.Outlined.PersonRemove, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Revoke Nominee Designation", fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.error)
                }
            }

            Spacer(modifier = Modifier.height(32.dp))
        }
    }

    // Revoke Confirmation Dialog
    if (showRevokeConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showRevokeConfirmDialog = false },
            title = { Text("Revoke Nominee Designation?") },
            text = {
                Text(
                    "This will immediately revoke ${profile.partnerName}'s legacy recovery authorization and disable Partner Mode. You can designate a partner again anytime."
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.revokePartnerNomination {
                            showRevokeConfirmDialog = false
                            onNavigateUp()
                        }
                    },
                    colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("Revoke", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showRevokeConfirmDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}
