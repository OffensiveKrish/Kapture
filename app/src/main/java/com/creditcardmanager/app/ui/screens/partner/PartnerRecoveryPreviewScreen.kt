package com.creditcardmanager.app.ui.screens.partner

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.creditcardmanager.app.domain.model.FinancialCategory
import com.creditcardmanager.app.ui.theme.KapturePrimaryPurple
import com.creditcardmanager.app.ui.viewmodel.AppViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PartnerRecoveryPreviewScreen(
    viewModel: AppViewModel,
    onNavigateUp: () -> Unit
) {
    val profile by viewModel.partnerRecoveryProfile.collectAsState()
    val vaultDocuments by viewModel.vaultDocuments.collectAsState()
    val cards by viewModel.cards.collectAsState()
    val financialRecords by viewModel.financialRecords.collectAsState()

    val sharedDocs = remember(vaultDocuments) {
        vaultDocuments.filter { it.isSharedWithLegacyPartner }
    }

    val bankAccounts = remember(financialRecords) {
        financialRecords.filter { it.category == FinancialCategory.BANK_ACCOUNT && !it.isArchived }
    }

    val investments = remember(financialRecords) {
        financialRecords.filter { (it.category == FinancialCategory.MUTUAL_FUND || it.category == FinancialCategory.STOCK_ETF || it.category == FinancialCategory.FIXED_DEPOSIT) && !it.isArchived }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Legacy Recovery View", fontWeight = FontWeight.Bold, fontSize = 20.sp)
                        Text("Partner Access Simulation", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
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
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Simulation Mode Warning Strip
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFEFF6FF)),
                    border = BorderStroke(1.dp, Color(0xFF3B82F6).copy(alpha = 0.4f))
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(Icons.Outlined.Visibility, contentDescription = null, tint = Color(0xFF2563EB), modifier = Modifier.size(24.dp))
                        Column {
                            Text("Partner Experience Preview", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color(0xFF1E40AF))
                            Text(
                                "This shows exactly what ${profile.partnerName.ifBlank { "your nominated partner" }} will see upon approved verification of death evidence.",
                                fontSize = 11.sp,
                                color = Color(0xFF1D4ED8)
                            )
                        }
                    }
                }
            }

            // Nominee Header Card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(
                                    profile.partnerName.ifBlank { "Nominated Partner" },
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 17.sp
                                )
                                Text(
                                    "Relationship: ${profile.relationship.displayName}",
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = Color(0xFF10B981).copy(alpha = 0.15f),
                                border = BorderStroke(1.dp, Color(0xFF10B981).copy(alpha = 0.35f))
                            ) {
                                Text(
                                    "Read-Only Custody",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF047857),
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Step-by-Step Claim Guidance (from UpgrdifyLocker design)
            item {
                Text(
                    "OFFICIAL FAMILY CLAIM INSTRUCTIONS",
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    letterSpacing = 1.sp,
                    color = KapturePrimaryPurple
                )
            }

            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        ClaimStepItem(
                            stepNumber = 1,
                            title = "Obtain Death Certificates",
                            description = "Procure at least 10 original notarized/official municipal death certificates for bank and insurer claims."
                        )
                        ClaimStepItem(
                            stepNumber = 2,
                            title = "Notify Banks & Settle Accounts",
                            description = "Submit claim form, death certificate, and KYC to bank branch managers. Nominees receive funds without legal delays."
                        )
                        ClaimStepItem(
                            stepNumber = 3,
                            title = "Freeze Credit Cards & Liabilities",
                            description = "Notify credit card issuers immediately to freeze cards. Legal heirs are not personally liable for unsecured debt."
                        )
                        ClaimStepItem(
                            stepNumber = 4,
                            title = "Initiate Insurance Claims",
                            description = "Submit policy bond, hospital records, and death certificate to insurance TPAs for swift settlement."
                        )
                    }
                }
            }

            // Authorized Vault Documents
            if (profile.shareVaultDocuments) {
                item {
                    Text(
                        "AUTHORIZED FINANCIAL DOCUMENTS (${sharedDocs.size})",
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        letterSpacing = 1.sp,
                        color = KapturePrimaryPurple
                    )
                }

                if (sharedDocs.isEmpty()) {
                    item {
                        Text(
                            "No vault documents have been designated for legacy sharing yet. Edit documents in Financial Vault to designate them.",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                } else {
                    items(sharedDocs, key = { it.id }) { doc ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                        ) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(doc.title, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                    Surface(
                                        shape = RoundedCornerShape(6.dp),
                                        color = KapturePrimaryPurple.copy(alpha = 0.1f)
                                    ) {
                                        Text(
                                            doc.category.badge,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = KapturePrimaryPurple,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                                Text("${doc.institutionName} • ${doc.documentType}", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                if (doc.originalLocation.isNotBlank()) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(Icons.Outlined.LocationOn, contentDescription = null, modifier = Modifier.size(12.dp), tint = Color(0xFF6B7280))
                                        Text("Physical Copy: ${doc.originalLocation}", fontSize = 11.sp, color = Color(0xFF6B7280))
                                    }
                                }
                                if (doc.notes.isNotBlank()) {
                                    Text("Instructions: ${doc.notes}", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurface)
                                }
                            }
                        }
                    }
                }
            }

            // Authorized Financial Accounts Overview
            if (profile.shareAccountsOverview) {
                item {
                    Text(
                        "AUTHORIZED FINANCIAL ACCOUNTS (${bankAccounts.size + cards.size})",
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        letterSpacing = 1.sp,
                        color = KapturePrimaryPurple
                    )
                }

                // Bank Accounts
                bankAccounts.forEach { bank ->
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                        ) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(bank.institutionOrIssuer, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                Text("${bank.accountName} • A/C ${bank.accountNumberMasked ?: "••••"}", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text("Purpose: Contact branch for nominee liquidation", fontSize = 10.sp, color = Color(0xFF059669))
                            }
                        }
                    }
                }

                // Credit Cards
                cards.filter { !it.isArchived }.forEach { card ->
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                        ) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text("${card.bankName} Credit Card", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                Text("${card.nickname} • Card ending •••• ${card.lastFourDigits}", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text("Action: Notify issuer to close card line", fontSize = 10.sp, color = Color(0xFFDC2626))
                            }
                        }
                    }
                }
            }

            // Final Privacy & Security Alert
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(Icons.Outlined.Lock, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(
                            "Zero Credentials Principle: No PINs, CVVs, passwords, or transaction tokens exist in this recovery package.",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(40.dp))
            }
        }
    }
}

@Composable
private fun ClaimStepItem(
    stepNumber: Int,
    title: String,
    description: String
) {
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
            Text("$stepNumber", fontWeight = FontWeight.Bold, fontSize = 11.sp, color = KapturePrimaryPurple)
        }
        Column {
            Text(title, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
            Text(description, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
