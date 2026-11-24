package com.creditcardmanager.app.ui.screens.dashboard

import android.Manifest
import android.app.DatePickerDialog
import android.content.Context
import android.content.pm.PackageManager
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.*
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.creditcardmanager.app.R
import com.creditcardmanager.app.domain.security.PlatformPermissionManager
import com.creditcardmanager.app.domain.detection.financial.FinancialScanStatus
import com.creditcardmanager.app.domain.detection.financial.FinancialScanType
import com.creditcardmanager.app.domain.model.DetectedAccountType
import com.creditcardmanager.app.domain.model.HistoricalScanState
import com.creditcardmanager.app.ui.navigation.Screen
import com.creditcardmanager.app.ui.theme.*
import com.creditcardmanager.app.ui.viewmodel.AppViewModel
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Calendar

/**
 * Modern, purple-branded guided onboarding journey card for Kapture Home (Today) page.
 *
 * Implements the 4-step personalized setup journey:
 * Step 0: First-Launch Welcome Experience (Get Started / Skip for Now / Learn More)
 * Step 1: Discover Financial Assets (Credit Cards primary, Bank Accounts, Other, Source Readiness Check)
 * Step 2: Historical Transaction Detection (Credit Card & Bank Txns, Presets & Custom Date Range)
 * Step 3: Explain the Results (Summary breakdown, honest 0-results explanation, next actions)
 */
@Composable
fun HomeOnboardingJourneyCard(
    currentStep: Int,
    onStepChange: (Int) -> Unit,
    onSkipOnboarding: () -> Unit,
    onNavigate: (String) -> Unit,
    viewModel: AppViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var showLearnMoreDialog by remember { mutableStateOf(false) }

    Surface(
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.5.dp, KaptureLightPurple),
        shadowElevation = 3.dp,
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp)
        ) {
            // Header Progress Indicator (for Steps 1, 2, 3)
            if (currentStep > 0) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = KapturePrimaryPurple.copy(alpha = 0.12f)
                        ) {
                            Text(
                                text = "STEP $currentStep OF 3",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = KapturePrimaryPurple,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                        Text(
                            text = when (currentStep) {
                                1 -> "Discover Accounts"
                                2 -> "Historical Transactions"
                                else -> "Results Summary"
                            },
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    TextButton(
                        onClick = onSkipOnboarding,
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = "Skip for Now",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Progress Bar
                LinearProgressIndicator(
                    progress = { currentStep / 3f },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(4.dp)
                        .clip(RoundedCornerShape(2.dp)),
                    color = KapturePrimaryPurple,
                    trackColor = KaptureLightPurple
                )

                Spacer(modifier = Modifier.height(16.dp))
            }

            AnimatedContent(
                targetState = currentStep,
                transitionSpec = {
                    if (targetState > initialState) {
                        slideInHorizontally { width -> width } + fadeIn() togetherWith
                                slideOutHorizontally { width -> -width } + fadeOut()
                    } else {
                        slideInHorizontally { width -> -width } + fadeIn() togetherWith
                                slideOutHorizontally { width -> width } + fadeOut()
                    }
                },
                label = "OnboardingStepAnimation"
            ) { step ->
                when (step) {
                    0 -> StepZeroWelcomeView(
                        onGetStarted = { onStepChange(1) },
                        onSkipForNow = onSkipOnboarding,
                        onLearnMore = { showLearnMoreDialog = true }
                    )
                    1 -> StepOneDiscoverAssetsView(
                        viewModel = viewModel,
                        onContinueToStepTwo = { onStepChange(2) },
                        onSkipStep = { onStepChange(2) },
                        onLearnMore = { showLearnMoreDialog = true }
                    )
                    2 -> StepTwoHistoricalScanView(
                        viewModel = viewModel,
                        onHistoricalScanFinished = { onStepChange(3) },
                        onSkipStep = { onStepChange(3) }
                    )
                    3 -> StepThreeExplainResultsView(
                        viewModel = viewModel,
                        onReviewTransactions = { onNavigate(Screen.UnifiedInbox.route) },
                        onViewFinancialDetails = { onNavigate(Screen.FinancialDetails.route) },
                        onConnectAnotherSource = { onNavigate(Screen.GmailSync.route) },
                        onCompleteOnboarding = {
                            viewModel.completeOnboarding("")
                            viewModel.setHomeOnboardingDismissed(true)
                        }
                    )
                }
            }
        }
    }

    // Privacy & Local Processing Learn More Dialog
    if (showLearnMoreDialog) {
        AlertDialog(
            onDismissRequest = { showLearnMoreDialog = false },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Security,
                        contentDescription = null,
                        tint = KapturePrimaryPurple,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Privacy & Consent in Kapture",
                        fontWeight = FontWeight.Bold,
                        fontSize = 17.sp
                    )
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Kapture is built strictly offline-first. Your financial data never leaves your device.",
                        fontSize = 13.5.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "• Zero Server Tracking: We do not operate financial servers. All scans run directly inside your phone's processor.\n" +
                                "• No Sensitive Credentials: Kapture never asks for bank passwords, PINs, or OTPs. Only transaction amounts, card suffixes, and merchant names are extracted.\n" +
                                "• Transparent Permissions: SMS read and notification access are used exclusively to organize cards, calculate statements, and alert you before due dates.",
                        fontSize = 12.5.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        lineHeight = 17.sp
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = { showLearnMoreDialog = false },
                    colors = ButtonDefaults.buttonColors(containerColor = KapturePrimaryPurple)
                ) {
                    Text("Got it")
                }
            }
        )
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// STEP 0: Welcome Card (First-Launch Welcome Experience)
// ─────────────────────────────────────────────────────────────────────────────
@Composable
private fun StepZeroWelcomeView(
    onGetStarted: () -> Unit,
    onSkipForNow: () -> Unit,
    onLearnMore: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // App Brand Icon Surface
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = KapturePurpleSurface,
            border = BorderStroke(1.dp, KaptureLightPurple),
            modifier = Modifier.size(68.dp)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.fillMaxSize()
            ) {
                Image(
                    painter = painterResource(id = R.drawable.app_logo),
                    contentDescription = "Kapture Logo",
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(12.dp))
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        Text(
            text = "Welcome to Kapture",
            style = MaterialTheme.typography.titleLarge.copy(
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            ),
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = "Your financial life, organized in one place.",
            style = MaterialTheme.typography.bodyMedium.copy(
                fontWeight = FontWeight.SemiBold,
                color = KapturePrimaryPurple
            ),
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Discover your financial accounts, identify transactions, and keep track of your credit cards with less manual effort.",
            style = MaterialTheme.typography.bodyMedium.copy(
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                lineHeight = 20.sp
            ),
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 4.dp)
        )

        Spacer(modifier = Modifier.height(18.dp))

        // Feature Highlights Pills Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FeaturePill(
                icon = Icons.Outlined.CreditCard,
                title = "Credit Cards",
                modifier = Modifier.weight(1f)
            )
            FeaturePill(
                icon = Icons.Outlined.Security,
                title = "100% Offline",
                modifier = Modifier.weight(1f)
            )
            FeaturePill(
                icon = Icons.Outlined.ReceiptLong,
                title = "Auto-Detect",
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(18.dp))

        // Primary: Get Started
        Button(
            onClick = onGetStarted,
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = KapturePrimaryPurple),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
        ) {
            Text(
                text = "Get Started",
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                color = Color.White
            )
            Spacer(modifier = Modifier.width(6.dp))
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = null,
                modifier = Modifier.size(16.dp),
                tint = Color.White
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Secondary: Skip for Now
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextButton(
                onClick = onLearnMore,
                contentPadding = PaddingValues(horizontal = 4.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.Info,
                    contentDescription = null,
                    modifier = Modifier.size(14.dp),
                    tint = KapturePrimaryPurple
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "Learn More",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = KapturePrimaryPurple
                )
            }

            TextButton(
                onClick = onSkipForNow,
                contentPadding = PaddingValues(horizontal = 4.dp)
            ) {
                Text(
                    text = "Skip for Now",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Text(
            text = "You can complete or resume setup anytime from Financial Details or Settings.",
            style = MaterialTheme.typography.bodySmall.copy(
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.75f),
                textAlign = TextAlign.Center
            ),
            modifier = Modifier.padding(top = 2.dp)
        )
    }
}

@Composable
private fun FeaturePill(
    icon: ImageVector,
    title: String,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = KapturePurpleSurface,
        border = BorderStroke(1.dp, KaptureLightPurple),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(vertical = 8.dp, horizontal = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = KapturePrimaryPurple,
                modifier = Modifier.size(14.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = title,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// STEP 1: Discover Financial Assets
// ─────────────────────────────────────────────────────────────────────────────
@Composable
private fun StepOneDiscoverAssetsView(
    viewModel: AppViewModel,
    onContinueToStepTwo: () -> Unit,
    onSkipStep: () -> Unit,
    onLearnMore: () -> Unit
) {
    val context = LocalContext.current
    val detectionState by viewModel.financialDetectionState.collectAsState()
    val isScanning = detectionState.status == FinancialScanStatus.SCANNING
    val hasCompleted = detectionState.status == FinancialScanStatus.COMPLETED

    // Selectable Category States
    var includeCreditCards by remember { mutableStateOf(true) }
    var includeBankAccounts by remember { mutableStateOf(true) }
    var includeOther by remember { mutableStateOf(false) }

    // Source Readiness Check
    val hasTelephony = remember { context.packageManager.hasSystemFeature(PackageManager.FEATURE_TELEPHONY) }
    var isSmsGranted by remember { mutableStateOf(PlatformPermissionManager.isSmsReadGranted(context)) }
    var isNotifGranted by remember { mutableStateOf(PlatformPermissionManager.isNotificationListenerEnabled(context)) }
    val googleProfile by viewModel.userProfile.collectAsState()
    val isGmailConnected = googleProfile != null

    val smsPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        isSmsGranted = granted
        if (granted) {
            Toast.makeText(context, "SMS read permission granted", Toast.LENGTH_SHORT).show()
        }
    }

    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = "Let's find your financial accounts",
            style = MaterialTheme.typography.titleMedium.copy(
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )
        )

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = "Kapture can help identify supported financial accounts from authorized information available on your device.",
            style = MaterialTheme.typography.bodySmall.copy(
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                lineHeight = 17.sp
            )
        )

        Spacer(modifier = Modifier.height(14.dp))

        // Categories Selection
        Text(
            text = "CHOOSE WHAT TO DISCOVER",
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            letterSpacing = 0.6.sp
        )

        Spacer(modifier = Modifier.height(8.dp))

        // 1. Credit Cards (Most Prominent / Primary Focus)
        CategorySelectableCard(
            title = "Credit Cards",
            subtitle = "Identify cards, statement dates, dues & limits",
            icon = Icons.Default.CreditCard,
            isSelected = includeCreditCards,
            isPrimary = true,
            badge = "Primary Focus",
            onToggle = { includeCreditCards = !includeCreditCards }
        )

        Spacer(modifier = Modifier.height(8.dp))

        // 2. Bank Accounts
        CategorySelectableCard(
            title = "Bank Accounts",
            subtitle = "Identify savings & current accounts and balances",
            icon = Icons.Default.AccountBalance,
            isSelected = includeBankAccounts,
            isPrimary = false,
            badge = null,
            onToggle = { includeBankAccounts = !includeBankAccounts }
        )

        Spacer(modifier = Modifier.height(8.dp))

        // 3. Other Financial Categories (Optional)
        CategorySelectableCard(
            title = "Other Financial Categories",
            subtitle = "Fixed deposits, wallets, investments & loans",
            icon = Icons.Outlined.Savings,
            isSelected = includeOther,
            isPrimary = false,
            badge = "Optional",
            onToggle = { includeOther = !includeOther }
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Source Readiness Check Section
        Text(
            text = "SOURCE READINESS CHECK",
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            letterSpacing = 0.6.sp
        )

        Spacer(modifier = Modifier.height(8.dp))

        // Source 1: SMS Access
        SourceReadinessItem(
            name = "Device SMS Alerts",
            description = "Scans local bank transaction alerts and statements offline.",
            status = when {
                !hasTelephony -> SourceStatus.UNAVAILABLE
                isSmsGranted -> SourceStatus.READY
                else -> SourceStatus.PERMISSION_REQUIRED
            },
            onFixClick = {
                if (hasTelephony && !isSmsGranted) {
                    smsPermissionLauncher.launch(Manifest.permission.READ_SMS)
                }
            }
        )

        Spacer(modifier = Modifier.height(6.dp))

        // Source 2: Banking Notifications
        SourceReadinessItem(
            name = "Banking Notifications",
            description = "Detects real-time transaction alerts from banking apps.",
            status = if (isNotifGranted) SourceStatus.READY else SourceStatus.PERMISSION_REQUIRED,
            onFixClick = {
                PlatformPermissionManager.openNotificationListenerSettings(context)
            }
        )

        Spacer(modifier = Modifier.height(6.dp))

        // Source 3: Gmail Sync
        SourceReadinessItem(
            name = "Gmail Synchronization",
            description = "Reads official e-statements and bills from your Google account.",
            status = if (isGmailConnected) SourceStatus.READY else SourceStatus.NOT_CONNECTED,
            onFixClick = null
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Live Scanning Progress Indicator
        if (isScanning) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = KapturePurpleSurface,
                border = BorderStroke(1.dp, KaptureLightPurple),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(24.dp),
                        strokeWidth = 2.5.dp,
                        color = KapturePrimaryPurple
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = detectionState.currentSource.ifBlank { "Scanning for accounts..." },
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "Scanned: ${detectionState.scannedCount} • Found: ${detectionState.detectedCount}",
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
        }

        // Summary View when completed
        if (hasCompleted) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = KaptureTealSuccess.copy(alpha = 0.08f),
                border = BorderStroke(1.dp, KaptureTealSuccess.copy(alpha = 0.35f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = KaptureTealSuccess,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Account Discovery Complete",
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontWeight = FontWeight.Bold,
                                color = KaptureTealSuccess
                            )
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    val cardsFound = detectionState.cardsFoundCount
                    val accountsFound = detectionState.accountsFoundCount
                    Text(
                        text = if (cardsFound > 0 || accountsFound > 0) {
                            "Identified $cardsFound credit card(s) and $accountsFound bank account(s) across authorized sources."
                        } else {
                            "No matching financial accounts found in scanned SMS. Bank alerts may use a custom format or permissions might be required. You can always add credit cards manually."
                        },
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = MaterialTheme.colorScheme.onSurface,
                            lineHeight = 16.sp
                        )
                    )
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
        }

        // Action Buttons
        if (hasCompleted) {
            Button(
                onClick = onContinueToStepTwo,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = KapturePrimaryPurple),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(46.dp)
            ) {
                Text("Continue to Past Transactions", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Spacer(modifier = Modifier.width(6.dp))
                Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(16.dp))
            }
        } else {
            Button(
                onClick = {
                    if (!includeCreditCards && !includeBankAccounts && !includeOther) {
                        Toast.makeText(context, "Please select at least one category to discover", Toast.LENGTH_SHORT).show()
                        return@Button
                    }
                    if (!isSmsGranted && hasTelephony) {
                        smsPermissionLauncher.launch(Manifest.permission.READ_SMS)
                        return@Button
                    }
                    viewModel.startFinancialDetectionScan(
                        context = context,
                        scanType = FinancialScanType.ALL_TIME,
                        includeCreditCards = includeCreditCards,
                        includeBankAccounts = includeBankAccounts,
                        includeOther = includeOther
                    )
                },
                enabled = !isScanning,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = KapturePrimaryPurple),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(46.dp)
            ) {
                Icon(Icons.Outlined.Search, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (isScanning) "Discovering Accounts..." else "Discover Selected Accounts",
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(onClick = onLearnMore) {
                    Text("Learn More", fontSize = 12.sp, color = KapturePrimaryPurple)
                }

                TextButton(onClick = onSkipStep) {
                    Text("Skip This Step", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}

@Composable
private fun CategorySelectableCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    isSelected: Boolean,
    isPrimary: Boolean,
    badge: String?,
    onToggle: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = if (isSelected) {
            if (isPrimary) KapturePurpleSurface else MaterialTheme.colorScheme.surface
        } else MaterialTheme.colorScheme.surface.copy(alpha = 0.6f),
        border = BorderStroke(
            if (isSelected && isPrimary) 1.5.dp else 1.dp,
            if (isSelected) KapturePrimaryPurple else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
        ),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onToggle() }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(if (isSelected) KapturePrimaryPurple.copy(alpha = 0.14f) else MaterialTheme.colorScheme.surfaceVariant),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (isSelected) KapturePrimaryPurple else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp)
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontWeight = if (isPrimary) FontWeight.Bold else FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    )
                    if (badge != null) {
                        Spacer(modifier = Modifier.width(6.dp))
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = if (isPrimary) KapturePrimaryPurple.copy(alpha = 0.15f) else MaterialTheme.colorScheme.surfaceVariant
                        ) {
                            Text(
                                text = badge,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isPrimary) KapturePrimaryPurple else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 11.5.sp
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Checkbox(
                checked = isSelected,
                onCheckedChange = { onToggle() },
                colors = CheckboxDefaults.colors(
                    checkedColor = KapturePrimaryPurple,
                    checkmarkColor = Color.White
                )
            )
        }
    }
}

private enum class SourceStatus(val label: String, val fg: Color) {
    READY("Ready", Color(0xFF10B981)),
    PERMISSION_REQUIRED("Permission Needed", Color(0xFFF59E0B)),
    NOT_CONNECTED("Not Connected", Color(0xFF94A3B8)),
    UNAVAILABLE("Unavailable", Color(0xFFEF4444));

    val bg: Color get() = fg.copy(alpha = 0.15f)
}

@Composable
private fun SourceReadinessItem(
    name: String,
    description: String,
    status: SourceStatus,
    onFixClick: (() -> Unit)?
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                Text(
                    text = name,
                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = description,
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 11.sp
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = status.bg
                ) {
                    Text(
                        text = status.label,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = status.fg,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                    )
                }

                if (onFixClick != null && status == SourceStatus.PERMISSION_REQUIRED) {
                    Spacer(modifier = Modifier.width(6.dp))
                    IconButton(
                        onClick = onFixClick,
                        modifier = Modifier.size(28.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.ChevronRight,
                            contentDescription = "Authorize",
                            tint = KapturePrimaryPurple,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// STEP 2: Historical Transaction Detection
// ─────────────────────────────────────────────────────────────────────────────
@Composable
private fun StepTwoHistoricalScanView(
    viewModel: AppViewModel,
    onHistoricalScanFinished: () -> Unit,
    onSkipStep: () -> Unit
) {
    val context = LocalContext.current
    val scanState by viewModel.historicalScanState.collectAsState()
    val isScanning = scanState is HistoricalScanState.Scanning
    val isCompleted = scanState is HistoricalScanState.Completed

    // Auto-advance to results when historical scan completes
    LaunchedEffect(isCompleted) {
        if (isCompleted) {
            onHistoricalScanFinished()
        }
    }

    // Category options
    var detectCreditCardTxns by remember { mutableStateOf(true) }
    var detectBankTxns by remember { mutableStateOf(true) }

    // Scan Period Presets
    var selectedPeriod by remember { mutableStateOf("180_DAYS") }
    var customStartDate by remember { mutableStateOf<LocalDate?>(null) }
    var customEndDate by remember { mutableStateOf<LocalDate?>(null) }
    var dateError by remember { mutableStateOf<String?>(null) }

    val periods = listOf(
        "30_DAYS" to "Last 30 Days",
        "90_DAYS" to "Last 90 Days",
        "180_DAYS" to "Last 6 Months",
        "ALL_TIME" to "All Time",
        "CUSTOM" to "Custom Date Range"
    )

    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = "Find your past transactions",
            style = MaterialTheme.typography.titleMedium.copy(
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )
        )

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = "Kapture can review supported historical messages and notifications to identify financial transactions and reduce manual entry.",
            style = MaterialTheme.typography.bodySmall.copy(
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                lineHeight = 17.sp
            )
        )

        Spacer(modifier = Modifier.height(14.dp))

        // Categories to detect
        Text(
            text = "TRANSACTION CATEGORIES",
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            letterSpacing = 0.6.sp
        )

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = if (detectCreditCardTxns) KapturePurpleSurface else MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, if (detectCreditCardTxns) KapturePrimaryPurple else MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier
                    .weight(1f)
                    .clickable { detectCreditCardTxns = !detectCreditCardTxns }
            ) {
                Row(
                    modifier = Modifier.padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(
                        checked = detectCreditCardTxns,
                        onCheckedChange = { detectCreditCardTxns = it },
                        colors = CheckboxDefaults.colors(checkedColor = KapturePrimaryPurple)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Credit Cards",
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = if (detectBankTxns) KapturePurpleSurface else MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, if (detectBankTxns) KapturePrimaryPurple else MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier
                    .weight(1f)
                    .clickable { detectBankTxns = !detectBankTxns }
            ) {
                Row(
                    modifier = Modifier.padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(
                        checked = detectBankTxns,
                        onCheckedChange = { detectBankTxns = it },
                        colors = CheckboxDefaults.colors(checkedColor = KapturePrimaryPurple)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Bank Accounts",
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Period Selection
        Text(
            text = "SCAN PERIOD",
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            letterSpacing = 0.6.sp
        )

        Spacer(modifier = Modifier.height(8.dp))

        // Presets Chips Grid
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                periods.take(3).forEach { (key, label) ->
                    FilterChip(
                        selected = selectedPeriod == key,
                        onClick = {
                            selectedPeriod = key
                            dateError = null
                        },
                        label = { Text(label, fontSize = 12.sp, fontWeight = FontWeight.Medium) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = KapturePrimaryPurple,
                            selectedLabelColor = Color.White
                        ),
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                periods.drop(3).forEach { (key, label) ->
                    FilterChip(
                        selected = selectedPeriod == key,
                        onClick = {
                            selectedPeriod = key
                            dateError = null
                        },
                        label = { Text(label, fontSize = 12.sp, fontWeight = FontWeight.Medium) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = KapturePrimaryPurple,
                            selectedLabelColor = Color.White
                        ),
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Custom Date Range Picker Container (Available to all users)
        AnimatedVisibility(visible = selectedPeriod == "CUSTOM") {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 10.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(KapturePurpleSurface)
                    .padding(12.dp)
            ) {
                Text(
                    text = "Custom Date Range (All Users)",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = KapturePrimaryPurple
                )

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Start Date Button
                    OutlinedButton(
                        onClick = {
                            val now = Calendar.getInstance()
                            DatePickerDialog(
                                context,
                                { _, y, m, d ->
                                    customStartDate = LocalDate.of(y, m + 1, d)
                                    dateError = null
                                },
                                now.get(Calendar.YEAR),
                                now.get(Calendar.MONTH),
                                now.get(Calendar.DAY_OF_MONTH)
                            ).show()
                        },
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.outlinedButtonColors(containerColor = Color.White),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = customStartDate?.format(DateTimeFormatter.ofPattern("dd MMM yyyy")) ?: "Start Date",
                            fontSize = 11.5.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    // End Date Button
                    OutlinedButton(
                        onClick = {
                            val now = Calendar.getInstance()
                            DatePickerDialog(
                                context,
                                { _, y, m, d ->
                                    customEndDate = LocalDate.of(y, m + 1, d)
                                    dateError = null
                                },
                                now.get(Calendar.YEAR),
                                now.get(Calendar.MONTH),
                                now.get(Calendar.DAY_OF_MONTH)
                            ).show()
                        },
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.outlinedButtonColors(containerColor = Color.White),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = customEndDate?.format(DateTimeFormatter.ofPattern("dd MMM yyyy")) ?: "End Date",
                            fontSize = 11.5.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                if (dateError != null) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = dateError ?: "",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = KaptureRedError
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = "Actual historical coverage may vary depending on device SMS retention and source permissions.",
            style = MaterialTheme.typography.bodySmall.copy(
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.75f)
            )
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Scanning in Progress Card
        if (isScanning) {
            val scan = scanState as HistoricalScanState.Scanning
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = KapturePurpleSurface,
                border = BorderStroke(1.dp, KaptureLightPurple),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                strokeWidth = 2.dp,
                                color = KapturePrimaryPurple
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = "Scanning Past Transactions...",
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold)
                            )
                        }

                        TextButton(
                            onClick = { viewModel.cancelHistoricalDataScan() },
                            contentPadding = PaddingValues(horizontal = 6.dp)
                        ) {
                            Text("Cancel", color = KaptureRedError, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = "Source: ${scan.source}",
                        style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    val progressFraction = if (scan.total > 0) (scan.progress.toFloat() / scan.total.toFloat()).coerceIn(0f, 1f) else 0f
                    LinearProgressIndicator(
                        progress = { progressFraction },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(3.dp)),
                        color = KapturePrimaryPurple,
                        trackColor = KaptureLightPurple
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Scanned: ${scan.scannedCount}",
                            fontSize = 11.5.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "Detected: ${scan.detectedCount}",
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = KapturePrimaryPurple
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(14.dp))
        }

        // Action Buttons
        if (!isScanning) {
            Button(
                onClick = {
                    if (!detectCreditCardTxns && !detectBankTxns) {
                        Toast.makeText(context, "Please select at least one transaction category", Toast.LENGTH_SHORT).show()
                        return@Button
                    }

                    var startMillis: Long? = null
                    var endMillis: Long? = null
                    var daysBack = 180

                    if (selectedPeriod == "CUSTOM") {
                        if (customStartDate == null || customEndDate == null) {
                            dateError = "Please select both start and end dates."
                            return@Button
                        }
                        if (customStartDate!!.isAfter(customEndDate)) {
                            dateError = "Start date cannot be after end date."
                            return@Button
                        }
                        val zone = ZoneId.systemDefault()
                        startMillis = customStartDate!!.atStartOfDay(zone).toInstant().toEpochMilli()
                        endMillis = customEndDate!!.atTime(23, 59, 59, 999_000_000).atZone(zone).toInstant().toEpochMilli()
                        daysBack = 0
                    } else {
                        when (selectedPeriod) {
                            "30_DAYS" -> daysBack = 30
                            "90_DAYS" -> daysBack = 90
                            "180_DAYS" -> daysBack = 180
                            "ALL_TIME" -> daysBack = 0
                        }
                    }

                    dateError = null
                    viewModel.startHistoricalDataScan(
                        context = context,
                        daysBack = daysBack,
                        startDate = startMillis,
                        endDate = endMillis,
                        includeCreditCards = detectCreditCardTxns,
                        includeBankAccounts = detectBankTxns
                    )
                },
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = KapturePrimaryPurple),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(46.dp)
            ) {
                Icon(Icons.Outlined.History, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Start Historical Scan", fontWeight = FontWeight.Bold, fontSize = 14.sp)
            }

            Spacer(modifier = Modifier.height(6.dp))

            TextButton(
                onClick = onSkipStep,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            ) {
                Text("Skip for Now", fontSize = 12.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// STEP 3: Explain the Results (Completion Screen)
// ─────────────────────────────────────────────────────────────────────────────
@Composable
private fun StepThreeExplainResultsView(
    viewModel: AppViewModel,
    onReviewTransactions: () -> Unit,
    onViewFinancialDetails: () -> Unit,
    onConnectAnotherSource: () -> Unit,
    onCompleteOnboarding: () -> Unit
) {
    val context = LocalContext.current
    val detectedAccounts by viewModel.detectedAccounts.collectAsState()
    val cards by viewModel.cards.collectAsState()
    val activeRecords by viewModel.activeFinancialRecords.collectAsState()
    val inboxCount by viewModel.totalPendingInboxCount.collectAsState()
    val lastScanSummary by viewModel.lastScanSummary.collectAsState()

    val totalCards = cards.size + detectedAccounts.count { it.accountType == DetectedAccountType.CREDIT_CARD }
    val totalBankAccounts = activeRecords.count { it.category == com.creditcardmanager.app.domain.model.FinancialCategory.BANK_ACCOUNT } +
            detectedAccounts.count { it.accountType == DetectedAccountType.BANK_ACCOUNT }
    val totalTransactionsSaved = lastScanSummary?.transactionsNew ?: 0
    val totalNeedsReview = inboxCount

    val hasAnyFound = totalCards > 0 || totalBankAccounts > 0 || totalTransactionsSaved > 0 || totalNeedsReview > 0

    val isSmsGranted = PlatformPermissionManager.isSmsReadGranted(context)
    val isNotifGranted = PlatformPermissionManager.isNotificationListenerEnabled(context)

    Column(modifier = Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(if (hasAnyFound) KaptureTealSuccess.copy(alpha = 0.15f) else KaptureAmberWarning.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (hasAnyFound) Icons.Default.CheckCircle else Icons.Outlined.Info,
                    contentDescription = null,
                    tint = if (hasAnyFound) KaptureTealSuccess else KaptureAmberWarning,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column {
                Text(
                    text = "Your financial discovery is complete",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                )
                Text(
                    text = "Kapture has finished checking the sources you selected.",
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (hasAnyFound) {
            // Results Breakdown Cards Grid
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ResultMetricCard(
                    title = "Credit Cards",
                    value = "$totalCards",
                    icon = Icons.Default.CreditCard,
                    tint = KapturePrimaryPurple,
                    modifier = Modifier.weight(1f)
                )
                ResultMetricCard(
                    title = "Bank Accounts",
                    value = "$totalBankAccounts",
                    icon = Icons.Default.AccountBalance,
                    tint = KaptureTealSuccess,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ResultMetricCard(
                    title = "Auto-Saved",
                    value = "$totalTransactionsSaved",
                    icon = Icons.Default.ReceiptLong,
                    tint = KapturePrimaryPurple,
                    modifier = Modifier.weight(1f)
                )
                ResultMetricCard(
                    title = "Needs Review",
                    value = "$totalNeedsReview",
                    icon = Icons.Default.PendingActions,
                    tint = if (totalNeedsReview > 0) KaptureAmberWarning else KaptureTealSuccess,
                    modifier = Modifier.weight(1f)
                )
            }
        } else {
            // Honest 0-Results Card with Helpful Guidance
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = KapturePurpleSurface,
                border = BorderStroke(1.dp, KaptureLightPurple),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp)
                ) {
                    Text(
                        text = "No matching financial records were found",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Your bank SMS alerts may be stored in a separate messaging application, or permissions may be restricted. You can easily add your credit card details manually to get started immediately.",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        lineHeight = 16.sp
                    )
                }
            }
        }

        // Sources Needing Attention
        if (!isSmsGranted || !isNotifGranted) {
            Spacer(modifier = Modifier.height(10.dp))
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = KaptureAmberWarning.copy(alpha = 0.1f),
                border = BorderStroke(1.dp, KaptureAmberWarning.copy(alpha = 0.35f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Warning,
                        contentDescription = null,
                        tint = KaptureAmberWarning,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Attention: Some sources could not be checked due to missing permissions.",
                        fontSize = 11.5.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Next Action Buttons
        Button(
            onClick = {
                onCompleteOnboarding()
                onReviewTransactions()
            },
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = KapturePrimaryPurple),
            modifier = Modifier
                .fillMaxWidth()
                .height(46.dp)
        ) {
            Icon(Icons.Outlined.RateReview, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("Review Transactions", fontWeight = FontWeight.Bold, fontSize = 14.sp)
        }

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedButton(
                onClick = {
                    onCompleteOnboarding()
                    onViewFinancialDetails()
                },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.weight(1f)
            ) {
                Text("Financial Details", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            }

            OutlinedButton(
                onClick = onConnectAnotherSource,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.weight(1f)
            ) {
                Text("Connect Source", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        TextButton(
            onClick = onCompleteOnboarding,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        ) {
            Text("Finish & Open Dashboard", fontSize = 12.5.sp, fontWeight = FontWeight.Bold, color = KapturePrimaryPurple)
        }
    }
}

@Composable
private fun ResultMetricCard(
    title: String,
    value: String,
    icon: ImageVector,
    tint: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(tint.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(18.dp))
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column {
                Text(
                    text = value,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 11.sp
                    )
                )
            }
        }
    }
}
