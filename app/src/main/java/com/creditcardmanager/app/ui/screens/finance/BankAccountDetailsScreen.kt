package com.creditcardmanager.app.ui.screens.finance

import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForwardIos
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.creditcardmanager.app.domain.calculation.CurrencyFormatter
import com.creditcardmanager.app.domain.detection.financial.FinancialScanType
import com.creditcardmanager.app.domain.model.FinancialCategory
import com.creditcardmanager.app.domain.model.FinancialRecord
import com.creditcardmanager.app.domain.model.FinancialRecordSource
import com.creditcardmanager.app.domain.model.TransactionType
import com.creditcardmanager.app.ui.components.ACCOUNT_CARD_ASPECT_RATIO
import com.creditcardmanager.app.ui.components.KaptureBottomSheet
import com.creditcardmanager.app.ui.components.KaptureConfirmationSheet
import com.creditcardmanager.app.ui.components.OfficialBankLogo
import com.creditcardmanager.app.ui.navigation.Screen
import com.creditcardmanager.app.ui.util.AppHapticFeedback
import com.creditcardmanager.app.ui.viewmodel.AppViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BankAccountDetailsScreen(
    recordId: String,
    viewModel: AppViewModel,
    onNavigate: (String) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val view = LocalView.current

    val activeRecords by viewModel.activeFinancialRecords.collectAsState()
    val currency by viewModel.currencyConfig.collectAsState()
    val userProfile by viewModel.userProfile.collectAsState()
    val isGmailConnected = userProfile != null && (userProfile?.isGmailSyncEnabled == true || viewModel.googleAuthManager.hasGmailScope())
    val detectedTransactions by viewModel.savedDetectedTransactions.collectAsState()
    val pendingTransactions by viewModel.pendingDetectedTransactions.collectAsState()
    val savedTransactions by viewModel.transactions.collectAsState()
    val allCards by viewModel.allCards.collectAsState()

    val account = remember(activeRecords, recordId) {
        activeRecords.firstOrNull { it.id == recordId }
    }

    var showDeleteConfirmDialog by remember { mutableStateOf(false) }
    var showScanPopup by remember { mutableStateOf(false) }
    var showLinkDebitCardDialog by remember { mutableStateOf(false) }
    var selectedTab by remember { mutableIntStateOf(0) } // 0: All, 1: Debits, 2: Credits
    var selectedTxSnippet by remember { mutableStateOf<String?>(null) }
    var showMoreMenu by remember { mutableStateOf(false) }

    val lightBgColor = MaterialTheme.colorScheme.background
    val cardBgColor = MaterialTheme.colorScheme.surface
    val cardBorderColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
    val textPrimary = MaterialTheme.colorScheme.onSurface
    val textSecondary = MaterialTheme.colorScheme.onSurfaceVariant
    val purplePrimary = MaterialTheme.colorScheme.primary
    val emeraldSuccess = Color(0xFF10B981)
    val roseDanger = MaterialTheme.colorScheme.error

    if (account == null) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("Account Not Found", fontWeight = FontWeight.Bold) },
                    navigationIcon = {
                        IconButton(onClick = onBack) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                        }
                    }
                )
            }
        ) { padding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center
            ) {
                Text("This bank account record is no longer available.", color = textSecondary)
            }
        }
        return
    }

    // Extract Account Suffix
    val accountSuffix = remember(account.accountNumberMasked) {
        account.accountNumberMasked?.filter { it.isDigit() }?.takeLast(4) ?: ""
    }

    // Parse Linked Debit Card Suffix from Notes or Account fields
    var linkedDebitCardSuffix by remember(account.notes) {
        val regex = Regex("""Debit Card(?:\s+ending|\s*:)?\s*(?:••••\s*)?(\d{4})""", RegexOption.IGNORE_CASE)
        val match = regex.find(account.notes)
        mutableStateOf(match?.groupValues?.getOrNull(1))
    }

    // Match all related transactions for this bank account (strictly excluding credit cards)
    val allTransactions = remember(detectedTransactions, pendingTransactions, savedTransactions, accountSuffix, account.institutionOrIssuer, allCards) {
        val cardIds = allCards.map { it.id }.toSet()
        val combined = detectedTransactions + pendingTransactions
        val filteredDetected = combined.filter { tx ->
            // Enforce strict financial account separation:
            // Exclude if explicitly a credit card or linked to any credit card in the portfolio
            val isCreditCard = tx.accountType.equals("CREDIT_CARD", ignoreCase = true) || (tx.matchedCardId != null && cardIds.contains(tx.matchedCardId))
            if (isCreditCard) return@filter false

            val matchSuffix = accountSuffix.isNotBlank() && tx.cardSuffix == accountSuffix
            val matchBank = account.institutionOrIssuer.isNotBlank() &&
                    (com.creditcardmanager.app.domain.detection.AccountDetectionEngine.areBanksMatching(tx.bankName ?: "", account.institutionOrIssuer) ||
                     tx.bankName?.contains(account.institutionOrIssuer, ignoreCase = true) == true ||
                     account.institutionOrIssuer.contains(tx.bankName ?: "", ignoreCase = true))

            (tx.matchedCardId == account.id) || (matchBank && (matchSuffix || tx.cardSuffix.isNullOrBlank()) && tx.accountType.equals("BANK_ACCOUNT", ignoreCase = true))
        }

        val detectedIds = filteredDetected.map { it.id }.toSet()
        val detectedSavedTxIds = filteredDetected.mapNotNull { it.savedTransactionId }.toSet()

        val accountSavedTxs = savedTransactions.filter { tx ->
            tx.cardId == account.id && !detectedIds.contains(tx.id) && !detectedSavedTxIds.contains(tx.id)
        }.map { tx ->
            com.creditcardmanager.app.domain.detection.DetectedTransaction(
                id = tx.id,
                amountMinor = tx.amountMinor,
                currencyCode = tx.currencyCode,
                merchantName = tx.merchantName.ifBlank { tx.description },
                predictedCategory = tx.categoryId,
                cardSuffix = accountSuffix,
                bankName = account.institutionOrIssuer,
                matchedCardId = account.id,
                matchedCardName = account.accountName,
                transactionType = tx.transactionType,
                transactionDate = tx.transactionDate,
                referenceNumber = null,
                rawText = tx.notes,
                confidenceScore = 1.0f,
                status = com.creditcardmanager.app.domain.detection.DetectedTransactionStatus.SAVED,
                accountType = "BANK_ACCOUNT",
                createdAt = tx.createdAt,
                updatedAt = tx.updatedAt
            )
        }

        (filteredDetected + accountSavedTxs).sortedByDescending { it.transactionDate }
    }

    val filteredTransactions = remember(allTransactions, selectedTab) {
        when (selectedTab) {
            1 -> allTransactions.filter { it.transactionType == TransactionType.PURCHASE || it.transactionType == TransactionType.TRANSFER || it.transactionType == TransactionType.CASH_ADVANCE || it.transactionType == TransactionType.ANNUAL_FEE || it.transactionType == TransactionType.CARD_FEE || it.transactionType == TransactionType.INTEREST_CHARGE || it.transactionType == TransactionType.EMI_INSTALLMENT || it.transactionType.isExpense }
            2 -> allTransactions.filter { it.transactionType == TransactionType.REFUND || it.transactionType == TransactionType.REVERSAL || it.transactionType == TransactionType.PAYMENT || it.transactionType == TransactionType.CASHBACK || it.transactionType.isIncomeOrCredit }
            else -> allTransactions
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = account.institutionOrIssuer.ifBlank { "Bank Account" },
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            color = textPrimary
                        )
                        Text(
                            text = listOfNotNull(
                                account.accountName.ifBlank { null },
                                account.accountNumberMasked?.ifBlank { null }
                            ).joinToString(" • "),
                            fontSize = 12.sp,
                            color = textSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = {
                        AppHapticFeedback.performClick(view)
                        onBack()
                    }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = textPrimary
                        )
                    }
                },
                actions = {
                    IconButton(onClick = {
                        AppHapticFeedback.performClick(view)
                        showScanPopup = true
                    }) {
                        Icon(
                            imageVector = Icons.Outlined.Radar,
                            contentDescription = "Scan Alerts",
                            tint = purplePrimary
                        )
                    }
                    IconButton(onClick = {
                        AppHapticFeedback.performClick(view)
                        onNavigate(Screen.AddEditFinancialRecord.createRoute(account.id, account.category.name))
                    }) {
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = "Edit Account",
                            tint = textSecondary
                        )
                    }
                    Box {
                        IconButton(onClick = { showMoreMenu = true }) {
                            Icon(
                                imageVector = Icons.Default.MoreVert,
                                contentDescription = "More Options",
                                tint = textSecondary
                            )
                        }
                        DropdownMenu(
                            expanded = showMoreMenu,
                            onDismissRequest = { showMoreMenu = false }
                        ) {
                            DropdownMenuItem(
                                text = { Text("Link Debit Card") },
                                onClick = {
                                    showMoreMenu = false
                                    showLinkDebitCardDialog = true
                                },
                                leadingIcon = {
                                    Icon(Icons.Default.CreditCard, contentDescription = null, modifier = Modifier.size(18.dp))
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Remove Account", color = roseDanger) },
                                onClick = {
                                    showMoreMenu = false
                                    showDeleteConfirmDialog = true
                                },
                                leadingIcon = {
                                    Icon(Icons.Default.Delete, contentDescription = null, tint = roseDanger, modifier = Modifier.size(18.dp))
                                }
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = lightBgColor)
            )
        },
        containerColor = lightBgColor
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // ==========================================
            // 1. HERO BANK ACCOUNT / DEBIT CARD VISUAL
            // ==========================================
            BankAccountVisualCard(
                bankName = account.institutionOrIssuer,
                accountName = account.accountName,
                accountNumberMasked = account.accountNumberMasked ?: "•••• ••••",
                holderName = userProfile?.displayName?.ifBlank { "PRIMARY ACCOUNT" } ?: "PRIMARY ACCOUNT",
                balanceFormatted = CurrencyFormatter.format(account.displayBalanceMinor, currency.symbol, currency.code),
                linkedDebitCardSuffix = linkedDebitCardSuffix,
                onLinkDebitCardClick = { showLinkDebitCardDialog = true }
            )

            // ==========================================
            // 2. AUTHORITATIVE METRICS ROW
            // ==========================================
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = cardBgColor),
                border = BorderStroke(1.dp, cardBorderColor)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "CURRENT AVAILABLE BALANCE",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = textSecondary,
                                letterSpacing = 0.8.sp
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = CurrencyFormatter.format(account.displayBalanceMinor, currency.symbol, currency.code),
                                fontSize = 28.sp,
                                fontWeight = FontWeight.Bold,
                                color = textPrimary
                            )
                        }

                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = Color(0xFFECFDF5),
                            border = BorderStroke(1.dp, Color(0xFFA7F3D0))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(emeraldSuccess)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Liquid Asset",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF065F46)
                                )
                            }
                        }
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))

                    // Detail items: Source, Last Updated
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("Source", fontSize = 11.sp, color = textSecondary)
                            Spacer(modifier = Modifier.height(2.dp))
                            val isAuto = account.source == FinancialRecordSource.AUTO_DETECTED
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = if (isAuto) Icons.Outlined.CheckCircle else Icons.Outlined.Edit,
                                    contentDescription = null,
                                    tint = if (isAuto) emeraldSuccess else purplePrimary,
                                    modifier = Modifier.size(13.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = if (isAuto) "SMS Alert Sync" else "Manual Entry",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = textPrimary
                                )
                            }
                        }

                        Column(horizontalAlignment = Alignment.End) {
                            Text("Last Synced", fontSize = 11.sp, color = textSecondary)
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault()).format(Date(account.lastUpdatedTimestamp)),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = textPrimary
                            )
                        }
                    }
                }
            }

            // ==========================================
            // 3. LINKED DEBIT CARD TILE
            // ==========================================
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = cardBgColor),
                border = BorderStroke(1.dp, cardBorderColor)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            AppHapticFeedback.performClick(view)
                            showLinkDebitCardDialog = true
                        }
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFEDE9FE)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.CreditCard,
                            contentDescription = null,
                            tint = purplePrimary,
                            modifier = Modifier.size(22.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(14.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Linked Debit Card",
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = textPrimary
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = if (linkedDebitCardSuffix != null)
                                "•••• $linkedDebitCardSuffix • Active for ATM/POS/UPI"
                            else
                                "No debit card linked • Tap to add card suffix",
                            fontSize = 12.sp,
                            color = if (linkedDebitCardSuffix != null) emeraldSuccess else textSecondary
                        )
                    }

                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForwardIos,
                        contentDescription = "Edit Linked Card",
                        tint = Color(0xFF94A3B8),
                        modifier = Modifier.size(14.dp)
                    )
                }
            }

            // ==========================================
            // 3B. LINKED BANK DOCUMENTS & PASSBOOKS
            // ==========================================
            val vaultDocuments by viewModel.getVaultDocumentsForAccount(recordId = recordId).collectAsState(initial = emptyList())

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = cardBgColor),
                border = BorderStroke(1.dp, cardBorderColor)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFFEDE9FE)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    Icons.Outlined.FolderShared,
                                    contentDescription = null,
                                    tint = purplePrimary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Column {
                                Text(
                                    text = "Bank Documents & Passbooks",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    color = textPrimary
                                )
                                Text(
                                    text = "${vaultDocuments.size} documents in Financial Vault",
                                    fontSize = 11.sp,
                                    color = textSecondary
                                )
                            }
                        }

                        TextButton(
                            onClick = {
                                onNavigate(Screen.AddEditVaultDocument.createRoute(recordId = recordId))
                            }
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(14.dp), tint = purplePrimary)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Attach", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = purplePrimary)
                        }
                    }

                    if (vaultDocuments.isEmpty()) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onNavigate(Screen.AddEditVaultDocument.createRoute(recordId = recordId))
                                }
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    Icons.Outlined.Description,
                                    contentDescription = null,
                                    tint = textSecondary,
                                    modifier = Modifier.size(20.dp)
                                )
                                Text(
                                    "Attach passbook scan, cancelled cheque, or statement for quick access",
                                    fontSize = 12.sp,
                                    color = textSecondary,
                                    modifier = Modifier.weight(1f)
                                )
                                Icon(
                                    Icons.AutoMirrored.Filled.ArrowForwardIos,
                                    contentDescription = null,
                                    tint = textSecondary,
                                    modifier = Modifier.size(12.dp)
                                )
                            }
                        }
                    } else {
                        vaultDocuments.forEach { doc ->
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.25f),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        onNavigate(Screen.AddEditVaultDocument.createRoute(documentId = doc.id))
                                    }
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(
                                            Icons.Outlined.Description,
                                            contentDescription = null,
                                            tint = purplePrimary,
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Column {
                                            Text(
                                                doc.title,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 13.sp,
                                                color = textPrimary,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            val locText = if (doc.originalLocation.isNotBlank()) " â€¢ ðŸ“ " + doc.originalLocation else ""
                                            Text(
                                                "${doc.documentType}$locText",
                                                fontSize = 11.sp,
                                                color = textSecondary,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }

                                    if (!doc.fileUri.isNullOrBlank()) {
                                        IconButton(
                                            onClick = {
                                                try {
                                                    val file = java.io.File(doc.fileUri)
                                                    val uri = androidx.core.content.FileProvider.getUriForFile(
                                                        context,
                                                        "${context.packageName}.fileprovider",
                                                        file
                                                    )
                                                    val viewIntent = android.content.Intent(android.content.Intent.ACTION_VIEW).apply {
                                                        setDataAndType(
                                                            uri,
                                                            if (file.name.endsWith(".pdf", ignoreCase = true)) "application/pdf" else "image/*"
                                                        )
                                                        flags = android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION or android.content.Intent.FLAG_ACTIVITY_NEW_TASK
                                                    }
                                                    context.startActivity(android.content.Intent.createChooser(viewIntent, "View Document"))
                                                } catch (e: Exception) {
                                                    Toast.makeText(context, "Could not open document", Toast.LENGTH_SHORT).show()
                                                }
                                            },
                                            modifier = Modifier.size(28.dp)
                                        ) {
                                            Icon(
                                                Icons.Outlined.AttachFile,
                                                contentDescription = "View Attachment",
                                                tint = purplePrimary,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // ==========================================
            // 4. ACCOUNT ACTIVITY & TRANSACTIONS
            // ==========================================
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Account Activity",
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            color = textPrimary
                        )
                        Text(
                            text = "${allTransactions.size} transactions & alert records",
                            fontSize = 12.sp,
                            color = textSecondary
                        )
                    }

                    TextButton(onClick = { showScanPopup = true }) {
                        Icon(Icons.Outlined.Search, contentDescription = null, modifier = Modifier.size(14.dp), tint = purplePrimary)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Scan New", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = purplePrimary)
                    }
                }

                // Filter Tabs (All, Debits, Credits)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val tabs = listOf("All Activity", "Debits (-)", "Credits (+)")
                    tabs.forEachIndexed { index, title ->
                        val isSelected = selectedTab == index
                        FilterChip(
                            selected = isSelected,
                            onClick = {
                                AppHapticFeedback.performClick(view)
                                selectedTab = index
                            },
                            label = {
                                Text(
                                    text = title,
                                    fontSize = 12.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = Color(0xFFEDE9FE),
                                selectedLabelColor = purplePrimary
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = isSelected,
                                borderColor = if (isSelected) purplePrimary else Color(0xFFE2E8F0)
                            )
                        )
                    }
                }

                if (filteredTransactions.isEmpty()) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = cardBgColor),
                        border = BorderStroke(1.dp, cardBorderColor)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.ReceiptLong,
                                contentDescription = null,
                                tint = textSecondary,
                                modifier = Modifier.size(32.dp)
                            )
                            Text(
                                text = "No Transactions Found",
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 14.sp,
                                color = textPrimary
                            )
                            Text(
                                text = "Scan historical alerts to populate transactions for this bank account.",
                                fontSize = 12.sp,
                                color = textSecondary,
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center
                            )
                            Button(
                                onClick = { showScanPopup = true },
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = purplePrimary)
                            ) {
                                Text("Scan Account Alerts", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                } else {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = cardBgColor),
                        border = BorderStroke(1.dp, cardBorderColor)
                    ) {
                        Column {
                            filteredTransactions.take(20).forEachIndexed { index, tx ->
                                val isCredit = tx.transactionType == TransactionType.REFUND || tx.transactionType == TransactionType.REVERSAL || tx.transactionType == TransactionType.PAYMENT || tx.transactionType == TransactionType.CASHBACK || tx.transactionType.isIncomeOrCredit
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            onNavigate(Screen.TransactionDetails.createRoute(tx.id))
                                        }
                                        .padding(horizontal = 16.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(36.dp)
                                            .clip(CircleShape)
                                            .background(if (isCredit) emeraldSuccess.copy(alpha = 0.15f) else MaterialTheme.colorScheme.surfaceVariant),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = if (isCredit) Icons.Outlined.ArrowDownward else Icons.Outlined.ArrowUpward,
                                            contentDescription = null,
                                            tint = if (isCredit) emeraldSuccess else textSecondary,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }

                                    Spacer(modifier = Modifier.width(12.dp))

                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = tx.merchantName.ifBlank { if (isCredit) "Deposit / Credit" else "Debit / Withdrawal" },
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 14.sp,
                                            color = textPrimary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault()).format(Date(tx.transactionDate)),
                                            fontSize = 11.5.sp,
                                            color = textSecondary
                                        )
                                    }

                                    Column(horizontalAlignment = Alignment.End) {
                                        Text(
                                            text = (if (isCredit) "+ " else "- ") + CurrencyFormatter.format(tx.amountMinor, currency.symbol, currency.code),
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 14.sp,
                                            color = if (isCredit) emeraldSuccess else textPrimary
                                        )
                                    }
                                }

                                if (index < filteredTransactions.take(20).lastIndex) {
                                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f), thickness = 1.dp)
                                }
                            }
                        }
                    }
                }
            }

            // ==========================================
            // 5. ACCOUNT SPECIFICATIONS CARD
            // ==========================================
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = cardBgColor),
                border = BorderStroke(1.dp, cardBorderColor)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Account Specifications",
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = textPrimary
                    )

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))

                    SpecificationRow(label = "Institution", value = account.institutionOrIssuer)
                    SpecificationRow(label = "Account Title", value = account.accountName)
                    SpecificationRow(label = "Account Number", value = account.accountNumberMasked ?: "••••")
                    SpecificationRow(label = "Category", value = "Liquid Bank Account")
                    SpecificationRow(label = "Base Currency", value = account.currencyCode)
                    if (account.interestRateOrApr != null) {
                        SpecificationRow(label = "Savings Interest Rate", value = "${account.interestRateOrApr}% p.a.")
                    }
                    if (account.notes.isNotBlank()) {
                        SpecificationRow(label = "Notes", value = account.notes)
                    }
                }
            }

            // ==========================================
            // 6. ACTION BUTTONS: SCAN & EDIT
            // ==========================================
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = { showScanPopup = true },
                    modifier = Modifier
                        .weight(1.3f)
                        .height(46.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = purplePrimary)
                ) {
                    Icon(Icons.Outlined.Search, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Scan Alerts", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                }

                OutlinedButton(
                    onClick = {
                        onNavigate(Screen.AddEditFinancialRecord.createRoute(account.id, account.category.name))
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(46.dp),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, Color(0xFFDDD6FE)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = purplePrimary)
                ) {
                    Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Edit", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }

    // ==========================================
    // MODALS & DIALOGS
    // ==========================================

    // 1. Scan Configuration Popup (Compact & Modern)
    if (showScanPopup) {
        ScanConfigurationBottomSheet(
            onDismissRequest = { showScanPopup = false },
            isGmailConnected = isGmailConnected,
            lockedCategory = FinancialCategory.BANK_ACCOUNT,
            sheetTitle = "Discover Bank Accounts",
            sheetSubtitle = "Tap a period to discover accounts from your banking alerts",
            onStartScan = { scanType, startDate, endDate, _, _, _, _, _, _ ->
                viewModel.startFinancialDetectionScan(
                    context = context,
                    scanType = scanType,
                    startDate = startDate,
                    endDate = endDate,
                    includeCreditCards = false,
                    includeBankAccounts = true,
                    includeWallets = false,
                    includeDeposits = false,
                    includeInvestments = false,
                    includeOther = false,
                    isGmailConnected = isGmailConnected
                )
            }
        )
    }

    // 2. Link Debit Card Bottom Sheet
    if (showLinkDebitCardDialog) {
        var inputSuffix by remember { mutableStateOf(linkedDebitCardSuffix ?: "") }
        KaptureBottomSheet(
            onDismissRequest = { showLinkDebitCardDialog = false },
            title = "Link Debit Card"
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = "Enter the last 4 digits of your linked debit card for ${account.institutionOrIssuer}:",
                    style = MaterialTheme.typography.bodyMedium,
                    color = textSecondary
                )
                OutlinedTextField(
                    value = inputSuffix,
                    onValueChange = { if (it.length <= 4 && it.all { c: Char -> c.isDigit() }) inputSuffix = it },
                    label = { Text("Debit Card Last 4 Digits") },
                    placeholder = { Text("e.g. 4321") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = { showLinkDebitCardDialog = false },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp),
                        shape = RoundedCornerShape(24.dp)
                    ) {
                        Text("Cancel")
                    }
                    Button(
                        onClick = {
                            val cleanSuffix = inputSuffix.trim()
                            val updatedNotes = if (cleanSuffix.isNotBlank()) {
                                val baseNotes = account.notes.replace(Regex("""Debit Card(?:\s+ending|\s*:)?\s*(?:••••\s*)?\d{4}""", RegexOption.IGNORE_CASE), "").trim()
                                if (baseNotes.isNotBlank()) "$baseNotes | Debit Card: •••• $cleanSuffix" else "Debit Card: •••• $cleanSuffix"
                            } else {
                                account.notes.replace(Regex("""Debit Card(?:\s+ending|\s*:)?\s*(?:••••\s*)?\d{4}""", RegexOption.IGNORE_CASE), "").trim()
                            }
                            viewModel.saveFinancialRecord(account.copy(notes = updatedNotes, lastUpdatedTimestamp = System.currentTimeMillis()))
                            linkedDebitCardSuffix = cleanSuffix.ifBlank { null }
                            showLinkDebitCardDialog = false
                            Toast.makeText(context, "Linked debit card updated", Toast.LENGTH_SHORT).show()
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp),
                        shape = RoundedCornerShape(24.dp)
                    ) {
                        Text("Save Card", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }

    // 3. Delete Confirmation Bottom Sheet
    if (showDeleteConfirmDialog) {
        KaptureConfirmationSheet(
            title = "Remove Bank Account",
            message = "Are you sure you want to remove ${account.accountName}? You can view and restore it later from Previously Removed.",
            confirmText = "Remove Account",
            dismissText = "Cancel",
            isDestructive = true,
            icon = Icons.Default.Delete,
            onConfirm = {
                viewModel.deleteFinancialRecord(account.id)
                showDeleteConfirmDialog = false
                Toast.makeText(context, "Account removed", Toast.LENGTH_SHORT).show()
                onBack()
            },
            onDismiss = { showDeleteConfirmDialog = false }
        )
    }

    // 4. Transaction Raw Snippet Bottom Sheet
    selectedTxSnippet?.let { snippet ->
        KaptureBottomSheet(
            onDismissRequest = { selectedTxSnippet = null },
            title = "Transaction Alert Context"
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = snippet,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        lineHeight = 20.sp,
                        modifier = Modifier.padding(16.dp)
                    )
                }
                Button(
                    onClick = { selectedTxSnippet = null },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    shape = RoundedCornerShape(24.dp)
                ) {
                    Text("Close", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun BankAccountVisualCard(
    bankName: String,
    accountName: String,
    accountNumberMasked: String,
    holderName: String,
    balanceFormatted: String,
    linkedDebitCardSuffix: String?,
    onLinkDebitCardClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(ACCOUNT_CARD_ASPECT_RATIO),
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(
            width = 1.dp,
            brush = Brush.linearGradient(
                colors = listOf(
                    Color.White.copy(alpha = 0.22f),
                    Color.White.copy(alpha = 0.08f),
                    Color.White.copy(alpha = 0.18f)
                )
            )
        ),
        shadowElevation = 8.dp
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            Color(0xFF141926),
                            Color(0xFF1C2436),
                            Color(0xFF0F121C)
                        ),
                        start = androidx.compose.ui.geometry.Offset(0f, 0f),
                        end = androidx.compose.ui.geometry.Offset(1000f, 550f)
                    )
                )
                .padding(16.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // Top Row: Bank Logo & Bank Name & Chip
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.size(38.dp)
                        ) {
                            OfficialBankLogo(bankName = bankName, modifier = Modifier.fillMaxSize(), useContainer = false)
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = bankName.ifBlank { "BANK ACCOUNT" },
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            Text(
                                text = accountName.ifBlank { "Savings Account" },
                                fontSize = 11.sp,
                                color = Color.White.copy(alpha = 0.75f)
                            )
                        }
                    }

                    // Contactless / Chip indicator
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = Color.White.copy(alpha = 0.18f)
                    ) {
                        Text(
                            text = "DEBIT / UPI",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }

                // Center: Balance & Masked Account Number
                Column {
                    Text(
                        text = balanceFormatted,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        letterSpacing = 0.5.sp
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = if (accountNumberMasked.startsWith("••••")) "A/C $accountNumberMasked" else "A/C •••• $accountNumberMasked",
                        fontSize = 14.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Medium,
                        color = Color.White.copy(alpha = 0.85f),
                        letterSpacing = 1.5.sp
                    )
                }

                // Bottom Row: Holder Name & Linked Debit Card
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "ACCOUNT HOLDER",
                            fontSize = 8.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White.copy(alpha = 0.6f)
                        )
                        Text(
                            text = holderName.uppercase(),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White
                        )
                    }

                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = Color.White.copy(alpha = 0.18f),
                        modifier = Modifier.clickable { onLinkDebitCardClick() }
                    ) {
                        Text(
                            text = if (linkedDebitCardSuffix != null) "DC •••• $linkedDebitCardSuffix" else "+ Link Debit Card",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SpecificationRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = label, fontSize = 12.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(text = value, fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
    }
}
