package com.creditcardmanager.app.ui.screens.reconciliation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.automirrored.filled.PlaylistAddCheck
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.creditcardmanager.app.domain.calculation.CurrencyFormatter
import com.creditcardmanager.app.domain.model.Reconciliation
import com.creditcardmanager.app.ui.components.AppTopBar
import com.creditcardmanager.app.ui.components.CreditCardSelectorField
import com.creditcardmanager.app.ui.components.EmptyStateView
import com.creditcardmanager.app.ui.components.OfficialBankLogo
import com.creditcardmanager.app.ui.navigation.Screen
import com.creditcardmanager.app.ui.theme.Emerald500
import com.creditcardmanager.app.ui.theme.Rose500
import com.creditcardmanager.app.ui.viewmodel.AppViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReconciliationListScreen(
    filterCardId: String?,
    viewModel: AppViewModel,
    onNavigate: (String) -> Unit,
    onNavigateUp: () -> Unit
) {
    val reconciliations by viewModel.reconciliations.collectAsState()
    val statements by viewModel.statements.collectAsState()
    val cards by viewModel.cards.collectAsState()
    val currency by viewModel.currencyConfig.collectAsState()

    var showStartDialog by remember { mutableStateOf(false) }

    val filtered = if (filterCardId != null) {
        reconciliations.filter { it.cardId == filterCardId }
    } else {
        reconciliations
    }

    Scaffold(
        topBar = {
            AppTopBar(title = "Reconciliation Mode", onBackClick = onNavigateUp)
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showStartDialog = true },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            ) {
                Icon(Icons.Default.Add, contentDescription = "Start Reconciliation")
            }
        }
    ) { padding ->
        if (filtered.isEmpty()) {
            EmptyStateView(
                icon = Icons.AutoMirrored.Filled.PlaylistAddCheck,
                title = "No Reconciliation Sessions",
                description = "Reconcile your physical bank statement with your app ledger to catch missed fees, double charges, and ensure 100% financial accuracy.",
                actionButtonText = "Start Reconciliation",
                onActionClick = { showStartDialog = true },
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
            )
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background)
                    .padding(padding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(filtered) { rec ->
                    val card = cards.firstOrNull { it.id == rec.cardId }
                    val dateStr = SimpleDateFormat("dd MMM yyyy", Locale.US).format(Date(rec.createdAt))

                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.fillMaxWidth(),
                        onClick = { onNavigate(Screen.ReconciliationDetails.createRoute(rec.id)) }
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    modifier = Modifier.weight(1f).padding(end = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    if (card != null) {
                                        OfficialBankLogo(
                                            bankName = card.bankName,
                                            cardName = card.nickname,
                                            modifier = Modifier.size(32.dp)
                                        )
                                        Spacer(modifier = Modifier.width(10.dp))
                                    }
                                    Column {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Text(
                                                text = card?.nickname ?: "Credit Card",
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.Bold,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            if (!card?.lastFourDigits.isNullOrBlank()) {
                                                Surface(
                                                    shape = RoundedCornerShape(4.dp),
                                                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
                                                ) {
                                                    Text(
                                                        text = "•••• ${card?.lastFourDigits}",
                                                        style = MaterialTheme.typography.labelSmall.copy(
                                                            fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace,
                                                            fontWeight = FontWeight.Bold,
                                                            fontSize = 11.sp
                                                        ),
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                                                    )
                                                }
                                            }
                                        }
                                        Text(
                                            text = dateStr,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                Text(
                                    text = if (rec.isCompleted) "BALANCED" else "IN PROGRESS",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = if (rec.isCompleted) Emerald500 else Rose500
                                )
                            }

                            Spacer(modifier = Modifier.height(6.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                                    Text(
                                        text = "Reported: ${CurrencyFormatter.format(rec.issuerReportedBalanceMinor, currency.symbol, card?.currencyCode ?: "INR")}",
                                        style = MaterialTheme.typography.bodySmall,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "Ledger: ${CurrencyFormatter.format(rec.ledgerCalculatedBalanceMinor, currency.symbol, card?.currencyCode ?: "INR")}",
                                        style = MaterialTheme.typography.bodySmall,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Column(modifier = Modifier.weight(1f, fill = false), horizontalAlignment = Alignment.End) {
                                    Text("Difference", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Text(
                                        text = CurrencyFormatter.format(rec.differenceMinor, currency.symbol, card?.currencyCode ?: "INR"),
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = if (rec.differenceMinor == 0L) Emerald500 else Rose500,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showStartDialog) {
        StartReconciliationDialog(
            cards = cards,
            statements = statements,
            preselectedCardId = filterCardId,
            currencySymbol = currency.symbol,
            onDismiss = { showStartDialog = false },
            onConfirm = { rec ->
                viewModel.saveReconciliation(rec) {
                    showStartDialog = false
                    onNavigate(Screen.ReconciliationDetails.createRoute(rec.id))
                }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StartReconciliationDialog(
    cards: List<com.creditcardmanager.app.domain.model.CreditCard>,
    statements: List<com.creditcardmanager.app.domain.model.Statement>,
    preselectedCardId: String?,
    currencySymbol: String,
    onDismiss: () -> Unit,
    onConfirm: (Reconciliation) -> Unit
) {
    var selectedCardId by remember { mutableStateOf(preselectedCardId ?: cards.firstOrNull()?.id ?: "") }
    var selectedStatementId by remember { mutableStateOf(statements.firstOrNull { it.cardId == selectedCardId }?.id ?: "") }
    var reportedBalanceText by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Start Reconciliation") },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                val selectedCard = cards.firstOrNull { it.id == selectedCardId }
                CreditCardSelectorField(
                    selectedCard = selectedCard,
                    cards = cards,
                    onCardSelected = { c ->
                        selectedCardId = c.id
                        selectedStatementId = statements.firstOrNull { it.cardId == c.id }?.id ?: ""
                    },
                    label = "Card *",
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = reportedBalanceText,
                    onValueChange = { reportedBalanceText = it },
                    label = { Text("Statement Balance on Bank PDF ($currencySymbol)") },
                    placeholder = { Text("e.g. 15200.00") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val bal = CurrencyFormatter.parseToMinor(reportedBalanceText)
                    if (selectedCardId.isNotBlank() && bal > 0L) {
                        val rec = Reconciliation(
                            id = UUID.randomUUID().toString(),
                            cardId = selectedCardId,
                            statementId = selectedStatementId.ifBlank { "manual" },
                            issuerReportedBalanceMinor = bal,
                            ledgerCalculatedBalanceMinor = bal, // calculated in details
                            differenceMinor = 0L
                        )
                        onConfirm(rec)
                    }
                }
            ) {
                Text("Start")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
