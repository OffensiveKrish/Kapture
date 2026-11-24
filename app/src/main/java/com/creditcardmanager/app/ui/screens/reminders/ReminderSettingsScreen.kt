package com.creditcardmanager.app.ui.screens.reminders

import androidx.compose.runtime.Composable
import com.creditcardmanager.app.ui.screens.settings.NotificationSettingsScreen
import com.creditcardmanager.app.ui.viewmodel.AppViewModel

/**
 * Unified single-page Notifications & Reminders Screen.
 * Delegates directly to [NotificationSettingsScreen] so that there are no duplicate or multiple screens.
 */
@Composable
fun ReminderSettingsScreen(
    viewModel: AppViewModel,
    onNavigate: (String) -> Unit = {},
    onNavigateUp: () -> Unit
) {
    NotificationSettingsScreen(
        viewModel = viewModel,
        onNavigate = onNavigate,
        onNavigateUp = onNavigateUp
    )
}
