package com.creditcardmanager.app.ui.screens.settings

import androidx.compose.runtime.Composable
import com.creditcardmanager.app.ui.viewmodel.AppViewModel

/**
 * Unified Privacy & Data Management Screen.
 * Consolidated to delegate directly to the authoritative [DataManagementScreen]
 * ensuring centralized backup, restore, export, and recycle bin management.
 */
@Composable
fun PrivacyDataManagementScreen(
    viewModel: AppViewModel,
    onNavigateUp: () -> Unit,
    onNavigateToTrash: () -> Unit = {},
    onNavigateToBackup: () -> Unit = {},
    onNavigateToRestore: () -> Unit = {},
    onNavigateToImport: () -> Unit = {},
    onNavigateToStatements: () -> Unit = {},
    onNavigateToMaintenance: () -> Unit = {}
) {
    DataManagementScreen(
        viewModel = viewModel,
        onNavigateBack = onNavigateUp,
        onNavigateToTrash = onNavigateToTrash,
        onNavigateToBackup = onNavigateToBackup,
        onNavigateToRestore = onNavigateToRestore,
        onNavigateToImport = onNavigateToImport,
        onNavigateToStatements = onNavigateToStatements,
        onNavigateToMaintenance = onNavigateToMaintenance
    )
}
