package com.creditcardmanager.app.ui.screens.finance

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.creditcardmanager.app.domain.detection.financial.FinancialDetectionHistoryItem
import com.creditcardmanager.app.domain.detection.financial.FinancialScanStatus
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScanHistoryDetailDialog(
    historyItem: FinancialDetectionHistoryItem,
    onNavigateToGmail: (() -> Unit)? = null,
    onDismiss: () -> Unit
) {
    val purplePrimary = MaterialTheme.colorScheme.primary
    val textPrimary = MaterialTheme.colorScheme.onSurface
    val textSecondary = MaterialTheme.colorScheme.onSurfaceVariant
    val emeraldSuccess = Color(0xFF10B981)
    val amberWarning = Color(0xFFF59E0B)
    val roseDanger = Color(0xFFEF4444)

    val dateFormatted = try {
        DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm a", Locale.getDefault())
            .format(Instant.ofEpochMilli(historyItem.timestamp).atZone(ZoneId.systemDefault()))
    } catch (e: Exception) {
        "Recent Scan"
    }

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 32.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.History,
                            contentDescription = null,
                            tint = purplePrimary,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Scan Details",
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            color = textPrimary
                        )
                        Text(
                            text = dateFormatted,
                            fontSize = 12.sp,
                            color = textSecondary
                        )
                    }
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))

                // Status & Scope
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Status",
                        fontSize = 13.sp,
                        color = textSecondary
                    )
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = when (historyItem.status) {
                            FinancialScanStatus.COMPLETED -> emeraldSuccess.copy(alpha = 0.15f)
                            FinancialScanStatus.FAILED -> roseDanger.copy(alpha = 0.15f)
                            FinancialScanStatus.CANCELLED -> amberWarning.copy(alpha = 0.15f)
                            else -> MaterialTheme.colorScheme.surfaceVariant
                        }
                    ) {
                        Text(
                            text = historyItem.status.name,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = when (historyItem.status) {
                                FinancialScanStatus.COMPLETED -> emeraldSuccess
                                FinancialScanStatus.FAILED -> roseDanger
                                FinancialScanStatus.CANCELLED -> amberWarning
                                else -> textSecondary
                            },
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Scan Period",
                        fontSize = 13.sp,
                        color = textSecondary
                    )
                    Text(
                        text = historyItem.dateRangeLabel,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = textPrimary
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Messages Analyzed",
                        fontSize = 13.sp,
                        color = textSecondary
                    )
                    Text(
                        text = "${historyItem.scannedCount} alerts",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = textPrimary
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Total Accounts Found",
                        fontSize = 13.sp,
                        color = textSecondary
                    )
                    Text(
                        text = "${historyItem.detectedCount} accounts",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = purplePrimary
                    )
                }

                // Category Breakdown Card
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Category Breakdown",
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = textPrimary
                        )

                        HistoryMetricRow("Credit Cards", historyItem.cardsFoundCount)
                        HistoryMetricRow("Bank Accounts", historyItem.accountsFoundCount)
                        HistoryMetricRow("Wallets", historyItem.walletsFoundCount)
                        HistoryMetricRow("Fixed Deposits", historyItem.depositsFoundCount)
                        HistoryMetricRow("Investments", historyItem.investmentsFoundCount)
                        HistoryMetricRow("Other Assets & Liabilities", historyItem.otherFoundCount)
                    }
                }

                // Sources Checked
                if (historyItem.sourcesChecked.isNotEmpty()) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "Sources Checked",
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = textPrimary
                        )
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            historyItem.sourcesChecked.forEach { src ->
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                                ) {
                                    Text(
                                        text = src,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = purplePrimary,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                // Incomplete or Unavailable Sources
                if (historyItem.incompleteSources.isNotEmpty()) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = amberWarning.copy(alpha = 0.12f),
                        border = BorderStroke(1.dp, amberWarning.copy(alpha = 0.35f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Outlined.WarningAmber,
                                    contentDescription = null,
                                    tint = amberWarning,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Incomplete / Unavailable Sources",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    color = amberWarning
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            historyItem.incompleteSources.forEach { inc ->
                                Text(
                                    text = "• $inc",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            if (historyItem.incompleteSources.any { it.contains("Gmail", ignoreCase = true) } && onNavigateToGmail != null) {
                                Spacer(modifier = Modifier.height(6.dp))
                                Row(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .clickable {
                                            onDismiss()
                                            onNavigateToGmail()
                                        }
                                        .padding(vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Connect Gmail to scan email alerts & statements →",
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = purplePrimary
                                    )
                                }
                            }
                        }
                    }
                }

                // Summary Note
                if (historyItem.summaryMessage.isNotBlank()) {
                    Text(
                        text = historyItem.summaryMessage,
                        fontSize = 12.sp,
                        color = textSecondary,
                        lineHeight = 16.sp
                    )
                }

                // Dismiss Button
                Button(
                    onClick = onDismiss,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = purplePrimary)
                ) {
                    Text("Close", fontWeight = FontWeight.Bold, color = Color.White)
                }
            }
        }
    }

@Composable
private fun HistoryMetricRow(label: String, count: Int) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            fontSize = 12.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = "$count discovered",
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}
