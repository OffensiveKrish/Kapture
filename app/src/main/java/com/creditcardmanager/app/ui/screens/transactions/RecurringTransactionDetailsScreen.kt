package com.creditcardmanager.app.ui.screens.transactions

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.creditcardmanager.app.domain.calculation.CurrencyFormatter
import com.creditcardmanager.app.ui.components.AppTopBar
import com.creditcardmanager.app.ui.components.ConfirmDeleteDialog
import com.creditcardmanager.app.ui.theme.Rose500
import com.creditcardmanager.app.ui.viewmodel.AppViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecurringTransactionDetailsScreen(
    recurringId: String,
    viewModel: AppViewModel,
    onNavigateUp: () -> Unit
) {
    val context = LocalContext.current
    val recurringList by viewModel.recurringTransactions.collectAsState()
    val cards by viewModel.cards.collectAsState()
    val currency by viewModel.currencyConfig.collectAsState()

    val rule = recurringList.firstOrNull { it.id == recurringId }
    var showDeleteDialog by remember { mutableStateOf(false) }
    var isDeleting by remember { mutableStateOf(false) }
    var hasNavigatedBack by remember { mutableStateOf(false) }

    fun safeNavigateUp() {
        if (!hasNavigatedBack) {
            hasNavigatedBack = true
            onNavigateUp()
        }
    }

    if (rule == null) {
        LaunchedEffect(Unit) {
            if (!isDeleting) {
                safeNavigateUp()
            }
        }
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
        )
        return
    }

    val card = cards.firstOrNull { it.id == rule.cardId }
    val dateFormat = SimpleDateFormat("EEEE, dd MMMM yyyy", Locale.US)

    Scaffold(
        topBar = {
            AppTopBar(
                title = "Recurring Rule",
                onBackClick = { safeNavigateUp() },
                actions = {
                    IconButton(onClick = { showDeleteDialog = true }) {
                        Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Rose500)
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(padding)
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text(
                        text = rule.description,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = CurrencyFormatter.format(rule.amountMinor, currency.symbol, "INR"),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(text = "Status: ${if (rule.isEnabled) "Active" else "Paused"}", style = MaterialTheme.typography.bodyMedium)
                        Switch(
                            checked = rule.isEnabled,
                            onCheckedChange = { viewModel.toggleRecurring(rule.id, it) }
                        )
                    }
                }
            }

            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(text = "Rule Schedule", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Frequency", color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(rule.frequency.displayName, fontWeight = FontWeight.SemiBold)
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Card", color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(card?.fullName ?: "Unknown", fontWeight = FontWeight.SemiBold)
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Next Scheduled", color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(dateFormat.format(Date(rule.nextScheduledDate)), fontWeight = FontWeight.SemiBold)
                    }
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            Button(
                onClick = { showDeleteDialog = true },
                colors = ButtonDefaults.buttonColors(containerColor = Rose500),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
            ) {
                Text("Delete Recurring Rule")
            }
        }
    }

    if (showDeleteDialog) {
        ConfirmDeleteDialog(
            title = "Delete Recurring Rule?",
            message = "This rule will be removed. Previously recorded transactions from this rule will remain intact in your history.",
            onConfirm = {
                if (isDeleting) return@ConfirmDeleteDialog
                showDeleteDialog = false
                isDeleting = true
                viewModel.deleteRecurring(
                    ruleId = rule.id,
                    onSuccess = {
                        Toast.makeText(context, "Recurring rule deleted successfully", Toast.LENGTH_SHORT).show()
                        safeNavigateUp()
                    },
                    onError = { error ->
                        isDeleting = false
                        Toast.makeText(
                            context,
                            error.ifBlank { "Failed to delete recurring rule" },
                            Toast.LENGTH_LONG
                        ).show()
                    }
                )
            },
            onDismiss = {
                if (!isDeleting) {
                    showDeleteDialog = false
                }
            }
        )
    }
}
