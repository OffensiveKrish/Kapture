package com.creditcardmanager.app.ui.screens.finance

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.creditcardmanager.app.domain.model.DetectedAccount
import com.creditcardmanager.app.domain.model.DetectedAccountType

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditDetectedAccountDialog(
    account: DetectedAccount,
    onDismiss: () -> Unit,
    onSave: (
        updatedNickname: String,
        updatedLimitMinor: Long?,
        updatedStatementDay: Int?,
        updatedDueDay: Int?
    ) -> Unit
) {
    var nickname by remember { mutableStateOf(account.suggestedNickname) }
    var limitInput by remember {
        mutableStateOf(
            account.creditLimitMinor?.let { (it / 100).toString() } ?: ""
        )
    }
    var statementDayInput by remember {
        mutableStateOf(account.statementDayOfMonth?.toString() ?: "")
    }
    var dueDayInput by remember {
        mutableStateOf(account.dueDayOfMonth?.toString() ?: "")
    }

    val purplePrimary = MaterialTheme.colorScheme.primary
    val textPrimary = MaterialTheme.colorScheme.onSurface
    val textSecondary = MaterialTheme.colorScheme.onSurfaceVariant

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
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = "Edit Detected Account",
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = textPrimary
            )

            Text(
                text = "${account.bankName} • ${account.accountOrCardSuffix}",
                fontSize = 13.sp,
                color = textSecondary
            )

            // Nickname Field
            OutlinedTextField(
                value = nickname,
                onValueChange = { nickname = it },
                label = { Text("Account / Card Nickname") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )

            if (account.accountType == DetectedAccountType.CREDIT_CARD) {
                // Credit Limit Field
                OutlinedTextField(
                    value = limitInput,
                    onValueChange = { input ->
                        if (input.all { it.isDigit() }) {
                            limitInput = input
                        }
                    },
                    label = { Text("Credit Limit (₹)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )

                // Statement & Due Day Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedTextField(
                        value = statementDayInput,
                        onValueChange = { input ->
                            val filtered = input.filter { it.isDigit() }.take(2)
                            val num = filtered.toIntOrNull()
                            if (filtered.isEmpty() || (num != null && num in 1..31)) {
                                statementDayInput = filtered
                            }
                        },
                        label = { Text("Bill Day (1-31)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp)
                    )

                    OutlinedTextField(
                        value = dueDayInput,
                        onValueChange = { input ->
                            val filtered = input.filter { it.isDigit() }.take(2)
                            val num = filtered.toIntOrNull()
                            if (filtered.isEmpty() || (num != null && num in 1..31)) {
                                dueDayInput = filtered
                            }
                        },
                        label = { Text("Due Day (1-31)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp)
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(onClick = onDismiss) {
                    Text("Cancel", color = textSecondary)
                }
                Spacer(modifier = Modifier.width(8.dp))
                Button(
                    onClick = {
                        val limitMinor = limitInput.toLongOrNull()?.times(100L)
                        val stmtDay = statementDayInput.toIntOrNull()
                        val dueDay = dueDayInput.toIntOrNull()
                        onSave(nickname.ifBlank { account.suggestedNickname }, limitMinor, stmtDay, dueDay)
                        onDismiss()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = purplePrimary),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Save Changes", fontWeight = FontWeight.Bold, color = Color.White)
                }
            }
        }
    }
}
