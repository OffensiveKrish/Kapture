package com.creditcardmanager.app.ui.screens.vault

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.OpenableColumns
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.outlined.*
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
import androidx.core.content.FileProvider
import com.creditcardmanager.app.domain.model.FinancialVaultDocument
import com.creditcardmanager.app.domain.model.VaultDocumentCategory
import com.creditcardmanager.app.ui.theme.KapturePrimaryPurple
import com.creditcardmanager.app.ui.viewmodel.AppViewModel
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.UUID

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditVaultDocumentScreen(
    documentId: String? = null,
    initialCardId: String? = null,
    initialRecordId: String? = null,
    viewModel: AppViewModel,
    onNavigateUp: () -> Unit
) {
    val context = LocalContext.current
    val documents by viewModel.vaultDocuments.collectAsState()
    val cards by viewModel.cards.collectAsState()
    val financialRecords by viewModel.financialRecords.collectAsState()

    val existingDoc = remember(documentId, documents) {
        if (!documentId.isNullOrBlank()) {
            documents.firstOrNull { it.id == documentId }
        } else null
    }

    var title by remember(existingDoc) { mutableStateOf(existingDoc?.title ?: "") }
    var selectedCategory by remember(existingDoc) {
        mutableStateOf(existingDoc?.category ?: VaultDocumentCategory.INSURANCE_POLICIES)
    }
    var documentType by remember(existingDoc) {
        mutableStateOf(existingDoc?.documentType ?: "Policy Bond")
    }
    var institutionName by remember(existingDoc) {
        mutableStateOf(existingDoc?.institutionName ?: "")
    }
    var accountOrPolicyNumber by remember(existingDoc) {
        mutableStateOf(existingDoc?.accountOrPolicyNumberMasked ?: "")
    }
    var originalLocation by remember(existingDoc) {
        mutableStateOf(existingDoc?.originalLocation ?: "")
    }
    var linkedCardId by remember(existingDoc, initialCardId) {
        mutableStateOf(existingDoc?.linkedCardId ?: initialCardId)
    }
    var linkedRecordId by remember(existingDoc, initialRecordId) {
        mutableStateOf(existingDoc?.linkedFinancialRecordId ?: initialRecordId)
    }
    var expiryDateMillis by remember(existingDoc) {
        mutableStateOf(existingDoc?.expiryDate)
    }
    var hasReminder by remember(existingDoc) {
        mutableStateOf(existingDoc?.hasReminder ?: false)
    }
    var reminderDaysBefore by remember(existingDoc) {
        mutableIntStateOf(7)
    }
    var isSharedWithLegacyPartner by remember(existingDoc) {
        mutableStateOf(existingDoc?.isSharedWithLegacyPartner ?: true)
    }
    var notes by remember(existingDoc) {
        mutableStateOf(existingDoc?.notes ?: "")
    }
    var attachedFilePath by remember(existingDoc) {
        mutableStateOf(existingDoc?.fileUri)
    }
    var attachedFileName by remember(existingDoc) {
        mutableStateOf(existingDoc?.fileUri?.let { File(it).name })
    }

    var showDatePicker by remember { mutableStateOf(false) }
    var showCategoryDropdown by remember { mutableStateOf(false) }
    var showAccountDropdown by remember { mutableStateOf(false) }

    val dateFormat = remember { SimpleDateFormat("dd MMM yyyy", Locale.getDefault()) }

    // Derive linked account name
    val linkedAccountDisplay = remember(linkedCardId, linkedRecordId, cards, financialRecords) {
        if (!linkedCardId.isNullOrBlank()) {
            val card = cards.firstOrNull { it.id == linkedCardId }
            if (card != null) "${card.bankName} ${card.nickname} (•••• ${card.lastFourDigits})" else "Linked Card"
        } else if (!linkedRecordId.isNullOrBlank()) {
            val rec = financialRecords.firstOrNull { it.id == linkedRecordId }
            if (rec != null) "${rec.institutionOrIssuer} ${rec.accountName} (${rec.accountNumberMasked ?: ""})" else "Linked Account"
        } else {
            "None (General Document)"
        }
    }

    // File picker launcher
    val filePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            try {
                var displayName = "vault_document"
                context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
                    val nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    if (nameIndex != -1 && cursor.moveToFirst()) {
                        displayName = cursor.getString(nameIndex)
                    }
                }

                val vaultDir = File(context.filesDir, "vault").apply { mkdirs() }
                val targetFile = File(vaultDir, "${System.currentTimeMillis()}_${displayName.replace(" ", "_")}")

                context.contentResolver.openInputStream(uri)?.use { input ->
                    FileOutputStream(targetFile).use { output ->
                        input.copyTo(output)
                    }
                }

                attachedFilePath = targetFile.absolutePath
                attachedFileName = displayName
                Toast.makeText(context, "Document attached successfully", Toast.LENGTH_SHORT).show()
            } catch (e: Exception) {
                Toast.makeText(context, "Failed to import document: ${e.localizedMessage}", Toast.LENGTH_LONG).show()
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        if (existingDoc != null) "Edit Document" else "Add Vault Document",
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateUp) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Document Title
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Document Title *") },
                placeholder = { Text("e.g. Term Life Insurance Bond, SBI FD Receipt") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = KapturePrimaryPurple,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
                )
            )

            // Category Selector
            Box {
                OutlinedTextField(
                    value = selectedCategory.displayName,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Category *") },
                    trailingIcon = {
                        IconButton(onClick = { showCategoryDropdown = true }) {
                            Icon(Icons.Outlined.ArrowDropDown, contentDescription = "Select Category")
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { showCategoryDropdown = true },
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = KapturePrimaryPurple,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
                    )
                )

                DropdownMenu(
                    expanded = showCategoryDropdown,
                    onDismissRequest = { showCategoryDropdown = false }
                ) {
                    VaultDocumentCategory.entries.filter { it != VaultDocumentCategory.ALL }.forEach { cat ->
                        DropdownMenuItem(
                            text = { Text(cat.displayName) },
                            onClick = {
                                selectedCategory = cat
                                showCategoryDropdown = false
                            }
                        )
                    }
                }
            }

            // Institution Name & Document Type Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = institutionName,
                    onValueChange = { institutionName = it },
                    label = { Text("Institution / Bank *") },
                    placeholder = { Text("e.g. HDFC Life, SBI") },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = KapturePrimaryPurple,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
                    )
                )
                OutlinedTextField(
                    value = documentType,
                    onValueChange = { documentType = it },
                    label = { Text("Type") },
                    placeholder = { Text("Policy Bond") },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = KapturePrimaryPurple,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
                    )
                )
            }

            // Policy / Account / Certificate Number
            OutlinedTextField(
                value = accountOrPolicyNumber,
                onValueChange = { accountOrPolicyNumber = it },
                label = { Text("Account / Policy / Folio Number") },
                placeholder = { Text("e.g. •••• 4589 or POL-992384") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = KapturePrimaryPurple,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
                )
            )

            // Link to Financial Account
            Box {
                OutlinedTextField(
                    value = linkedAccountDisplay,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Link to Financial Account") },
                    trailingIcon = {
                        IconButton(onClick = { showAccountDropdown = true }) {
                            Icon(Icons.Outlined.ArrowDropDown, contentDescription = "Select Account")
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { showAccountDropdown = true },
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = KapturePrimaryPurple,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
                    )
                )

                DropdownMenu(
                    expanded = showAccountDropdown,
                    onDismissRequest = { showAccountDropdown = false }
                ) {
                    DropdownMenuItem(
                        text = { Text("None (General Family Record)") },
                        onClick = {
                            linkedCardId = null
                            linkedRecordId = null
                            showAccountDropdown = false
                        }
                    )
                    if (cards.isNotEmpty()) {
                        HorizontalDivider()
                        Text(
                            "Credit Cards",
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                        )
                        cards.forEach { c ->
                            DropdownMenuItem(
                                text = { Text("${c.bankName} ${c.nickname} (•••• ${c.lastFourDigits})") },
                                onClick = {
                                    linkedCardId = c.id
                                    linkedRecordId = null
                                    showAccountDropdown = false
                                }
                            )
                        }
                    }
                    if (financialRecords.isNotEmpty()) {
                        HorizontalDivider()
                        Text(
                            "Bank Accounts & Assets",
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                        )
                        financialRecords.forEach { rec ->
                            DropdownMenuItem(
                                text = { Text("${rec.institutionOrIssuer} ${rec.accountName} (${rec.accountNumberMasked ?: ""})") },
                                onClick = {
                                    linkedRecordId = rec.id
                                    linkedCardId = null
                                    showAccountDropdown = false
                                }
                            )
                        }
                    }
                }
            }

            // UpgrdifyLocker Physical Storage Location
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                OutlinedTextField(
                    value = originalLocation,
                    onValueChange = { originalLocation = it },
                    label = { Text("Physical Document Location") },
                    placeholder = { Text("e.g. Master Bedroom Safe, Top Shelf Folder #2") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = KapturePrimaryPurple,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
                    )
                )
                // Quick Location Chips
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf("Home Safe", "Bank Locker", "Desk Drawer", "Filing Box").forEach { loc ->
                        SuggestionChip(
                            onClick = { originalLocation = loc },
                            label = { Text(loc, fontSize = 11.sp) }
                        )
                    }
                }
            }

            // Digital Attachment Card
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Outlined.AttachFile, contentDescription = null, tint = KapturePrimaryPurple)
                            Text("Digital Attachment (PDF / Image)", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        }
                        if (attachedFilePath != null) {
                            IconButton(
                                onClick = {
                                    attachedFilePath = null
                                    attachedFileName = null
                                },
                                modifier = Modifier.size(24.dp)
                            ) {
                                Icon(Icons.Default.Close, contentDescription = "Remove", tint = MaterialTheme.colorScheme.error)
                            }
                        }
                    }

                    if (attachedFilePath != null) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(Icons.Outlined.Description, contentDescription = null, tint = KapturePrimaryPurple)
                                    Text(
                                        attachedFileName ?: "Attached File",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Medium,
                                        maxLines = 1
                                    )
                                }
                                TextButton(
                                    onClick = {
                                        try {
                                            val file = File(attachedFilePath!!)
                                            val uri = FileProvider.getUriForFile(
                                                context,
                                                "${context.packageName}.fileprovider",
                                                file
                                            )
                                            val viewIntent = Intent(Intent.ACTION_VIEW).apply {
                                                setDataAndType(
                                                    uri,
                                                    if (file.name.endsWith(".pdf", ignoreCase = true)) "application/pdf" else "image/*"
                                                )
                                                flags = Intent.FLAG_GRANT_READ_URI_PERMISSION
                                            }
                                            context.startActivity(Intent.createChooser(viewIntent, "View Document"))
                                        } catch (e: Exception) {
                                            Toast.makeText(context, "No app found to open this document", Toast.LENGTH_SHORT).show()
                                        }
                                    }
                                ) {
                                    Text("Preview", fontWeight = FontWeight.Bold, color = KapturePrimaryPurple)
                                }
                            }
                        }
                    } else {
                        OutlinedButton(
                            onClick = {
                                filePickerLauncher.launch(arrayOf("application/pdf", "image/*"))
                            },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Icon(Icons.Outlined.CloudUpload, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Attach Document File (PDF or Image)")
                        }
                    }
                }
            }

            // Expiry / Renewal Date
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { showDatePicker = true }
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text("Expiry / Renewal / Maturity Date", fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                        Text(
                            if (expiryDateMillis != null) dateFormat.format(Date(expiryDateMillis!!)) else "No expiry configured (Tap to set)",
                            fontSize = 12.sp,
                            color = if (expiryDateMillis != null) KapturePrimaryPurple else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Icon(Icons.Default.CalendarToday, contentDescription = "Select Date", tint = KapturePrimaryPurple)
                }
            }

            // Expiry Reminder Toggle & Days Selector
            if (expiryDateMillis != null) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Icon(Icons.Outlined.Alarm, contentDescription = null, tint = KapturePrimaryPurple)
                                Column {
                                    Text("Scheduled Renewal Reminder", fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                                    Text("Sends notification alert before document renewal or maturity", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                            Switch(
                                checked = hasReminder,
                                onCheckedChange = { hasReminder = it },
                                colors = SwitchDefaults.colors(checkedThumbColor = KapturePrimaryPurple, checkedTrackColor = KapturePrimaryPurple.copy(alpha = 0.4f))
                            )
                        }

                        AnimatedVisibility(visible = hasReminder) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 4.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                listOf(30, 15, 7, 1).forEach { days ->
                                    FilterChip(
                                        selected = reminderDaysBefore == days,
                                        onClick = { reminderDaysBefore = days },
                                        label = { Text("$days days prior", fontSize = 11.sp) }
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Legacy Partner Recovery Authorization
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(Icons.Outlined.Shield, contentDescription = null, tint = Color(0xFF3B82F6))
                        Column {
                            Text("Designate for Legacy Recovery", fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                            Text("Authorize your nominated legacy partner to access this document upon verified succession.", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                    Switch(
                        checked = isSharedWithLegacyPartner,
                        onCheckedChange = { isSharedWithLegacyPartner = it },
                        colors = SwitchDefaults.colors(checkedThumbColor = Color(0xFF3B82F6), checkedTrackColor = Color(0xFF3B82F6).copy(alpha = 0.4f))
                    )
                }
            }

            // Notes / Instructions for Family
            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it },
                label = { Text("Instructions & Notes for Family") },
                placeholder = { Text("e.g. Agent contact number, cashless claim hospital network, claim process...") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 3,
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = KapturePrimaryPurple,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
                )
            )

            // Save Button
            Button(
                onClick = {
                    if (title.isBlank() || institutionName.isBlank()) return@Button
                    val computedReminderDate = if (hasReminder && expiryDateMillis != null) {
                        expiryDateMillis!! - (reminderDaysBefore.toLong() * 24 * 60 * 60 * 1000)
                    } else null

                    val docToSave = FinancialVaultDocument(
                        id = existingDoc?.id ?: UUID.randomUUID().toString(),
                        title = title.trim(),
                        category = selectedCategory,
                        documentType = documentType.trim().ifBlank { "Document" },
                        institutionName = institutionName.trim(),
                        accountOrPolicyNumberMasked = accountOrPolicyNumber.trim().ifBlank { null },
                        originalLocation = originalLocation.trim(),
                        linkedCardId = linkedCardId,
                        linkedFinancialRecordId = linkedRecordId,
                        linkedAccountName = if (linkedAccountDisplay != "None (General Document)") linkedAccountDisplay else null,
                        fileUri = attachedFilePath,
                        expiryDate = expiryDateMillis,
                        hasReminder = hasReminder && expiryDateMillis != null,
                        reminderDate = computedReminderDate,
                        isSharedWithLegacyPartner = isSharedWithLegacyPartner,
                        notes = notes.trim(),
                        createdAt = existingDoc?.createdAt ?: System.currentTimeMillis(),
                        updatedAt = System.currentTimeMillis()
                    )
                    viewModel.saveVaultDocument(docToSave) {
                        onNavigateUp()
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                enabled = title.isNotBlank() && institutionName.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = KapturePrimaryPurple),
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(Icons.Default.Check, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Save Document", fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }
        }
    }

    if (showDatePicker) {
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = expiryDateMillis ?: System.currentTimeMillis()
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    expiryDateMillis = datePickerState.selectedDateMillis
                    showDatePicker = false
                }) {
                    Text("OK", fontWeight = FontWeight.Bold, color = KapturePrimaryPurple)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("Cancel")
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }
}
