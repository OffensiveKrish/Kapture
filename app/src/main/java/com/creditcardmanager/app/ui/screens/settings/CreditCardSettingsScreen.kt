package com.creditcardmanager.app.ui.screens.settings



import android.Manifest

import android.widget.Toast

import androidx.activity.compose.rememberLauncherForActivityResult

import androidx.activity.result.contract.ActivityResultContracts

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

import androidx.compose.foundation.layout.padding

import androidx.compose.foundation.layout.size

import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn

import androidx.compose.foundation.rememberScrollState

import androidx.compose.foundation.shape.CircleShape

import androidx.compose.foundation.shape.RoundedCornerShape

import androidx.compose.foundation.verticalScroll

import androidx.compose.material.icons.Icons

import androidx.compose.material.icons.automirrored.filled.ReceiptLong

import androidx.compose.material.icons.filled.Add

import androidx.compose.material.icons.filled.AutoAwesome

import androidx.compose.material.icons.filled.Check

import androidx.compose.material.icons.filled.ChevronRight

import androidx.compose.material.icons.filled.Close

import androidx.compose.material.icons.filled.CreditCard

import androidx.compose.material.icons.filled.DateRange

import androidx.compose.material.icons.filled.Refresh

import androidx.compose.material.icons.filled.Shield

import androidx.compose.material.icons.filled.Speed

import androidx.compose.material.icons.outlined.Radar

import androidx.compose.material3.Badge

import androidx.compose.material3.BadgedBox

import androidx.compose.material3.Button

import androidx.compose.material3.ButtonDefaults

import androidx.compose.material3.Card

import androidx.compose.material3.CardDefaults

import androidx.compose.material3.CircularProgressIndicator

import androidx.compose.material3.ExperimentalMaterial3Api

import androidx.compose.material3.HorizontalDivider

import androidx.compose.material3.Icon

import androidx.compose.material3.IconButton

import androidx.compose.material3.LinearProgressIndicator

import androidx.compose.material3.MaterialTheme

import androidx.compose.material3.OutlinedButton

import androidx.compose.material3.Scaffold

import androidx.compose.material3.Surface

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

import androidx.compose.ui.graphics.Brush

import androidx.compose.ui.graphics.Color

import androidx.compose.ui.graphics.vector.ImageVector

import androidx.compose.ui.platform.LocalContext

import androidx.compose.ui.text.font.FontWeight

import androidx.compose.ui.text.style.TextOverflow

import androidx.compose.ui.unit.dp

import androidx.compose.ui.unit.sp

import com.creditcardmanager.app.domain.calculation.CurrencyFormatter

import com.creditcardmanager.app.domain.detection.financial.FinancialScanStatus

import com.creditcardmanager.app.domain.model.DetectedAccount

import com.creditcardmanager.app.domain.model.DetectedAccountStatus

import com.creditcardmanager.app.domain.model.DetectedAccountType

import com.creditcardmanager.app.domain.model.DueDateRuleType

import com.creditcardmanager.app.domain.security.PlatformPermissionManager

import com.creditcardmanager.app.ui.components.AppTopBar

import com.creditcardmanager.app.ui.components.OfficialBankLogo

import com.creditcardmanager.app.ui.components.formatDayOrdinal

import com.creditcardmanager.app.ui.navigation.Screen

import com.creditcardmanager.app.ui.screens.finance.LiveScanProgressBottomSheet

import com.creditcardmanager.app.ui.screens.finance.ScanConfigurationBottomSheet

import com.creditcardmanager.app.ui.theme.Amber500

import com.creditcardmanager.app.ui.theme.ElectricBlue

import com.creditcardmanager.app.ui.theme.Emerald500

import com.creditcardmanager.app.ui.theme.Purple500

import com.creditcardmanager.app.ui.viewmodel.AppViewModel

import kotlinx.coroutines.launch



@OptIn(ExperimentalMaterial3Api::class)

@Composable

fun CreditCardSettingsScreen(

    viewModel: AppViewModel,

    onNavigate: (String) -> Unit,

    onNavigateUp: () -> Unit

) {

    val context = LocalContext.current



    // Persistent card & detection state

    val cards by viewModel.cards.collectAsState()

    val cardBalanceInfos by viewModel.cardBalanceInfos.collectAsState()

    val currency by viewModel.currencyConfig.collectAsState()

    val detectedAccounts by viewModel.detectedAccounts.collectAsState()

    val detectionState by viewModel.financialDetectionState.collectAsState()

    val isScanning = detectionState.status == FinancialScanStatus.SCANNING



    val totalCreditLimitMinor = remember(cards) {

        cards.filter { !it.isArchived }.sumOf { it.creditLimitMinor }

    }



    // Persistent filter: Strictly credit cards only

    val detectedCreditCards = remember(detectedAccounts) {

        detectedAccounts.filter {

            it.accountType == DetectedAccountType.CREDIT_CARD &&

            it.financialCategory == com.creditcardmanager.app.domain.model.FinancialCategory.CREDIT_CARD &&

            it.accountOrCardSuffix.length == 4 && it.accountOrCardSuffix.all { c -> c.isDigit() } &&

            (it.status == DetectedAccountStatus.NEW_DETECTED || it.status == DetectedAccountStatus.CONFLICT)

        }.distinctBy { "${com.creditcardmanager.app.domain.detection.AccountDetectionEngine.normalizeBankName(it.bankName)}_${it.accountOrCardSuffix}" }

    }



    var showScanPopup by remember { mutableStateOf(false) }



    // SMS permission handling for credit card scanning

    val smsPermissionLauncher = rememberLauncherForActivityResult(

        contract = ActivityResultContracts.RequestPermission()

    ) { isGranted ->

        if (isGranted) {

            showScanPopup = true

        } else {

            Toast.makeText(

                context,

                "SMS permission is needed to scan and detect credit cards automatically",

                Toast.LENGTH_LONG

            ).show()

        }

    }



    fun handleScanClick() {

        if (PlatformPermissionManager.isSmsReadGranted(context)) {

            showScanPopup = true

        } else {

            smsPermissionLauncher.launch(Manifest.permission.READ_SMS)

        }

    }



    Scaffold(

        topBar = {

            AppTopBar(

                title = "Credit Cards & Billing",

                onBackClick = onNavigateUp

            )

        }

    ) { padding ->

        Column(

            modifier = Modifier

                .fillMaxSize()

                .background(MaterialTheme.colorScheme.background)

                .padding(padding)

                .verticalScroll(rememberScrollState())

                .padding(16.dp),

            verticalArrangement = Arrangement.spacedBy(18.dp)

        ) {

            // 1. TOTAL CREDIT LIMIT HERO CARD (Unified Action Center)

            Card(

                modifier = Modifier.fillMaxWidth(),

                shape = RoundedCornerShape(20.dp),

                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),

                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.15f))

            ) {

                Column(

                    modifier = Modifier

                        .fillMaxWidth()

                        .padding(18.dp)

                ) {

                    Text(

                        text = "TOTAL CREDIT LIMIT",

                        fontSize = 11.sp,

                        fontWeight = FontWeight.Bold,

                        color = ElectricBlue,

                        letterSpacing = 1.sp

                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(

                        text = CurrencyFormatter.format(totalCreditLimitMinor, currency.symbol, currency.code),

                        fontSize = 28.sp,

                        fontWeight = FontWeight.Bold,

                        color = MaterialTheme.colorScheme.onSurface

                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(

                        text = "${cards.count { !it.isArchived }} active ${if (cards.count { !it.isArchived } == 1) "credit card" else "credit cards"} linked to you",

                        fontSize = 12.sp,

                        color = MaterialTheme.colorScheme.onSurfaceVariant

                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    Row(

                        horizontalArrangement = Arrangement.spacedBy(10.dp),

                        modifier = Modifier.fillMaxWidth()

                    ) {

                        Button(

                            onClick = ::handleScanClick,

                            shape = RoundedCornerShape(12.dp),

                            colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue),

                            contentPadding = PaddingValues(horizontal = 8.dp),

                            modifier = Modifier

                                .weight(1f)

                                .height(42.dp)

                        ) {

                            Icon(

                                imageVector = Icons.Default.AutoAwesome,

                                contentDescription = null,

                                modifier = Modifier.size(16.dp)

                            )

                            Spacer(modifier = Modifier.width(6.dp))

                            Text(

                                text = "Scan Cards",

                                fontSize = 12.sp,

                                fontWeight = FontWeight.Bold,

                                maxLines = 1,

                                softWrap = false

                            )

                        }

                        OutlinedButton(

                            onClick = { onNavigate(Screen.AddCard.route) },

                            shape = RoundedCornerShape(12.dp),

                            border = BorderStroke(1.dp, ElectricBlue),

                            contentPadding = PaddingValues(horizontal = 8.dp),

                            modifier = Modifier

                                .weight(1f)

                                .height(42.dp)

                        ) {

                            Icon(

                                imageVector = Icons.Default.Add,

                                contentDescription = null,

                                modifier = Modifier.size(16.dp),

                                tint = ElectricBlue

                            )

                            Spacer(modifier = Modifier.width(6.dp))

                            Text(

                                text = "Add Manually",

                                fontSize = 12.sp,

                                fontWeight = FontWeight.SemiBold,

                                color = ElectricBlue,

                                maxLines = 1,

                                softWrap = false

                            )

                        }

                    }

                }

            }



            // Security & Privacy Banner

            Row(

                modifier = Modifier

                    .fillMaxWidth()

                    .padding(horizontal = 4.dp),

                verticalAlignment = Alignment.CenterVertically,

                horizontalArrangement = Arrangement.spacedBy(8.dp)

            ) {

                Icon(

                    imageVector = Icons.Default.Shield,

                    contentDescription = null,

                    tint = Emerald500,

                    modifier = Modifier.size(14.dp)

                )

                Text(

                    text = "100% on-device private parsing • Sensitive card data never leaves your device",

                    fontSize = 11.sp,

                    color = MaterialTheme.colorScheme.onSurfaceVariant,

                    lineHeight = 15.sp

                )

            }



            // 2. DETECTED CREDIT CARDS (Credit-card-only detection list)

            if (detectedCreditCards.isNotEmpty()) {

                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {

                    Row(

                        modifier = Modifier

                            .fillMaxWidth()

                            .padding(horizontal = 4.dp),

                        horizontalArrangement = Arrangement.SpaceBetween,

                        verticalAlignment = Alignment.CenterVertically

                    ) {

                        Text(

                            text = "DETECTED CREDIT CARDS (${detectedCreditCards.size})",

                            fontSize = 11.sp,

                            fontWeight = FontWeight.Bold,

                            letterSpacing = 1.sp,

                            color = MaterialTheme.colorScheme.primary

                        )

                        TextButton(

                            onClick = {

                                viewModel.bulkConfirmDetectedAccounts(detectedCreditCards)

                                Toast.makeText(context, "${detectedCreditCards.size} cards added to portfolio", Toast.LENGTH_SHORT).show()

                            }

                        ) {

                            Text(

                                text = "Confirm All",

                                fontSize = 12.sp,

                                fontWeight = FontWeight.Bold,

                                color = MaterialTheme.colorScheme.primary

                            )

                        }

                    }



                    Card(

                        modifier = Modifier.fillMaxWidth(),

                        shape = RoundedCornerShape(16.dp),

                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),

                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f))

                    ) {

                        Column {

                            detectedCreditCards.forEachIndexed { index, detected ->

                                DetectedCreditCardRow(

                                    detected = detected,

                                    onConfirm = {

                                        viewModel.confirmDetectedAccount(detected)

                                        Toast.makeText(context, "${detected.suggestedNickname} added to portfolio", Toast.LENGTH_SHORT).show()

                                    },

                                    onDismiss = {

                                        viewModel.dismissDetectedAccount(detected.id)

                                    }

                                )

                                if (index < detectedCreditCards.size - 1) {

                                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.25f))

                                }

                            }

                        }

                    }

                }

            }



            // 3. ACTIVE CREDIT CARD PORTFOLIO

            Row(

                modifier = Modifier

                    .fillMaxWidth()

                    .padding(horizontal = 4.dp),

                horizontalArrangement = Arrangement.SpaceBetween,

                verticalAlignment = Alignment.CenterVertically

            ) {

                Text(

                    text = "CARD PORTFOLIO (${cards.size})",

                    fontSize = 11.sp,

                    fontWeight = FontWeight.Bold,

                    letterSpacing = 1.sp,

                    color = ElectricBlue

                )

                // "+ Add Card" pill chip button (shown when portfolio has cards)

                if (cards.isNotEmpty()) {

                    Surface(

                        shape = RoundedCornerShape(20.dp),

                        color = ElectricBlue.copy(alpha = 0.12f),

                        border = BorderStroke(1.dp, ElectricBlue.copy(alpha = 0.25f)),

                        modifier = Modifier.clickable { onNavigate(Screen.AddCard.route) }

                    ) {

                        Row(

                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),

                            verticalAlignment = Alignment.CenterVertically

                        ) {

                            Icon(

                                imageVector = Icons.Default.Add,

                                contentDescription = null,

                                tint = ElectricBlue,

                                modifier = Modifier.size(14.dp)

                            )

                            Spacer(modifier = Modifier.width(4.dp))

                            Text(

                                text = "Add Card",

                                fontSize = 12.sp,

                                fontWeight = FontWeight.Bold,

                                color = ElectricBlue

                            )

                        }

                    }

                }

            }



            Card(

                modifier = Modifier.fillMaxWidth(),

                shape = RoundedCornerShape(16.dp),

                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),

                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.12f))

            ) {

                if (cards.isEmpty()) {

                    Column(

                        modifier = Modifier

                            .fillMaxWidth()

                            .padding(28.dp),

                        horizontalAlignment = Alignment.CenterHorizontally

                    ) {

                        Box(

                            modifier = Modifier

                                .size(56.dp)

                                .clip(CircleShape)

                                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)),

                            contentAlignment = Alignment.Center

                        ) {

                            Icon(

                                imageVector = Icons.Default.CreditCard,

                                contentDescription = null,

                                tint = MaterialTheme.colorScheme.primary,

                                modifier = Modifier.size(28.dp)

                            )

                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        Text(

                            text = "No Credit Cards Added",

                            fontSize = 16.sp,

                            fontWeight = FontWeight.Bold,

                            color = MaterialTheme.colorScheme.onSurface

                        )

                        Spacer(modifier = Modifier.height(6.dp))

                        Text(

                            text = "Add or scan your credit cards to automatically monitor statement cycles, payment due dates, and 30% utilization limits using the options above.",

                            fontSize = 12.sp,

                            color = MaterialTheme.colorScheme.onSurfaceVariant,

                            textAlign = androidx.compose.ui.text.style.TextAlign.Center,

                            lineHeight = 17.sp,

                            modifier = Modifier.padding(horizontal = 12.dp)

                        )

                    }

                } else {

                    Column {

                        cards.forEachIndexed { index, card ->

                            val balanceInfo = cardBalanceInfos.firstOrNull { it.card.id == card.id }

                            val limitFormatted = CurrencyFormatter.format(card.creditLimitMinor, currencySymbol = "₹")

                            val availFormatted = balanceInfo?.let { CurrencyFormatter.format(it.availableCreditMinor, currencySymbol = "₹") } ?: limitFormatted

                            val spentFormatted = balanceInfo?.let { CurrencyFormatter.format(it.totalUsedCreditMinor, currencySymbol = "₹") } ?: "₹0"

                            val utilizationPct = (balanceInfo?.creditUtilizationPercentage ?: 0f).toDouble().coerceIn(0.0, 100.0)



                            val utilColor = when {

                                utilizationPct <= 30.0 -> Emerald500

                                utilizationPct <= 50.0 -> Amber500

                                else -> Color(0xFFEF4444)

                            }



                            Column(

                                modifier = Modifier

                                    .fillMaxWidth()

                                    .clickable { onNavigate(Screen.EditCard.createRoute(card.id)) }

                                    .padding(horizontal = 16.dp, vertical = 14.dp)

                            ) {

                                Row(

                                    modifier = Modifier.fillMaxWidth(),

                                    horizontalArrangement = Arrangement.SpaceBetween,

                                    verticalAlignment = Alignment.CenterVertically

                                ) {

                                    Row(

                                        verticalAlignment = Alignment.CenterVertically,

                                        modifier = Modifier.weight(1f)

                                    ) {

                                        // Bank Issuer Logo Container

                                        Box(
                                            modifier = Modifier.size(44.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            OfficialBankLogo(
                                                bankName = card.bankName,
                                                cardName = card.nickname,
                                                modifier = Modifier.fillMaxSize(),
                                                useContainer = false
                                            )
                                        }

                                        Spacer(modifier = Modifier.width(14.dp))

                                        Column(modifier = Modifier.weight(1f)) {

                                            Row(

                                                verticalAlignment = Alignment.CenterVertically,

                                                horizontalArrangement = Arrangement.spacedBy(6.dp)

                                            ) {

                                                Text(

                                                    text = card.nickname.ifBlank { card.bankName },

                                                    fontSize = 15.sp,

                                                    fontWeight = FontWeight.SemiBold,

                                                    color = MaterialTheme.colorScheme.onSurface

                                                )

                                                if (!card.lastFourDigits.isNullOrBlank()) {

                                                    Surface(

                                                        shape = RoundedCornerShape(4.dp),

                                                        color = MaterialTheme.colorScheme.surfaceVariant,

                                                        modifier = Modifier.padding(start = 2.dp)

                                                    ) {

                                                        Text(

                                                            text = "•••• ${card.lastFourDigits}",

                                                            fontSize = 10.sp,

                                                            fontWeight = FontWeight.Medium,

                                                            color = MaterialTheme.colorScheme.onSurfaceVariant,

                                                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)

                                                        )

                                                    }

                                                }

                                            }

                                            Spacer(modifier = Modifier.height(3.dp))

                                            Text(

                                                text = "Stmt: ${formatDayOrdinal(card.statementDayOfMonth)} • Due: ${if (card.dueDateRuleType == DueDateRuleType.DAYS_AFTER_STATEMENT) "+${card.dueDateDaysAfterStatement}d" else "Day ${card.dueDayOfMonth}"}",

                                                fontSize = 12.sp,

                                                color = MaterialTheme.colorScheme.onSurfaceVariant

                                            )

                                        }

                                    }

                                    Icon(

                                        imageVector = Icons.Default.ChevronRight,

                                        contentDescription = null,

                                        modifier = Modifier.size(18.dp),

                                        tint = MaterialTheme.colorScheme.onSurfaceVariant

                                    )

                                }



                                Spacer(modifier = Modifier.height(10.dp))



                                // Balance & Utilization details

                                Row(

                                    modifier = Modifier.fillMaxWidth(),

                                    horizontalArrangement = Arrangement.SpaceBetween,

                                    verticalAlignment = Alignment.CenterVertically

                                ) {

                                    Row(

                                        verticalAlignment = Alignment.CenterVertically,

                                        horizontalArrangement = Arrangement.spacedBy(6.dp)

                                    ) {

                                        Text(

                                            text = "Limit: $limitFormatted",

                                            fontSize = 11.sp,

                                            fontWeight = FontWeight.Medium,

                                            color = MaterialTheme.colorScheme.onSurfaceVariant

                                        )

                                        Text(

                                            text = "•",

                                            fontSize = 10.sp,

                                            color = MaterialTheme.colorScheme.outline

                                        )

                                        Text(

                                            text = "Spent: $spentFormatted",

                                            fontSize = 11.sp,

                                            fontWeight = FontWeight.Medium,

                                            color = MaterialTheme.colorScheme.onSurfaceVariant

                                        )

                                        Text(

                                            text = "•",

                                            fontSize = 10.sp,

                                            color = MaterialTheme.colorScheme.outline

                                        )

                                        Text(

                                            text = "Avail: $availFormatted",

                                            fontSize = 11.sp,

                                            fontWeight = FontWeight.SemiBold,

                                            color = Emerald500

                                        )

                                    }

                                    Text(

                                        text = "${utilizationPct.toInt()}% Utilized",

                                        fontSize = 11.sp,

                                        fontWeight = FontWeight.Bold,

                                        color = utilColor

                                    )

                                }



                                Spacer(modifier = Modifier.height(6.dp))



                                // Progress bar indicating credit card utilization

                                LinearProgressIndicator(

                                    progress = { (utilizationPct / 100.0).toFloat() },

                                    modifier = Modifier

                                        .fillMaxWidth()

                                        .height(5.dp)

                                        .clip(RoundedCornerShape(3.dp)),

                                    color = utilColor,

                                    trackColor = MaterialTheme.colorScheme.surfaceVariant

                                )

                            }



                            if (index < cards.size - 1) {

                                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))

                            }

                        }

                    }

                }

            }



            // 4. ESSENTIAL CARD TOOLS & ADVISORS

            SectionHeader("CARD TOOLS & ADVISORS")

            Card(

                modifier = Modifier.fillMaxWidth(),

                shape = RoundedCornerShape(16.dp),

                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),

                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.12f))

            ) {

                CardNavRow(

                    title = "Credit Limit Monitor",

                    subtitle = "Monitor 30% utilization risk thresholds across cards",

                    icon = Icons.Default.Speed,

                    iconTint = Emerald500,

                    onClick = { onNavigate(Screen.CreditLimitMonitor.route) }

                )

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))

                CardNavRow(

                    title = "Interest-Free Period Sort",

                    subtitle = "Find which card offers the longest remaining grace period today",

                    icon = Icons.Default.DateRange,

                    iconTint = Amber500,

                    onClick = { onNavigate(Screen.InterestFreeSort.route) }

                )

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))

                CardNavRow(

                    title = "Statement Settlements",

                    subtitle = "Review billed cycles, payment allocations, and remaining balances",

                    icon = Icons.AutoMirrored.Filled.ReceiptLong,

                    iconTint = Purple500,

                    onClick = { onNavigate(Screen.StatementList.route) }

                )

            }

        }

    }



    // ==========================================

    // BOTTOM SHEETS & PROGRESS MODALS

    // ==========================================



    // 1. Scan Configuration Bottom Sheet (Configured strictly for credit cards)

    if (showScanPopup) {

        ScanConfigurationBottomSheet(

            onDismissRequest = { showScanPopup = false },

            defaultIncludeCreditCards = true,

            defaultIncludeBankAccounts = false,

            defaultIncludeWallets = false,

            defaultIncludeDeposits = false,

            defaultIncludeInvestments = false,

            defaultIncludeOther = false,

            onStartScan = { scanType, startDate, endDate, _, _, _, _, _, _ ->

                showScanPopup = false

                viewModel.startFinancialDetectionScan(

                    context = context,

                    scanType = scanType,

                    startDate = startDate,

                    endDate = endDate,

                    includeCreditCards = true,

                    includeBankAccounts = false,

                    includeWallets = false,

                    includeDeposits = false,

                    includeInvestments = false,

                    includeOther = false

                )

            }

        )

    }



    // 2. Live Scan Progress Sheet

    if (isScanning) {

        LiveScanProgressBottomSheet(

            state = detectionState,

            onCancel = {

                viewModel.cancelFinancialDetectionScan()

            }

        )

    }

}



@Composable

private fun DetectedCreditCardRow(

    detected: DetectedAccount,

    onConfirm: () -> Unit,

    onDismiss: () -> Unit

) {

    val limitText = detected.creditLimitMinor?.takeIf { it > 0L }?.let { CurrencyFormatter.format(it, "₹") }



    Row(

        modifier = Modifier

            .fillMaxWidth()

            .padding(14.dp),

        verticalAlignment = Alignment.CenterVertically,

        horizontalArrangement = Arrangement.SpaceBetween

    ) {

        Row(

            verticalAlignment = Alignment.CenterVertically,

            modifier = Modifier.weight(1f)

        ) {

            Box(
                modifier = Modifier.size(40.dp),
                contentAlignment = Alignment.Center
            ) {
                OfficialBankLogo(
                    bankName = detected.bankName,
                    cardName = detected.suggestedNickname,
                    modifier = Modifier.fillMaxSize(),
                    useContainer = false
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {

                val rawTitle = detected.suggestedNickname.ifBlank { detected.bankName }

                    .replace("\r", " ")

                    .replace("\n", " ")

                    .replace(Regex("\\s+"), " ")

                    .trim()

                val displayTitle = rawTitle
                    .replace(Regex("""[•·∙*xX.]{2,}\s*\d{3,6}$"""), "")
                    .replace(Regex("""\b(?:A/C|Card|Acc|Account)?\s*[•·∙*xX.]{2,}\s*\d{3,6}\b""", RegexOption.IGNORE_CASE), "")
                    .replace(Regex("""\s*(?:A/C|Card)?\s*[•·∙*xX.]{2,}\s*[A-Za-z0-9]{3,6}""", RegexOption.IGNORE_CASE), "")
                    .trim()
                    .ifBlank { rawTitle }



                Row(

                    verticalAlignment = Alignment.CenterVertically,

                    horizontalArrangement = Arrangement.spacedBy(6.dp)

                ) {

                    Text(

                        text = displayTitle,

                        fontSize = 14.sp,

                        fontWeight = FontWeight.SemiBold,

                        color = MaterialTheme.colorScheme.onSurface,

                        maxLines = 1,

                        overflow = TextOverflow.Ellipsis,

                        modifier = Modifier.weight(1f, fill = false)

                    )

                    if (detected.accountOrCardSuffix.isNotBlank() && detected.accountOrCardSuffix.all { it.isDigit() }) {

                        Surface(
                            shape = RoundedCornerShape(4.dp),
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f),
                            modifier = Modifier.widthIn(min = 40.dp)
                        ) {

                            Text(

                                text = "•••• ${detected.accountOrCardSuffix}",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                maxLines = 1,
                                softWrap = false,

                                modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)

                            )

                        }

                    }

                }

                Spacer(modifier = Modifier.height(2.dp))

                Row(

                    verticalAlignment = Alignment.CenterVertically,

                    horizontalArrangement = Arrangement.spacedBy(6.dp)

                ) {

                    limitText?.let {

                        Text(

                            text = "Limit: $it",

                            fontSize = 11.sp,

                            color = Emerald500,

                            fontWeight = FontWeight.Medium

                        )

                    }

                    detected.statementDayOfMonth?.takeIf { it in 1..31 }?.let { stmtDay ->

                        if (limitText != null) {

                            Text(text = "•", fontSize = 10.sp, color = MaterialTheme.colorScheme.outline)

                        }

                        Text(

                            text = "Stmt: ${formatDayOrdinal(stmtDay)}",

                            fontSize = 11.sp,

                            color = MaterialTheme.colorScheme.onSurfaceVariant

                        )

                    }

                }

            }

        }



        Row(

            verticalAlignment = Alignment.CenterVertically,

            horizontalArrangement = Arrangement.spacedBy(6.dp)

        ) {

            Surface(

                shape = CircleShape,

                color = MaterialTheme.colorScheme.surfaceVariant,

                modifier = Modifier

                    .size(32.dp)

                    .clickable(onClick = onDismiss)

            ) {

                Box(contentAlignment = Alignment.Center) {

                    Icon(

                        imageVector = Icons.Default.Close,

                        contentDescription = "Dismiss",

                        tint = MaterialTheme.colorScheme.onSurfaceVariant,

                        modifier = Modifier.size(16.dp)

                    )

                }

            }



            Surface(

                shape = RoundedCornerShape(8.dp),

                color = MaterialTheme.colorScheme.primary,

                modifier = Modifier.clickable(onClick = onConfirm)

            ) {

                Row(

                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),

                    verticalAlignment = Alignment.CenterVertically,

                    horizontalArrangement = Arrangement.spacedBy(4.dp)

                ) {

                    Icon(

                        imageVector = Icons.Default.Check,

                        contentDescription = null,

                        tint = Color.White,

                        modifier = Modifier.size(14.dp)

                    )

                    Text(

                        text = "Add",

                        fontSize = 12.sp,

                        fontWeight = FontWeight.Bold,

                        color = Color.White

                    )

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

        modifier = Modifier.padding(start = 4.dp, bottom = 2.dp)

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

private fun CardNavRow(

    title: String,

    subtitle: String,

    icon: ImageVector,

    iconTint: Color,

    onClick: () -> Unit

) {

    Row(

        modifier = Modifier

            .fillMaxWidth()

            .clickable(onClick = onClick)

            .padding(horizontal = 16.dp, vertical = 14.dp),

        horizontalArrangement = Arrangement.SpaceBetween,

        verticalAlignment = Alignment.CenterVertically

    ) {

        Row(

            verticalAlignment = Alignment.CenterVertically,

            modifier = Modifier.weight(1f)

        ) {

            PastelIconBox(icon = icon, tint = iconTint)

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {

                Text(

                    text = title,

                    fontSize = 15.sp,

                    fontWeight = FontWeight.SemiBold,

                    color = MaterialTheme.colorScheme.onSurface

                )

                Spacer(modifier = Modifier.height(2.dp))

                Text(

                    text = subtitle,

                    fontSize = 12.sp,

                    color = MaterialTheme.colorScheme.onSurfaceVariant

                )

            }

        }

        Icon(

            imageVector = Icons.Default.ChevronRight,

            contentDescription = null,

            modifier = Modifier.size(18.dp),

            tint = MaterialTheme.colorScheme.onSurfaceVariant

        )

    }

}

