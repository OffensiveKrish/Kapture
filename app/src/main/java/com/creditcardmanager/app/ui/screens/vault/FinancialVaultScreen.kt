package com.creditcardmanager.app.ui.screens.vault

import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import com.creditcardmanager.app.domain.model.ExpiryStatus
import com.creditcardmanager.app.domain.model.FinancialVaultDocument
import com.creditcardmanager.app.domain.model.VaultDocumentCategory
import com.creditcardmanager.app.ui.navigation.Screen
import com.creditcardmanager.app.ui.theme.KapturePrimaryPurple
import com.creditcardmanager.app.ui.viewmodel.AppViewModel
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

enum class VaultSortOption(val displayName: String) {
    EXPIRY_SOONEST("Expiry (Soonest)"),
    NEWEST_ADDED("Newest Added"),
    TITLE_AZ("Name (A - Z)")
}

enum class VaultFilterTag(val displayName: String) {
    ALL("All"),
    EXPIRING_SOON("🚨 Expiring"),
    LEGACY_SHARED("🛡️ Legacy Nominee"),
    WITH_ATTACHMENT("📎 Attachments")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FinancialVaultScreen(
    viewModel: AppViewModel,
    onNavigate: (String) -> Unit,
    onNavigateUp: () -> Unit
) {
    val context = LocalContext.current
    val documents by viewModel.vaultDocuments.collectAsState()
    val partnerProfile by viewModel.partnerRecoveryProfile.collectAsState()
    var selectedCategory by remember { mutableStateOf(VaultDocumentCategory.ALL) }
    var selectedFilterTag by remember { mutableStateOf(VaultFilterTag.ALL) }
    var selectedSortOption by remember { mutableStateOf(VaultSortOption.EXPIRY_SOONEST) }
    var showSortMenu by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }
    var showDeleteConfirmDialog by remember { mutableStateOf<FinancialVaultDocument?>(null) }
    var viewingDocumentDetails by remember { mutableStateOf<FinancialVaultDocument?>(null) }

    val filteredAndSortedDocs = remember(documents, selectedCategory, selectedFilterTag, selectedSortOption, searchQuery) {
        val filtered = documents.filter { doc ->
            val matchesCategory = (selectedCategory == VaultDocumentCategory.ALL) || (doc.category == selectedCategory)
            val matchesTag = when (selectedFilterTag) {
                VaultFilterTag.ALL -> true
                VaultFilterTag.EXPIRING_SOON -> {
                    val exp = doc.getExpiryStatus()
                    exp != null && (exp is ExpiryStatus.EXPIRING_CRITICAL || exp is ExpiryStatus.EXPIRED || exp is ExpiryStatus.EXPIRING_SOON)
                }
                VaultFilterTag.LEGACY_SHARED -> doc.isSharedWithLegacyPartner
                VaultFilterTag.WITH_ATTACHMENT -> !doc.fileUri.isNullOrBlank()
            }
            val q = searchQuery.trim().lowercase(Locale.ROOT)
            val matchesQuery = if (q.isBlank()) true else {
                doc.title.lowercase(Locale.ROOT).contains(q) ||
                doc.institutionName.lowercase(Locale.ROOT).contains(q) ||
                doc.documentType.lowercase(Locale.ROOT).contains(q) ||
                doc.originalLocation.lowercase(Locale.ROOT).contains(q) ||
                (doc.linkedAccountName?.lowercase(Locale.ROOT)?.contains(q) == true) ||
                (doc.accountOrPolicyNumberMasked?.contains(q) == true)
            }
            matchesCategory && matchesTag && matchesQuery
        }

        when (selectedSortOption) {
            VaultSortOption.EXPIRY_SOONEST -> filtered.sortedWith(
                compareBy(
                    { it.expiryDate == null }, // Docs with expiry dates come first
                    { it.expiryDate ?: Long.MAX_VALUE }
                )
            )
            VaultSortOption.NEWEST_ADDED -> filtered.sortedByDescending { it.createdAt }
            VaultSortOption.TITLE_AZ -> filtered.sortedBy { it.title.lowercase(Locale.ROOT) }
        }
    }

    val urgentCount = remember(documents) {
        documents.count { doc ->
            val exp = doc.getExpiryStatus()
            exp != null && exp.isUrgent
        }
    }

    val legacyCount = remember(documents) {
        documents.count { it.isSharedWithLegacyPartner }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Financial Vault", fontWeight = FontWeight.Bold, fontSize = 20.sp)
                        Text("Secure Storage & Document Locker", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateUp) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    Box {
                        IconButton(onClick = { showSortMenu = true }) {
                            Icon(Icons.Outlined.Sort, contentDescription = "Sort")
                        }
                        DropdownMenu(
                            expanded = showSortMenu,
                            onDismissRequest = { showSortMenu = false }
                        ) {
                            VaultSortOption.entries.forEach { option ->
                                DropdownMenuItem(
                                    text = { Text(option.displayName, fontWeight = if (selectedSortOption == option) FontWeight.Bold else FontWeight.Normal) },
                                    leadingIcon = {
                                        if (selectedSortOption == option) {
                                            Icon(Icons.Default.Check, contentDescription = null, tint = KapturePrimaryPurple)
                                        }
                                    },
                                    onClick = {
                                        selectedSortOption = option
                                        showSortMenu = false
                                    }
                                )
                            }
                        }
                    }
                    IconButton(onClick = { onNavigate(Screen.AddEditVaultDocument.createRoute()) }) {
                        Icon(Icons.Default.Add, contentDescription = "Add Document", tint = KapturePrimaryPurple)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { onNavigate(Screen.AddEditVaultDocument.createRoute()) },
                containerColor = KapturePrimaryPurple,
                contentColor = Color.White,
                shape = CircleShape
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add Document")
            }
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Security Badge Banner
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = KapturePrimaryPurple.copy(alpha = 0.08f)),
                    border = BorderStroke(1.dp, KapturePrimaryPurple.copy(alpha = 0.25f))
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(KapturePrimaryPurple.copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Outlined.Lock, contentDescription = null, tint = KapturePrimaryPurple, modifier = Modifier.size(20.dp))
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Hardware-Backed AES-256-GCM", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurface)
                            Text("Your sensitive financial documents, policies, and certificates are encrypted offline inside device storage.", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }

            // Storage Quota & Capacity Banner
            item {
                val totalDocs = documents.size
                val totalBytes = remember(documents) {
                    documents.sumOf { doc ->
                        try {
                            doc.fileUri?.let { File(it).length() } ?: 0L
                        } catch (_: Exception) { 0L }
                    }
                }
                val totalKb = totalBytes / 1024
                val totalMb = totalKb / 1024f
                val quotaMb = 50f
                val progress = (totalMb / quotaMb).coerceIn(0.01f, 1f)

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Icon(Icons.Outlined.PieChart, contentDescription = null, tint = KapturePrimaryPurple, modifier = Modifier.size(18.dp))
                                Text("Offline Vault Storage", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            }
                            Text(
                                text = "$totalDocs Docs (${totalKb} KB used)",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        LinearProgressIndicator(
                            progress = { progress },
                            modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp)),
                            color = KapturePrimaryPurple,
                            trackColor = MaterialTheme.colorScheme.surfaceVariant
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Allowed formats: PDF, JPG, PNG", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text("Hardware-Backed AES-256", fontSize = 10.sp, fontWeight = FontWeight.SemiBold, color = KapturePrimaryPurple)
                        }
                    }
                }
            }


            // Financial Legacy Recovery Nominee Card (Inside Vault)
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onNavigate(Screen.PartnerRecoverySettings.route) },
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFEFF6FF)),
                    border = BorderStroke(1.dp, Color(0xFFBFDBFE))
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(Color(0xFFDBEAFE)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Outlined.Shield,
                                contentDescription = null,
                                tint = Color(0xFF1D4ED8),
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    "Financial Legacy Recovery",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    color = Color(0xFF1E3A8A)
                                )
                                Surface(
                                    shape = RoundedCornerShape(4.dp),
                                    color = if (partnerProfile.isConfigured) Color(0xFFDCFCE7) else Color(0xFFFEF3C7)
                                ) {
                                    Text(
                                        if (partnerProfile.isConfigured) "NOMINEE ACTIVE" else "NOMINATE PARTNER",
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (partnerProfile.isConfigured) Color(0xFF15803D) else Color(0xFFB45309),
                                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                if (partnerProfile.isConfigured) {
                                    "Nominee: ${partnerProfile.partnerName} (${partnerProfile.relationship.displayName}) • $legacyCount shared docs • Tap to manage"
                                } else {
                                    "Nominate a trusted family partner to access designated financial records in case of emergency."
                                },
                                fontSize = 11.sp,
                                color = Color(0xFF2563EB)
                            )
                        }
                        Icon(
                            Icons.Default.ChevronRight,
                            contentDescription = "Manage Nominee",
                            tint = Color(0xFF2563EB),
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            // Summary Metric Strip
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    VaultStatPill(
                        label = "Total Records",
                        value = "${documents.size}",
                        color = KapturePrimaryPurple,
                        modifier = Modifier.weight(1f)
                    )
                    VaultStatPill(
                        label = "Urgent / Expiring",
                        value = "$urgentCount",
                        color = if (urgentCount > 0) Color(0xFFEF4444) else Color(0xFF10B981),
                        modifier = Modifier.weight(1f)
                    )
                    VaultStatPill(
                        label = "Legacy Shared",
                        value = "$legacyCount",
                        color = Color(0xFF3B82F6),
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Search Bar
            item {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("Search documents, banks, policies...", fontSize = 13.sp) },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, modifier = Modifier.size(18.dp)) },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(Icons.Default.Close, contentDescription = "Clear", modifier = Modifier.size(16.dp))
                            }
                        }
                    },
                    shape = RoundedCornerShape(14.dp),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = KapturePrimaryPurple,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)
                    )
                )
            }

            // Category Filter Scroll Row
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    VaultDocumentCategory.entries.forEach { cat ->
                        FilterChip(
                            selected = selectedCategory == cat,
                            onClick = { selectedCategory = cat },
                            label = { Text(cat.displayName, fontSize = 12.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = KapturePrimaryPurple,
                                selectedLabelColor = Color.White
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = selectedCategory == cat,
                                selectedBorderColor = KapturePrimaryPurple
                            )
                        )
                    }
                }
            }

            // Sub-filter Tag Chips (All, Expiring, Legacy, Attachments)
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    VaultFilterTag.entries.forEach { tag ->
                        SuggestionChip(
                            onClick = { selectedFilterTag = tag },
                            label = {
                                Text(
                                    tag.displayName,
                                    fontSize = 11.sp,
                                    fontWeight = if (selectedFilterTag == tag) FontWeight.Bold else FontWeight.Normal,
                                    color = if (selectedFilterTag == tag) KapturePrimaryPurple else MaterialTheme.colorScheme.onSurface
                                )
                            },
                            colors = SuggestionChipDefaults.suggestionChipColors(
                                containerColor = if (selectedFilterTag == tag) KapturePrimaryPurple.copy(alpha = 0.12f) else MaterialTheme.colorScheme.surface
                            ),
                            border = SuggestionChipDefaults.suggestionChipBorder(
                                enabled = true,
                                borderColor = if (selectedFilterTag == tag) KapturePrimaryPurple else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                            )
                        )
                    }
                }
            }

            // Document Count & Sort Header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "${filteredAndSortedDocs.size} documents found",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        "Sorted by: ${selectedSortOption.displayName}",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            // Document Cards List
            if (filteredAndSortedDocs.isEmpty()) {
                item {
                    VaultEmptyState(
                        isFiltered = selectedCategory != VaultDocumentCategory.ALL || selectedFilterTag != VaultFilterTag.ALL || searchQuery.isNotBlank(),
                        onAddClick = { onNavigate(Screen.AddEditVaultDocument.createRoute()) }
                    )
                }
            } else {
                items(filteredAndSortedDocs, key = { it.id }) { doc ->
                    VaultDocumentCard(
                        doc = doc,
                        onViewDetails = { viewingDocumentDetails = doc },
                        onEdit = { onNavigate(Screen.AddEditVaultDocument.createRoute(doc.id)) },
                        onDelete = { showDeleteConfirmDialog = doc },
                        onOpenFile = {
                            if (!doc.fileUri.isNullOrBlank()) {
                                openVaultFile(context, doc.fileUri)
                            }
                        }
                    )
                }
            }

            item {
                Spacer(modifier = Modifier.height(72.dp))
            }
        }
    }

    // Document Details Dialog
    viewingDocumentDetails?.let { doc ->
        DocumentDetailsDialog(
            doc = doc,
            onDismiss = { viewingDocumentDetails = null },
            onEdit = {
                viewingDocumentDetails = null
                onNavigate(Screen.AddEditVaultDocument.createRoute(doc.id))
            },
            onOpenFile = {
                if (!doc.fileUri.isNullOrBlank()) {
                    openVaultFile(context, doc.fileUri)
                }
            }
        )
    }

    // Delete Confirmation Dialog
    showDeleteConfirmDialog?.let { doc ->
        AlertDialog(
            onDismissRequest = { showDeleteConfirmDialog = null },
            icon = { Icon(Icons.Default.Delete, contentDescription = null, tint = MaterialTheme.colorScheme.error) },
            title = { Text("Delete Document?") },
            text = { Text("Are you sure you want to delete '${doc.title}'? This action will remove the record and any scheduled reminders.") },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.deleteVaultDocument(doc.id) {
                            showDeleteConfirmDialog = null
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("Delete")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirmDialog = null }) {
                    Text("Cancel")
                }
            }
        )
    }
}

private fun openVaultFile(context: Context, filePath: String) {
    try {
        val file = File(filePath)
        if (!file.exists()) {
            Toast.makeText(context, "Attachment file not found", Toast.LENGTH_SHORT).show()
            return
        }
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
        val mimeType = if (file.name.endsWith(".pdf", ignoreCase = true)) "application/pdf" else "image/*"
        val viewIntent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, mimeType)
            flags = Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK
        }
        context.startActivity(Intent.createChooser(viewIntent, "Open Document"))
    } catch (e: Exception) {
        Toast.makeText(context, "Unable to open document: ${e.localizedMessage}", Toast.LENGTH_LONG).show()
    }
}

@Composable
private fun VaultStatPill(
    label: String,
    value: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
    ) {
        Column(
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(value, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = color)
            Text(label, fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
private fun VaultDocumentCard(
    doc: FinancialVaultDocument,
    onViewDetails: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onOpenFile: () -> Unit
) {
    val expiryStatus = remember(doc) { doc.getExpiryStatus() }
    val dateFormat = remember { SimpleDateFormat("dd MMM yyyy", Locale.getDefault()) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onViewDetails() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(getCategoryColor(doc.category).copy(alpha = 0.15f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = getCategoryIcon(doc.category),
                            contentDescription = null,
                            tint = getCategoryColor(doc.category),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = doc.title,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${doc.institutionName} • ${doc.documentType}",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (!doc.fileUri.isNullOrBlank()) {
                        IconButton(onClick = onOpenFile, modifier = Modifier.size(28.dp)) {
                            Icon(Icons.Outlined.AttachFile, contentDescription = "View Attachment", tint = KapturePrimaryPurple, modifier = Modifier.size(18.dp))
                        }
                    }
                    IconButton(onClick = onEdit, modifier = Modifier.size(28.dp)) {
                        Icon(Icons.Outlined.Edit, contentDescription = "Edit", tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(16.dp))
                    }
                    IconButton(onClick = onDelete, modifier = Modifier.size(28.dp)) {
                        Icon(Icons.Outlined.Delete, contentDescription = "Delete", tint = MaterialTheme.colorScheme.error.copy(alpha = 0.8f), modifier = Modifier.size(16.dp))
                    }
                }
            }

            // Expiry Badge
            if (expiryStatus != null) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = if (expiryStatus.isUrgent) Color(0xFFFEE2E2) else Color(0xFFF1F5F9),
                    border = BorderStroke(1.dp, if (expiryStatus.isUrgent) Color(0xFFFCA5A5) else Color(0xFFCBD5E1))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            if (expiryStatus.isUrgent) Icons.Outlined.ErrorOutline else Icons.Outlined.Event,
                            contentDescription = null,
                            tint = if (expiryStatus.isUrgent) Color(0xFFDC2626) else Color(0xFF475569),
                            modifier = Modifier.size(12.dp)
                        )
                        Text(
                            expiryStatus.label,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (expiryStatus.isUrgent) Color(0xFFDC2626) else Color(0xFF475569)
                        )
                    }
                }
            }

                        // PDF / Media Format Thumbnail & Quota Badge
            if (!doc.fileUri.isNullOrBlank()) {
                val isPdf = doc.fileUri.endsWith(".pdf", ignoreCase = true) || doc.documentType.contains("pdf", ignoreCase = true)
                val isImg = doc.fileUri.endsWith(".png", ignoreCase = true) || doc.fileUri.endsWith(".jpg", ignoreCase = true) || doc.fileUri.endsWith(".jpeg", ignoreCase = true)
                val badgeColor = if (isPdf) androidx.compose.ui.graphics.Color(0xFFEF4444) else if (isImg) androidx.compose.ui.graphics.Color(0xFF0EA5E9) else KapturePrimaryPurple
                val badgeLabel = if (isPdf) "PDF ATTACHED" else if (isImg) "IMAGE RECEIPT" else "DOCUMENT"
                val badgeIcon = if (isPdf) androidx.compose.material.icons.Icons.Default.PictureAsPdf else if (isImg) androidx.compose.material.icons.Icons.Default.Image else androidx.compose.material.icons.Icons.Default.Description

                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = badgeColor.copy(alpha = 0.10f),
                    border = BorderStroke(1.dp, badgeColor.copy(alpha = 0.30f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(badgeIcon, contentDescription = null, modifier = Modifier.size(12.dp), tint = badgeColor)
                        Text(badgeLabel, fontSize = 10.sp, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold, color = badgeColor)
                    }
                }
            }

            // UpgrdifyLocker Physical Location & Nominee Badges
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (doc.originalLocation.isNotBlank()) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Icon(Icons.Outlined.Place, contentDescription = null, modifier = Modifier.size(10.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(doc.originalLocation, fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }

                if (doc.isSharedWithLegacyPartner) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = Color(0xFFDBEAFE)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Icon(Icons.Outlined.Shield, contentDescription = null, modifier = Modifier.size(10.dp), tint = Color(0xFF1D4ED8))
                            Text("Legacy Nominee", fontSize = 10.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF1D4ED8))
                        }
                    }
                }

                if (!doc.linkedAccountName.isNullOrBlank()) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = Color(0xFFEDE9FE)
                    ) {
                        Text(
                            doc.linkedAccountName,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Medium,
                            color = KapturePrimaryPurple,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DocumentDetailsDialog(
    doc: FinancialVaultDocument,
    onDismiss: () -> Unit,
    onEdit: () -> Unit,
    onOpenFile: () -> Unit
) {
    val dateFormat = remember { SimpleDateFormat("dd MMM yyyy", Locale.getDefault()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(getCategoryIcon(doc.category), contentDescription = null, tint = getCategoryColor(doc.category))
                Text(doc.title, fontWeight = FontWeight.Bold, fontSize = 17.sp)
            }
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                DetailRow("Category", doc.category.displayName)
                DetailRow("Institution / Issuer", doc.institutionName)
                DetailRow("Document Nature", doc.documentType)

                if (!doc.accountOrPolicyNumberMasked.isNullOrBlank()) {
                    DetailRow("Account / Policy #", doc.accountOrPolicyNumberMasked)
                }

                if (doc.originalLocation.isNotBlank()) {
                    DetailRow("Physical Location", doc.originalLocation)
                }

                if (!doc.linkedAccountName.isNullOrBlank()) {
                    DetailRow("Linked Account", doc.linkedAccountName)
                }

                doc.expiryDate?.let {
                    DetailRow("Expiry / Renewal Date", dateFormat.format(Date(it)))
                }

                DetailRow("Legacy Partner Sharing", if (doc.isSharedWithLegacyPartner) "Enabled (Authorized for Nominee)" else "Private (Not shared)")

                if (!doc.fileUri.isNullOrBlank()) {
                    HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                    OutlinedButton(
                        onClick = onOpenFile,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(Icons.Outlined.Visibility, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Open Attached Document", fontSize = 13.sp)
                    }
                }

                if (doc.notes.isNotBlank()) {
                    HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                    Text("Instructions & Notes:", fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                    Text(doc.notes, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onEdit,
                colors = ButtonDefaults.buttonColors(containerColor = KapturePrimaryPurple)
            ) {
                Text("Edit Document")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Close")
            }
        }
    )
}

@Composable
private fun DetailRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, fontSize = 12.sp, fontWeight = FontWeight.Medium, color = MaterialTheme.colorScheme.onSurface)
    }
}

@Composable
private fun VaultEmptyState(
    isFiltered: Boolean,
    onAddClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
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
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(KapturePrimaryPurple.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Outlined.FolderShared,
                    contentDescription = null,
                    tint = KapturePrimaryPurple,
                    modifier = Modifier.size(28.dp)
                )
            }
            Text(
                if (isFiltered) "No Matching Documents Found" else "Your Financial Vault is Empty",
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp
            )
            Text(
                if (isFiltered) "Try adjusting your search query, category filter, or status tags."
                else "Store insurance policies, fixed deposit certificates, statements, receipts, and important succession records securely on your device.",
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
            if (!isFiltered) {
                Spacer(modifier = Modifier.height(4.dp))
                Button(
                    onClick = onAddClick,
                    colors = ButtonDefaults.buttonColors(containerColor = KapturePrimaryPurple),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.Add, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Add First Document")
                }
            }
        }
    }
}

private fun getCategoryColor(category: VaultDocumentCategory): Color {
    return when (category) {
        VaultDocumentCategory.ALL -> KapturePrimaryPurple
        VaultDocumentCategory.BANK_STATEMENTS -> Color(0xFF2563EB)
        VaultDocumentCategory.RECEIPTS_INVOICES -> Color(0xFF059669)
        VaultDocumentCategory.INSURANCE_POLICIES -> Color(0xFFD97706)
        VaultDocumentCategory.DEPOSIT_CERTIFICATES -> Color(0xFF7C3AED)
        VaultDocumentCategory.INVESTMENTS_DEMAT -> Color(0xFF0284C7)
        VaultDocumentCategory.IDENTITY_TAX -> Color(0xFFDC2626)
        VaultDocumentCategory.LEGAL_ESTATE -> Color(0xFF4F46E5)
        VaultDocumentCategory.OTHER -> Color(0xFF64748B)
    }
}

private fun getCategoryIcon(category: VaultDocumentCategory): ImageVector {
    return when (category) {
        VaultDocumentCategory.ALL -> Icons.Outlined.Folder
        VaultDocumentCategory.BANK_STATEMENTS -> Icons.Outlined.AccountBalance
        VaultDocumentCategory.RECEIPTS_INVOICES -> Icons.Outlined.Receipt
        VaultDocumentCategory.INSURANCE_POLICIES -> Icons.Outlined.HealthAndSafety
        VaultDocumentCategory.DEPOSIT_CERTIFICATES -> Icons.Outlined.Savings
        VaultDocumentCategory.INVESTMENTS_DEMAT -> Icons.Outlined.TrendingUp
        VaultDocumentCategory.IDENTITY_TAX -> Icons.Outlined.Badge
        VaultDocumentCategory.LEGAL_ESTATE -> Icons.Outlined.Gavel
        VaultDocumentCategory.OTHER -> Icons.Outlined.Description
    }
}
