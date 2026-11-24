package com.creditcardmanager.app.ui.screens.settings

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
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.automirrored.filled.CompareArrows
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.creditcardmanager.app.ui.components.AppTopBar
import com.creditcardmanager.app.ui.navigation.Screen
import com.creditcardmanager.app.ui.theme.Amber500
import com.creditcardmanager.app.ui.theme.ElectricBlue
import com.creditcardmanager.app.ui.theme.Emerald500
import com.creditcardmanager.app.ui.theme.Purple500
import com.creditcardmanager.app.ui.viewmodel.AppViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CategoriesRulesSettingsScreen(
    viewModel: AppViewModel,
    onNavigate: (String) -> Unit,
    onNavigateUp: () -> Unit
) {
    val categories by viewModel.categories.collectAsState()
    val smartAiSuggestions by viewModel.smartAiSuggestions.collectAsState()
    val excludeCardPayments by viewModel.excludeCardPaymentsFromExpenses.collectAsState()
    val excludeTransfers by viewModel.excludeTransfersFromExpenses.collectAsState()

    Scaffold(
        topBar = {
            AppTopBar(title = "Categories & Rules", onBackClick = onNavigateUp)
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
            // Priority Guarantee Banner with pastel styling
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = Emerald500.copy(alpha = 0.08f),
                border = BorderStroke(1.dp, Emerald500.copy(alpha = 0.25f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(Emerald500.copy(alpha = 0.15f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Shield,
                            contentDescription = null,
                            tint = Emerald500,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "User Priority Guarantee",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = Emerald500
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Manual category assignments always take absolute priority over automatic categorization rules.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // 1. EXPENSE CATEGORIES MANAGER
            SectionHeader("EXPENSE BUCKETS")
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onNavigate(Screen.Categories.route) },
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.12f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    PastelIconBox(icon = Icons.Default.Category, tint = Purple500)
                    Spacer(modifier = Modifier.width(16.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Active Categories (${categories.size})",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Manage spending categories, custom icons & colors",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = ElectricBlue.copy(alpha = 0.10f),
                        modifier = Modifier.padding(end = 8.dp)
                    ) {
                        Text(
                            text = "Manage",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = ElectricBlue,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                    Icon(
                        imageVector = Icons.Default.ChevronRight,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // 2. FINANCIAL FLOW CLASSIFICATION RULES
            SectionHeader("FINANCIAL FLOW RULES")
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.12f))
            ) {
                Column {
                    SettingSwitchRow(
                        icon = Icons.Default.CreditCard,
                        iconTint = ElectricBlue,
                        title = "Exclude Card Bill Payments",
                        subtitle = "Prevents double-counting: paying your credit card bill clears balance without counting as a new expense",
                        checked = excludeCardPayments,
                        onCheckedChange = { viewModel.setExcludeCardPaymentsFromExpenses(it) }
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))
                    SettingSwitchRow(
                        icon = Icons.AutoMirrored.Filled.CompareArrows,
                        iconTint = Emerald500,
                        title = "Exclude Account Transfers",
                        subtitle = "Excludes self-transfers, UPI money movements, and wallet loads from spending metrics",
                        checked = excludeTransfers,
                        onCheckedChange = { viewModel.setExcludeTransfersFromExpenses(it) }
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))
                    SettingSwitchRow(
                        icon = Icons.Default.AutoAwesome,
                        iconTint = Amber500,
                        title = "Smart Categorization Rules",
                        subtitle = "Automatically classify known merchants (Swiggy, Amazon, Uber, Zepto, Netflix) into respective categories",
                        checked = smartAiSuggestions,
                        onCheckedChange = { viewModel.setSmartAiSuggestions(it) }
                    )
                }
            }

            // 3. SPECIALIZED DETECTION PATTERNS
            SectionHeader("INTELLIGENT RECOGNITION PATTERNS")
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.12f))
            ) {
                Column {
                    RecognitionPatternItem(
                        icon = Icons.Default.Restore,
                        iconTint = Emerald500,
                        title = "Refunds & Reversals",
                        description = "Credits containing 'refund', 'reversal', or 'credited back' automatically reduce card balance without creating phantom expense records."
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))
                    RecognitionPatternItem(
                        icon = Icons.Default.Payments,
                        iconTint = ElectricBlue,
                        title = "EMI Post-Purchase Conversions",
                        description = "When purchases are converted to EMIs, original lump-sum transactions are blocked from statement balance double-billing and amortized into monthly installments."
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))
                    RecognitionPatternItem(
                        icon = Icons.Default.Repeat,
                        iconTint = Amber500,
                        title = "Recurring Subscriptions",
                        description = "Detects recurring merchant charges (Netflix, Prime, Gym, Spotify) and projects next renewal dates."
                    )
                }
            }

            // 4. ASSOCIATED HUBS
            SectionHeader("ASSOCIATED HUBS")
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.12f))
            ) {
                Column {
                    SettingNavRow(
                        icon = Icons.Default.Repeat,
                        iconTint = Amber500,
                        title = "Recurring & Subscriptions",
                        subtitle = "Manage planned subscription charges and pause/resume rules",
                        onClick = { onNavigate(Screen.RecurringTransactions.route) }
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))
                    SettingNavRow(
                        icon = Icons.Default.Payments,
                        iconTint = Purple500,
                        title = "EMI & Loan Tracker",
                        subtitle = "Track active EMI tenures, interest, and foreclosure quotes",
                        onClick = { onNavigate(Screen.EmiList.route) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}

@Composable
private fun SectionHeader(title: String, color: Color = MaterialTheme.colorScheme.primary) {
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
private fun PastelIconBox(icon: ImageVector, tint: Color) {
    Box(
        modifier = Modifier
            .size(40.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(tint.copy(alpha = 0.12f)),
        contentAlignment = Alignment.Center
    ) {
        Icon(imageVector = icon, contentDescription = null, tint = tint, modifier = Modifier.size(22.dp))
    }
}

@Composable
private fun SettingNavRow(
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
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = ElectricBlue
            )
        )
    }
}

@Composable
private fun RecognitionPatternItem(
    icon: ImageVector,
    iconTint: Color,
    title: String,
    description: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.Top
    ) {
        PastelIconBox(icon = icon, tint = iconTint)
        Spacer(modifier = Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
            Spacer(modifier = Modifier.height(2.dp))
            Text(text = description, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
