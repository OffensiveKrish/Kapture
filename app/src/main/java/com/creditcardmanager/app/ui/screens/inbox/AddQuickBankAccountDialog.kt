package com.creditcardmanager.app.ui.screens.inbox

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.creditcardmanager.app.domain.inbox.UnifiedInboxItem
import com.creditcardmanager.app.ui.theme.ElectricBlue
import com.creditcardmanager.app.ui.theme.KapturePrimaryPurple

@Composable
fun AddQuickBankAccountDialog(
    item: UnifiedInboxItem,
    onDismissRequest: () -> Unit,
    onConfirm: (bankName: String, accountName: String, suffix: String, accountType: String) -> Unit
) {
    var bankName by remember {
        mutableStateOf(if (item.institutionOrBank != "Bank" && item.institutionOrBank != "Financial Alert") item.institutionOrBank else "")
    }
    var accountType by remember { mutableStateOf("Savings Account") }
    var accountName by remember(bankName, accountType) {
        val bName = bankName.ifBlank { "My Bank" }
        mutableStateOf("$bName $accountType")
    }
    var accountSuffix by remember {
        mutableStateOf(item.accountOrCardSuffix ?: "")
    }

    val isValid = bankName.isNotBlank() && accountName.isNotBlank()

    AlertDialog(
        onDismissRequest = onDismissRequest,
        title = {
            Text(
                text = "Add & Link Bank Account",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Add this bank account to your portfolio to link and auto-track past and future transactions.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                OutlinedTextField(
                    value = bankName,
                    onValueChange = { bankName = it },
                    label = { Text("Bank / Institution Name") },
                    placeholder = { Text("e.g. State Bank of India, HDFC Bank") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = accountName,
                    onValueChange = { accountName = it },
                    label = { Text("Account Nickname") },
                    placeholder = { Text("e.g. Salary Account, Emergency Fund") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = accountSuffix,
                    onValueChange = { accountSuffix = it.take(6) },
                    label = { Text("Last 4 Digits of Account") },
                    placeholder = { Text("e.g. 5678") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Text(
                    text = "Account Type",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    listOf("Savings Account", "Current Account", "Salary Account").forEach { type ->
                        val isSelected = accountType == type
                        FilterChip(
                            selected = isSelected,
                            onClick = { accountType = type },
                            label = { Text(type, fontSize = 12.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = ElectricBlue,
                                selectedLabelColor = Color.White
                            )
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (isValid) {
                        onConfirm(bankName.trim(), accountName.trim(), accountSuffix.trim(), accountType)
                    }
                },
                enabled = isValid,
                colors = ButtonDefaults.buttonColors(containerColor = KapturePrimaryPurple)
            ) {
                Text("Save & Link")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismissRequest) {
                Text("Cancel")
            }
        }
    )
}
