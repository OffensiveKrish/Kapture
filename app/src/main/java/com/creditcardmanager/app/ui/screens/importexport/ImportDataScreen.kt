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
import androidx.compose.material.icons.filled.FileOpen
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import com.creditcardmanager.app.ui.components.CreditCardSelectorField
import com.creditcardmanager.app.ui.theme.Emerald500
import com.creditcardmanager.app.ui.viewmodel.AppViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ImportDataScreen(
    viewModel: AppViewModel,
    onNavigateUp: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val cards by viewModel.cards.collectAsState()

    var selectedCardId by remember { mutableStateOf(cards.firstOrNull()?.id ?: "") }
    var loadedCsvContent by remember { mutableStateOf<String?>(null) }
    var previewRows by remember { mutableStateOf<List<List<String>>>(emptyList()) }
    var statusMessage by remember { mutableStateOf<String?>(null) }

    val filePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            scope.launch {
                try {
                    val bytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
                    if (bytes != null) {
                        val text = String(bytes, Charsets.UTF_8)
                        loadedCsvContent = text
                        previewRows = CsvEngine.parseCsvPreview(text).take(5)
                        statusMessage = "Loaded CSV file (${previewRows.size} preview rows parsed)."
                    }
                } catch (e: Exception) {
                    statusMessage = "Failed to read file: ${e.localizedMessage}"
                }
            }
        }
    }

    val selectedCard = cards.firstOrNull { it.id == selectedCardId }

    Scaffold(
        topBar = {
            AppTopBar(title = "Import Data (CSV)", onBackClick = onNavigateUp)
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
                    Text("Select Target Card & CSV", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        "Imported transactions will be parsed and validated offline. Duplicate detection prevents identical entries.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Target Card Dropdown
            CreditCardSelectorField(
                selectedCard = selectedCard,
                cards = cards,
                onCardSelected = { card -> selectedCardId = card.id },
                label = "Import To Credit Card *",
                modifier = Modifier.fillMaxWidth()
            )

            // File Selector Button
            Button(
                onClick = { filePickerLauncher.launch("*/*") },
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Default.FileOpen, contentDescription = null)
                Spacer(modifier = Modifier.padding(start = 8.dp))
                Text("Select CSV File From Storage")
            }

            if (statusMessage != null) {
                Text(
                    text = statusMessage!!,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Emerald500
                )
            }

            // Preview Table
            if (previewRows.isNotEmpty()) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surface,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = "CSV Preview (First ${previewRows.size} rows)",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        previewRows.forEach { row ->
                            Text(
                                text = row.joinToString(" | "),
                                style = MaterialTheme.typography.bodySmall,
                                maxLines = 1,
                                modifier = Modifier.padding(vertical = 2.dp)
                            )
                        }
                    }
                }

                Button(
                    onClick = {
                        if (loadedCsvContent != null && selectedCardId.isNotBlank()) {
                            val importedTxs = CsvEngine.importTransactions(
                                csvContent = loadedCsvContent!!,
                                targetCardId = selectedCardId,
                                descriptionCol = 4, // standard index
                                amountCol = 6,
                                dateCol = 2,
                                merchantCol = 3
                            )
                            if (importedTxs.isNotEmpty()) {
                                viewModel.importTransactionsSafely(selectedCardId, importedTxs) { imported, skipped ->
                                    statusMessage = if (skipped > 0) {
                                        "Imported $imported new transactions ($skipped duplicates skipped)."
                                    } else {
                                        "Successfully imported $imported transactions!"
                                    }
                                }
                            } else {
                                statusMessage = "No valid transactions parsed from CSV."
                            }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                ) {
                    Text("Confirm & Import Records", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
