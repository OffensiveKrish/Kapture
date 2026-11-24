package com.creditcardmanager.app.ui.screens.settings

import androidx.compose.runtime.Composable
import com.creditcardmanager.app.ui.viewmodel.AppViewModel

/**
 * Unified Security Settings Screen.
 * Consolidated to delegate directly to the authoritative [PrivacySecuritySettingsScreen]
 * to eliminate duplicate security screens and ensure single-source authentication management.
 */
@Composable
fun SecuritySettingsScreen(
    viewModel: AppViewModel,
    onNavigate: (String) -> Unit = {},
    onNavigateUp: () -> Unit
) {
    PrivacySecuritySettingsScreen(
        viewModel = viewModel,
        onNavigate = onNavigate,
        onNavigateUp = onNavigateUp
    )
}
