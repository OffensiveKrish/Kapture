package com.creditcardmanager.app.ui.screens.settings

import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.FactCheck
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Payment
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.creditcardmanager.app.ui.components.AppTopBar
import com.creditcardmanager.app.ui.theme.Amber500
import com.creditcardmanager.app.ui.theme.ElectricBlue
import com.creditcardmanager.app.ui.theme.Emerald500
import com.creditcardmanager.app.ui.theme.Indigo500
import com.creditcardmanager.app.ui.theme.Purple500
import com.creditcardmanager.app.ui.theme.Rose500

enum class FormulaCategory(val label: String) {
    ALL("All Formulas"),
    BALANCES("Balances & Limits"),
    CYCLES("Cycles & Due"),
    SAVINGS("Health & Waiver"),
    AUDIT("Reconciliation")
}

data class FinancialFormulaItem(
    val id: Int,
    val title: String,
    val category: FormulaCategory,
    val categoryBadge: String,
    val icon: ImageVector,
    val accentColor: Color,
    val formula: String,
    val explanation: String,
    val proTip: String
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HelpGuideScreen(
    onNavigateUp: () -> Unit
) {
    var selectedCategory by remember { mutableStateOf(FormulaCategory.ALL) }
    var searchQuery by remember { mutableStateOf("") }
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current

    val formulas = remember {
        listOf(
            FinancialFormulaItem(
                id = 1,
                title = "Current Outstanding Balance",
                category = FormulaCategory.BALANCES,
                categoryBadge = "CORE LIABILITY",
                icon = Icons.Default.AccountBalanceWallet,
                accentColor = ElectricBlue,
                formula = "Opening Balance + Purchases + Fees/Interest - Refunds/Reversals - Completed Payments",
                explanation = "Tracks your exact cumulative financial liability across all active cards. Unsettled or pending payments do not deduct from your liability until they are marked as completed.",
                proTip = "Reflects both billed statements and current unbilled transactions so you never get surprised at month-end."
            ),
            FinancialFormulaItem(
                id = 2,
                title = "Available Credit Headroom",
                category = FormulaCategory.BALANCES,
                categoryBadge = "SAFETY MARGIN",
                icon = Icons.Default.CreditCard,
                accentColor = Emerald500,
                formula = "Total Assigned Credit Limit - Current Outstanding Balance",
                explanation = "Calculates the real-time purchasing headroom remaining before reaching the bank's maximum sanctioned limit. Prevents overlimit fees and transaction declines.",
                proTip = "Spending into your last 10% of available credit negatively impacts credit bureau scores (CIBIL/Experian)."
            ),
            FinancialFormulaItem(
                id = 3,
                title = "Credit Utilization Ratio",
                category = FormulaCategory.SAVINGS,
                categoryBadge = "BUREAU SCORE",
                icon = Icons.Default.Speed,
                accentColor = Amber500,
                formula = "(Total Outstanding Balance ÷ Total Combined Credit Limit) × 100%",
                explanation = "Represents the percentage of your approved credit you are currently utilizing. High utilization signals credit hunger to financial institutions and lowers your credit rating.",
                proTip = "Keep utilization strictly below 30% for a prime score. The app provides amber warnings above 30% and rose alerts above 70%."
            ),
            FinancialFormulaItem(
                id = 4,
                title = "Interest-Free Grace Period",
                category = FormulaCategory.CYCLES,
                categoryBadge = "CASHFLOW EDGE",
                icon = Icons.Default.DateRange,
                accentColor = Indigo500,
                formula = "(Statement Cutoff Date - Swipe Date) + (Payment Due Date - Statement Cutoff Date)",
                explanation = "The maximum number of interest-free days you enjoy when making a purchase. In India, most issuers offer 20 to 25 days following the 30-day billing cycle, totaling 45 to 55 days.",
                proTip = "Always use the card whose statement date has most recently passed to maximize zero-interest credit runway."
            ),
            FinancialFormulaItem(
                id = 5,
                title = "Minimum Amount Due (MAD)",
                category = FormulaCategory.CYCLES,
                categoryBadge = "RBI REGULATION",
                icon = Icons.Default.Payment,
                accentColor = Rose500,
                formula = "Max(5% of Statement Balance + Taxes + Overlimit + EMI Installments, Floor ₹200-₹500)",
                explanation = "The minimum mandatory payment mandated by RBI guidelines to prevent late payment penalties and reporting of 30+ DPD defaults to credit bureaus.",
                proTip = "Warning: Paying only MAD retains late fee exemption, but finance charges (up to 42% APR + GST) accrue retroactively on all transactions from the date of swipe."
            ),
            FinancialFormulaItem(
                id = 6,
                title = "Annual Fee Waiver Progress",
                category = FormulaCategory.SAVINGS,
                categoryBadge = "FEE EXEMPTION",
                icon = Icons.Default.WorkspacePremium,
                accentColor = Purple500,
                formula = "(Eligible Spending in Card Anniversary Year ÷ Target Annual Spend Threshold) × 100%",
                explanation = "Measures qualifying expenditures toward eliminating your annual renewal fee. Bank rules exclude ATM cash advances, wallet reloads, reversals, and finance charges.",
                proTip = "Use the Fee Waiver Tracker under Cards to see remaining days and target spend run-rate needed."
            ),
            FinancialFormulaItem(
                id = 7,
                title = "Statement Reconciliation Discrepancy",
                category = FormulaCategory.AUDIT,
                categoryBadge = "LEDGER AUDIT",
                icon = Icons.Default.FactCheck,
                accentColor = Emerald500,
                formula = "Bank Reported PDF/SMS Total - Sum(Verified Ledger Swipes + Linked EMIs + Billed Fees)",
                explanation = "Validates your local ledger against the official credit card statement. A zero discrepancy confirms full reconciliation with zero untracked bank debits.",
                proTip = "A positive discrepancy flags unrecorded bank charges, annual fees, or forgotten offline card transactions."
            ),
            FinancialFormulaItem(
                id = 8,
                title = "Daily Finance Charge (APR)",
                category = FormulaCategory.CYCLES,
                categoryBadge = "INTEREST COST",
                icon = Icons.Default.TrendingUp,
                accentColor = Rose500,
                formula = "(Carried Balance × (Monthly APR% × 12 ÷ 365) × Days Elapsed) + 18% GST",
                explanation = "When a card statement is not settled 100% by the due date, interest is calculated on daily carried balances without grace period protection.",
                proTip = "Always settle total dues before the due date to protect your grace period and avoid recurring 18% GST on interest charges."
            )
        )
    }

    val filteredFormulas = remember(selectedCategory, searchQuery, formulas) {
        formulas.filter { item ->
            val matchesCategory = (selectedCategory == FormulaCategory.ALL || item.category == selectedCategory)
            val matchesSearch = searchQuery.isBlank() ||
                    item.title.contains(searchQuery, ignoreCase = true) ||
                    item.formula.contains(searchQuery, ignoreCase = true) ||
                    item.explanation.contains(searchQuery, ignoreCase = true) ||
                    item.categoryBadge.contains(searchQuery, ignoreCase = true)
            matchesCategory && matchesSearch
        }
    }

    Scaffold(
        topBar = {
            AppTopBar(
                title = "Financial Calculation Guide",
                onBackClick = onNavigateUp
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 1. Hero Overview Banner
            item {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surface,
                    tonalElevation = 2.dp,
                    border = BorderStroke(1.dp, ElectricBlue.copy(alpha = 0.25f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(ElectricBlue.copy(alpha = 0.14f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.AutoAwesome,
                                    contentDescription = null,
                                    tint = ElectricBlue,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "100% Deterministic Engine",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Single-entry offline ledger complying with RBI norms",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        Text(
                            text = "Every number in Kapture is computed locally on your device without hidden telemetry or estimations. Use this reference guide to understand the exact mathematical formulas behind your balances, grace periods, credit health, and reconciliation.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            lineHeight = 18.sp
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.horizontalScroll(rememberScrollState())
                        ) {
                            BadgePill(icon = Icons.Default.Shield, label = "Zero Cloud Trackers", color = Emerald500)
                            BadgePill(icon = Icons.Default.Check, label = "RBI Standard Model", color = ElectricBlue)
                            BadgePill(icon = Icons.Default.Speed, label = "Instant Recalculation", color = Indigo500)
                        }
                    }
                }
            }

            // 2. Search Field
            item {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Search formulas, rules, or keywords...", style = MaterialTheme.typography.bodyMedium) },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = "Search",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp)
                        )
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f),
                        focusedContainerColor = MaterialTheme.colorScheme.surface,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surface
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            // 3. Category Filter Chips
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FormulaCategory.values().forEach { category ->
                        val isSelected = selectedCategory == category
                        FilterChip(
                            selected = isSelected,
                            onClick = { selectedCategory = category },
                            label = {
                                Text(
                                    text = category.label,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                )
                            },
                            shape = RoundedCornerShape(20.dp),
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                            )
                        )
                    }
                }
            }

            // 4. Section Label
            item {
                Text(
                    text = "${filteredFormulas.size} CALCULATIONS AVAILABLE",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            // 5. Formula Cards
            items(filteredFormulas, key = { it.id }) { item ->
                FormulaCardView(
                    item = item,
                    onCopyFormula = {
                        clipboardManager.setText(AnnotatedString(item.formula))
                        Toast.makeText(context, "Formula copied: ${item.title}", Toast.LENGTH_SHORT).show()
                    }
                )
            }

            // Bottom Spacer
            item {
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}

@Composable
private fun FormulaCardView(
    item: FinancialFormulaItem,
    onCopyFormula: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 2.dp,
        border = BorderStroke(1.dp, item.accentColor.copy(alpha = 0.22f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            // Header Row: Icon, Index + Title, Category Pill
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(item.accentColor.copy(alpha = 0.12f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = item.icon,
                            contentDescription = null,
                            tint = item.accentColor,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "#${item.id} • ${item.categoryBadge}",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = item.accentColor,
                            letterSpacing = 0.5.sp
                        )
                        Text(
                            text = item.title,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                IconButton(
                    onClick = onCopyFormula,
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.ContentCopy,
                        contentDescription = "Copy Formula",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Highlighted Formula Box
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                border = BorderStroke(1.dp, item.accentColor.copy(alpha = 0.15f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onCopyFormula)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = item.formula,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        fontFamily = FontFamily.Monospace,
                        color = item.accentColor,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Explanation
            Text(
                text = item.explanation,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                lineHeight = 20.sp
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Pro Tip Callout
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = Amber500.copy(alpha = 0.08f),
                border = BorderStroke(1.dp, Amber500.copy(alpha = 0.25f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(10.dp),
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Lightbulb,
                        contentDescription = null,
                        tint = Amber500,
                        modifier = Modifier
                            .size(16.dp)
                            .padding(top = 2.dp)
                    )
                    Text(
                        text = item.proTip,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.Medium,
                        lineHeight = 17.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun BadgePill(
    icon: ImageVector,
    label: String,
    color: Color
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = color.copy(alpha = 0.1f),
        border = BorderStroke(1.dp, color.copy(alpha = 0.25f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = color,
                modifier = Modifier.size(13.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                color = color
            )
        }
    }
}
