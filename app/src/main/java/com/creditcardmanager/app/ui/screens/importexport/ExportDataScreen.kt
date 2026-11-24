package com.creditcardmanager.app.ui.screens.importexport

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.creditcardmanager.app.data.backup.CsvEngine
import com.creditcardmanager.app.ui.components.AppTopBar
import com.creditcardmanager.app.ui.theme.Emerald500
import com.creditcardmanager.app.ui.viewmodel.AppViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExportDataScreen(
    viewModel: AppViewModel,
    onNavigateUp: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val transactions by viewModel.transactions.collectAsState()
    val cards by viewModel.cards.collectAsState()
    val cardMap = remember(cards) { cards.associateBy { it.id } }

    var exportStatusMessage by remember { mutableStateOf<String?>(null) }
    var pendingExportType by remember { mutableStateOf("transactions") }

    val createDocumentLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/csv")
    ) { uri: Uri? ->
        if (uri != null) {
            scope.launch {
                try {
                    val content = when (pendingExportType) {
                        "transactions" -> CsvEngine.exportTransactionsToCsv(transactions, cardMap)
                        "cards" -> CsvEngine.exportCardsToCsv(cards)
                        "payments" -> CsvEngine.exportPaymentsToCsv(viewModel.payments.value, cardMap)
                        else -> CsvEngine.exportStatementsToCsv(viewModel.statements.value, cardMap)
                    }
                    context.contentResolver.openOutputStream(uri)?.use { os ->
                        os.write(content.toByteArray(Charsets.UTF_8))
                    }
                    exportStatusMessage = "Exported successfully to selected location!"
                } catch (e: Exception) {
                    exportStatusMessage = "Export failed: ${e.localizedMessage}"
                }
            }
        }
    }

    Scaffold(
        topBar = {
            AppTopBar(title = "Export Data (CSV)", onBackClick = onNavigateUp)
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text("Privacy & Transparency Notice", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        "Exported CSV files contain plain text records of your transactions and balances. Please store exported files securely.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            if (exportStatusMessage != null) {
                Text(
                    text = exportStatusMessage!!,
                    color = Emerald500,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold
                )
            }

            ExportItemCard(
                title = "Export Transactions (${transactions.size})",
                description = "Download CSV of all recorded transactions, merchants, and categories.",
                buttonText = "Save Transactions CSV",
                onClick = {
                    pendingExportType = "transactions"
                    createDocumentLauncher.launch("credit_card_transactions.csv")
                }
            )

            ExportItemCard(
                title = "Export Cards (${cards.size})",
                description = "Download CSV summary of card limits, billing cycles, and APR terms.",
                buttonText = "Save Cards CSV",
                onClick = {
                    pendingExportType = "cards"
                    createDocumentLauncher.launch("credit_cards_summary.csv")
                }
            )

            ExportItemCard(
                title = "Export Payments (${viewModel.payments.collectAsState().value.size})",
                description = "Download CSV of all bill payments, methods, and references.",
                buttonText = "Save Payments CSV",
                onClick = {
                    pendingExportType = "payments"
                    createDocumentLauncher.launch("credit_card_payments.csv")
                }
            )

            ExportItemCard(
                title = "Export Statements (${viewModel.statements.collectAsState().value.size})",
                description = "Download CSV of closing balances, minimum dues, and due dates.",
                buttonText = "Save Statements CSV",
                onClick = {
                    pendingExportType = "statements"
                    createDocumentLauncher.launch("credit_card_statements.csv")
                }
            )
        }
    }
}

@Composable
private fun ExportItemCard(
    title: String,
    description: String,
    buttonText: String,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(4.dp))
            Text(description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(modifier = Modifier.height(12.dp))
            Button(onClick = onClick) {
                Icon(Icons.Default.Download, contentDescription = null)
                Spacer(modifier = Modifier.padding(start = 6.dp))
                Text(buttonText)
            }
        }
    }
}
