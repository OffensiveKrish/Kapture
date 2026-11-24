package com.creditcardmanager.app.ui.screens.finance

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.outlined.AccountBalance
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.creditcardmanager.app.domain.calculation.CurrencyFormatter
import com.creditcardmanager.app.domain.model.FinancialCategory
import com.creditcardmanager.app.domain.model.FinancialRecord
import com.creditcardmanager.app.ui.components.FinancialBrandAssets
import com.creditcardmanager.app.ui.navigation.Screen
import com.creditcardmanager.app.ui.util.AppHapticFeedback
import com.creditcardmanager.app.ui.viewmodel.AppViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FinancialAccountsScreen(
    viewModel: AppViewModel,
    categoryName: String? = "BANK_ACCOUNT",
    onNavigate: (String) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val view = androidx.compose.ui.platform.LocalView.current

    val targetCategory = remember(categoryName) {
        if (categoryName.isNullOrBlank()) {
            FinancialCategory.BANK_ACCOUNT
        } else {
            runCatching { FinancialCategory.valueOf(categoryName) }.getOrDefault(FinancialCategory.BANK_ACCOUNT)
        }
    }

    val activeRecords by viewModel.activeFinancialRecords.collectAsState()
    val currency by viewModel.currencyConfig.collectAsState()

    // Filter records matching the target category or related subcategories
    val filteredRecords = remember(activeRecords, targetCategory) {
        when (targetCategory) {
            FinancialCategory.BANK_ACCOUNT -> activeRecords.filter { it.category == FinancialCategory.BANK_ACCOUNT }
            FinancialCategory.WALLET -> activeRecords.filter { it.category == FinancialCategory.WALLET }
            FinancialCategory.FIXED_DEPOSIT -> activeRecords.filter {
                it.category in listOf(
                    FinancialCategory.FIXED_DEPOSIT,
                    FinancialCategory.RECURRING_DEPOSIT,
                    FinancialCategory.PPF,
                    FinancialCategory.EPF,
                    FinancialCategory.NPS,
                    FinancialCategory.GOVT_SCHEME
                )
            }
            FinancialCategory.MUTUAL_FUND -> activeRecords.filter {
                it.category in listOf(
                    FinancialCategory.MUTUAL_FUND,
                    FinancialCategory.STOCK_ETF,
                    FinancialCategory.GOLD,
                    FinancialCategory.SILVER
                )
            }
            FinancialCategory.OTHER -> activeRecords.filter {
                it.category in listOf(
                    FinancialCategory.LOAN,
                    FinancialCategory.INSURANCE,
                    FinancialCategory.PROPERTY,
                    FinancialCategory.VEHICLE,
                    FinancialCategory.OTHER
                )
            }
            else -> activeRecords.filter { it.category == targetCategory }
        }
    }

    val totalBalanceMinor = remember(filteredRecords) {
        filteredRecords.sumOf { it.displayBalanceMinor }
    }

    var recordToDelete by remember { mutableStateOf<FinancialRecord?>(null) }

    val screenTitle = remember(targetCategory) {
        when (targetCategory) {
            FinancialCategory.BANK_ACCOUNT -> "Bank Accounts"
            FinancialCategory.WALLET -> "Wallets"
            FinancialCategory.FIXED_DEPOSIT -> "Fixed Deposits & Govt"
            FinancialCategory.MUTUAL_FUND -> "Investments & Gold"
            FinancialCategory.OTHER -> "Other Assets & Liabilities"
            else -> targetCategory.displayName
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = screenTitle,
                        fontWeight = FontWeight.Bold,
                        fontSize = 19.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                },
                navigationIcon = {
                    IconButton(onClick = {
                        AppHapticFeedback.performClick(view)
                        onBack()
                    }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }
                },
                actions = {
                    IconButton(
                        onClick = {
                            AppHapticFeedback.performClick(view)
                            onNavigate(Screen.AddEditFinancialRecord.createRoute(null, targetCategory.name))
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = "Add Account",
                            tint = Color(0xFF8B5CF6)
                        )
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
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Summary Card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp)
                    ) {
                        Text(
                            text = "TOTAL BALANCE",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            letterSpacing = 1.sp
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = CurrencyFormatter.format(totalBalanceMinor, currency.symbol, currency.code),
                            fontSize = 26.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "${filteredRecords.size} ${if (filteredRecords.size == 1) "account" else "accounts"} linked to you",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            if (filteredRecords.isEmpty()) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(32.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(54.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.AccountBalance,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                            Text(
                                text = "No $screenTitle Found",
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Tap the + button above to manually add an account, or run 'Rescan new alerts' from Financial Details to auto-detect from SMS alerts.",
                                fontSize = 13.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center
                            )
                            Button(
                                onClick = {
                                    onNavigate(Screen.AddEditFinancialRecord.createRoute(null, targetCategory.name))
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.padding(top = 4.dp)
                            ) {
                                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Add Account", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            } else {
                items(filteredRecords, key = { it.id }) { record ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                onNavigate(Screen.AddEditFinancialRecord.createRoute(record.id, record.category.name))
                            },
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        border = BorderStroke(1.dp, Color(0xFFE8E5F3))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(CircleShape)
                                    .background(FinancialBrandAssets.getCategoryColor(record.category).copy(alpha = 0.15f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = FinancialBrandAssets.getCategoryIcon(record.category),
                                    contentDescription = null,
                                    tint = FinancialBrandAssets.getCategoryColor(record.category),
                                    modifier = Modifier.size(22.dp)
                                )
                            }

                            Spacer(modifier = Modifier.width(14.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = record.accountName,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 15.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = listOfNotNull(
                                            record.institutionOrIssuer.ifBlank { null },
                                            record.accountNumberMasked?.ifBlank { null }
                                        ).joinToString(" • "),
                                        fontSize = 12.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                if (record.balanceSourceLabel != null) {
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = record.balanceSourceLabel ?: "",
                                        fontSize = 10.sp,
                                        color = Color(0xFF10B981),
                                        fontWeight = FontWeight.Medium
                                    )
                                }
                            }

                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = CurrencyFormatter.format(record.displayBalanceMinor, currency.symbol, currency.code),
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Row {
                                    IconButton(
                                        onClick = {
                                            onNavigate(Screen.AddEditFinancialRecord.createRoute(record.id, record.category.name))
                                        },
                                        modifier = Modifier.size(28.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Edit,
                                            contentDescription = "Edit",
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                    IconButton(
                                        onClick = {
                                            recordToDelete = record
                                        },
                                        modifier = Modifier.size(28.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Delete,
                                            contentDescription = "Delete",
                                            tint = Color(0xFFEF4444),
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
    }

    if (recordToDelete != null) {
        val rec = recordToDelete!!
        AlertDialog(
            onDismissRequest = { recordToDelete = null },
            title = { Text("Remove Account?", fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    text = "Are you sure you want to remove ${rec.accountName} (${rec.institutionOrIssuer}) from your portfolio?",
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.deleteFinancialRecord(rec.id)
                        recordToDelete = null
                        Toast.makeText(context, "Account removed", Toast.LENGTH_SHORT).show()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEF4444)),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text("Remove", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { recordToDelete = null }) {
                    Text("Cancel", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        )
    }
}
