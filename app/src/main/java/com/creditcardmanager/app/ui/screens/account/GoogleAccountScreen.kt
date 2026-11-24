package com.creditcardmanager.app.ui.screens.account

import androidx.compose.runtime.Composable
import com.creditcardmanager.app.ui.viewmodel.AppViewModel

/**
 * GoogleAccountScreen has been consolidated into the unified [ProfileScreen].
 * This composable is retained as a compatibility entry point so that any existing routes
 * or deep links continue to open the unified Profile and Cloud Synchronization experience.
 */
@Composable
fun GoogleAccountScreen(
    viewModel: AppViewModel,
    onLaunchGoogleSignIn: () -> Unit,
    onNavigate: (String) -> Unit,
    onNavigateUp: () -> Unit
) {
    ProfileScreen(
        viewModel = viewModel,
        onLaunchGoogleSignIn = onLaunchGoogleSignIn,
        onNavigate = onNavigate,
        onNavigateUp = onNavigateUp
    )
}
