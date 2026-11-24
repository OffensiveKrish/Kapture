package com.creditcardmanager.app.ui.screens.settings

import androidx.compose.runtime.Composable
import com.creditcardmanager.app.ui.viewmodel.AppViewModel

/**
 * Unified Appearance Settings Screen.
 * Consolidated to delegate directly to the authoritative [GeneralAppearanceSettingsScreen]
 * to eliminate duplicate workflows and fragmented preference screens.
 */
@Composable
fun AppearanceSettingsScreen(
    viewModel: AppViewModel,
    onNavigate: (String) -> Unit = {},
    onNavigateUp: () -> Unit
) {
    GeneralAppearanceSettingsScreen(
        viewModel = viewModel,
        onNavigate = onNavigate,
        onNavigateUp = onNavigateUp
    )
}
