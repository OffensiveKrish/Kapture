package com.creditcardmanager.app.ui.screens.dashboard

import android.content.Context
import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.creditcardmanager.app.domain.security.PlatformPermissionManager
import com.creditcardmanager.app.ui.navigation.Screen
import com.creditcardmanager.app.ui.theme.*
import com.creditcardmanager.app.ui.viewmodel.AppViewModel

/**
 * Personalized Recommendations section on Home (Today) page.
 *
 * Provides actionable, context-aware suggestions derived from actual application state:
 * - Empty credit card portfolio -> Prompt to discover or add cards
 * - Account discovery incomplete -> Prompt to discover accounts
 * - Historical scanning incomplete -> Prompt to scan past transactions
 * - Pending transaction reviews -> Prompt to review inbox
 * - Disconnected sources -> Prompt to reconnect or grant permissions
 * - All complete -> "You're all set" status confirmation
 */
@Composable
fun HomeRecommendationsSection(
    viewModel: AppViewModel,
    onNavigate: (String) -> Unit,
    onStartAccountDiscovery: () -> Unit,
    onStartHistoricalScan: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val cards by viewModel.cards.collectAsState()
    val isAccountDiscoveryCompleted by viewModel.isAccountDiscoveryCompleted.collectAsState()
    val isHistoricalScanCompleted by viewModel.isHistoricalScanCompleted.collectAsState()
    val inboxCount by viewModel.totalPendingInboxCount.collectAsState()
    val dismissedRecommendations by viewModel.dismissedRecommendations.collectAsState()

    val isSmsGranted = PlatformPermissionManager.isSmsReadGranted(context)
    val isNotifGranted = PlatformPermissionManager.isNotificationListenerEnabled(context)

    // Build current active recommendation derived from actual state
    val recommendation: RecommendationData? = remember(
        cards.size,
        isAccountDiscoveryCompleted,
        isHistoricalScanCompleted,
        inboxCount,
        isSmsGranted,
        isNotifGranted,
        dismissedRecommendations
    ) {
        when {
            // 1. Transactions requiring review
            inboxCount > 0 && !dismissedRecommendations.contains("RECOM_REVIEW_TXNS") -> {
                RecommendationData(
                    id = "RECOM_REVIEW_TXNS",
                    title = "Some transactions need your attention",
                    description = "$inboxCount pending transactions detected from your alerts are waiting for your review.",
                    icon = Icons.Outlined.RateReview,
                    iconTint = KaptureAmberWarning,
                    actionLabel = "Review Transactions",
                    onAction = { onNavigate(Screen.UnifiedInbox.route) }
                )
            }

            // 2. No credit cards configured
            cards.isEmpty() && !dismissedRecommendations.contains("RECOM_NO_CARDS") -> {
                RecommendationData(
                    id = "RECOM_NO_CARDS",
                    title = "Let's get your credit cards organized",
                    description = "Discover your cards from device SMS or add one manually to start tracking billing cycles.",
                    icon = Icons.Outlined.CreditCard,
                    iconTint = KapturePrimaryPurple,
                    actionLabel = "Discover Credit Cards",
                    onAction = onStartAccountDiscovery
                )
            }

            // 3. Account discovery has not been completed
            !isAccountDiscoveryCompleted && !dismissedRecommendations.contains("RECOM_DISCOVER_ACCOUNTS") -> {
                RecommendationData(
                    id = "RECOM_DISCOVER_ACCOUNTS",
                    title = "Find the financial accounts you want Kapture to track",
                    description = "Identify your supported credit cards and bank accounts from local authorized alerts.",
                    icon = Icons.Outlined.AccountBalance,
                    iconTint = KapturePrimaryPurple,
                    actionLabel = "Discover Accounts",
                    onAction = onStartAccountDiscovery
                )
            }

            // 4. Historical scanning has not been completed
            !isHistoricalScanCompleted && !dismissedRecommendations.contains("RECOM_HISTORICAL_SCAN") -> {
                RecommendationData(
                    id = "RECOM_HISTORICAL_SCAN",
                    title = "Check your past transactions to get started",
                    description = "Scan historical messages to detect previous statements and past spending records.",
                    icon = Icons.Outlined.History,
                    iconTint = KapturePrimaryPurple,
                    actionLabel = "Start Historical Scan",
                    onAction = onStartHistoricalScan
                )
            }

            // 5. Source disconnected or permissions missing
            (!isSmsGranted || !isNotifGranted) && !dismissedRecommendations.contains("RECOM_SOURCE_DISCONNECTED") -> {
                val missingSource = if (!isSmsGranted) "SMS access" else "Notification access"
                RecommendationData(
                    id = "RECOM_SOURCE_DISCONNECTED",
                    title = "Reconnect your selected source to improve transaction coverage",
                    description = "Grant $missingSource so Kapture can automatically detect transactions in the background.",
                    icon = Icons.Outlined.SettingsSuggest,
                    iconTint = KaptureAmberWarning,
                    actionLabel = "Check Source Settings",
                    onAction = { onNavigate(Screen.AutoTrackTransactions.route) }
                )
            }

            // 6. Setup is complete and no action needed
            else -> {
                null
            }
        }
    }

    if (recommendation != null) {
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
            tonalElevation = 1.dp,
            modifier = modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(recommendation.iconTint.copy(alpha = 0.12f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = recommendation.icon,
                            contentDescription = null,
                            tint = recommendation.iconTint,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top
                        ) {
                            Text(
                                text = recommendation.title,
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                ),
                                modifier = Modifier.weight(1f).padding(end = 4.dp)
                            )

                            if (recommendation.id != "RECOM_ALL_SET") {
                                IconButton(
                                    onClick = { viewModel.dismissRecommendation(recommendation.id) },
                                    modifier = Modifier.size(20.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = "Dismiss recommendation",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(3.dp))

                        Text(
                            text = recommendation.description,
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontSize = 12.sp,
                                lineHeight = 16.sp
                            )
                        )
                    }
                }

                if (recommendation.actionLabel != null && recommendation.onAction != null) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Button(
                        onClick = recommendation.onAction,
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = KapturePrimaryPurple),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                        modifier = Modifier
                            .align(Alignment.End)
                            .height(34.dp)
                    ) {
                        Text(
                            text = recommendation.actionLabel,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }
            }
        }
    }
}

private data class RecommendationData(
    val id: String,
    val title: String,
    val description: String,
    val icon: ImageVector,
    val iconTint: Color,
    val actionLabel: String?,
    val onAction: (() -> Unit)?
)
