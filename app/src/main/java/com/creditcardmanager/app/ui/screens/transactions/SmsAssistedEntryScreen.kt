package com.creditcardmanager.app.ui.screens.transactions

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.Card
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.creditcardmanager.app.data.backup.ParsedSmsTransaction
import com.creditcardmanager.app.domain.calculation.CurrencyFormatter
import com.creditcardmanager.app.domain.model.Transaction
import com.creditcardmanager.app.domain.model.TransactionType
import com.creditcardmanager.app.ui.components.AppTopBar
import com.creditcardmanager.app.ui.components.CreditCardSelectorField
import com.creditcardmanager.app.ui.theme.Amber500
import com.creditcardmanager.app.ui.theme.Emerald500
import com.creditcardmanager.app.ui.viewmodel.AppViewModel
import java.util.UUID

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SmsAssistedEntryScreen(
    viewModel: AppViewModel,
    onNavigateUp: () -> Unit
) {
    val cards by viewModel.cards.collectAsState()
    val categories by viewModel.categories.collectAsState()
    val transactions by viewModel.transactions.collectAsState()
    val currency by viewModel.currencyConfig.collectAsState()

    var smsInputText by remember { mutableStateOf("") }
    var parsedTx by remember { mutableStateOf<ParsedSmsTransaction?>(null) }
    var parseError by remember { mutableStateOf<String?>(null) }

    // Extracted & Editable Fields
    var selectedCardId by remember { mutableStateOf(cards.firstOrNull()?.id ?: "") }
    LaunchedEffect(cards) {
        if (selectedCardId.isBlank() && cards.isNotEmpty()) {
            selectedCardId = cards.first().id
        }
    }
    var merchantName by remember { mutableStateOf("") }
    var amountText by remember { mutableStateOf("") }
    var selectedCategoryId by remember { mutableStateOf("cat_shopping") }
    var notes by remember { mutableStateOf("") }

    var isDuplicateDetected by remember { mutableStateOf(false) }

    fun runParser(text: String) {
        val res = viewModel.parseSms(text)
        if (res != null) {
            parsedTx = res
            parseError = null
            merchantName = res.merchantName
            amountText = (res.amountMinor / 100.0).toString()

            // Auto-match card by last 4 digits
            if (!res.cardSuffix.isNullOrBlank()) {
                val matched = cards.firstOrNull { it.lastFourDigits == res.cardSuffix }
                if (matched != null) {
                    selectedCardId = matched.id
                }
            }

            // Check for potential duplicate in existing transactions
            val duplicate = transactions.any {
                it.amountMinor == res.amountMinor &&
                        (it.merchantName.contains(res.merchantName, ignoreCase = true) || res.merchantName.contains(it.merchantName, ignoreCase = true))
            }
            isDuplicateDetected = duplicate
        } else {
            parsedTx = null
            parseError = "Could not identify financial debit in this message. Please enter details manually below."
        }
    }

    Scaffold(
        topBar = {
            AppTopBar(title = "SMS-Assisted Entry", onBackClick = onNavigateUp)
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(padding)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Instructions
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = "Paste Bank SMS Message",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Paste your bank transaction alert here. The app parses amount, merchant, and card suffix 100% offline. No SMS permissions needed.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // SMS Input Box
            OutlinedTextField(
                value = smsInputText,
                onValueChange = {
                    smsInputText = it
                    if (it.length > 10) {
                        runParser(it)
                    }
                },
                label = { Text("Paste Bank Alert SMS") },
                placeholder = { Text("e.g. Spent Rs. 1,450.00 on HDFC Bank Card ending 1234 at AMAZON on 18-OCT-26...") },
                minLines = 3,
                modifier = Modifier.fillMaxWidth()
            )

            Button(
                onClick = { runParser(smsInputText) },
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Default.AutoAwesome, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Parse SMS Offline")
            }

            if (parseError != null) {
                Text(
                    text = parseError!!,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall
                )
            }

            // Potential Duplicate Alert
            if (isDuplicateDetected) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Amber500.copy(alpha = 0.15f),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Amber500),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Warning, contentDescription = null, tint = Amber500)
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "Possible duplicate transaction detected with same amount and merchant.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            // Editable parsed details
            Text(text = "Verify & Edit Details", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)

            // Card Dropdown
            val selectedCard = cards.firstOrNull { it.id == selectedCardId }
            CreditCardSelectorField(
                selectedCard = selectedCard,
                cards = cards,
                onCardSelected = { card -> selectedCardId = card.id },
                label = "Credit Card *",
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = amountText,
                onValueChange = { amountText = it },
                label = { Text("Amount (${currency.symbol})") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = merchantName,
                onValueChange = { merchantName = it },
                label = { Text("Merchant / Description") },
                modifier = Modifier.fillMaxWidth()
            )

            // Category Dropdown
            val selectedCat = categories.firstOrNull { it.id == selectedCategoryId }
            com.creditcardmanager.app.ui.components.AppDropdownField(
                label = "Category",
                selectedValue = selectedCat,
                options = categories,
                onOptionSelected = { cat -> selectedCategoryId = cat.id },
                itemText = { it.name },
                itemLeadingIcon = { cat ->
                    com.creditcardmanager.app.ui.components.CategoryVisuals.CategoryIconBadge(
                        iconKey = cat.iconKey,
                        categoryName = cat.name,
                        categoryId = cat.id,
                        colorHex = cat.colorHex,
                        size = 22.dp
                    )
                },
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it },
                label = { Text("Notes") },
                placeholder = { Text("Optional notes") },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = {
                    val amt = CurrencyFormatter.parseToMinor(amountText)
                    if (selectedCardId.isNotBlank() && amt > 0L) {
                        val tx = Transaction(
                            id = UUID.randomUUID().toString(),
                            cardId = selectedCardId,
                            description = merchantName.ifBlank { "Card Purchase" },
                            merchantName = merchantName,
                            amountMinor = amt,
                            categoryId = selectedCategoryId,
                            notes = notes,
                            transactionDate = parsedTx?.dateMillis ?: System.currentTimeMillis()
                        )
                        viewModel.saveTransaction(tx) {
                            onNavigateUp()
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Default.Check, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Confirm & Save to Ledger", fontWeight = FontWeight.Bold)
            }
        }
    }
}
