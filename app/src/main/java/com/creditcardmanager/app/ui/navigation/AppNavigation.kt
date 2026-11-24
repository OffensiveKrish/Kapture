package com.creditcardmanager.app.ui.navigation

import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.creditcardmanager.app.ui.components.AppBottomBar
import com.creditcardmanager.app.ui.screens.cards.AddEditCardScreen
import com.creditcardmanager.app.ui.screens.cards.BillingCycleDetailsScreen
import com.creditcardmanager.app.ui.screens.cards.CardDetailsScreen
import com.creditcardmanager.app.ui.screens.cards.CreditLimitMonitorScreen
import com.creditcardmanager.app.ui.screens.cards.InterestFreeSortScreen
import com.creditcardmanager.app.ui.screens.cards.InterestRateCompareScreen
import com.creditcardmanager.app.ui.screens.cards.MyCardsScreen
import com.creditcardmanager.app.ui.components.AppSplashScreen
import com.creditcardmanager.app.ui.screens.finance.PersonalFinanceHubScreen
import com.creditcardmanager.app.ui.screens.finance.AddEditFinancialRecordScreen
import com.creditcardmanager.app.ui.screens.finance.FinancialDetailsScreen
import com.creditcardmanager.app.ui.screens.finance.FinancialAccountsScreen
import com.creditcardmanager.app.ui.screens.finance.BankAccountsScreen
import com.creditcardmanager.app.ui.screens.finance.BankAccountDetailsScreen
import com.creditcardmanager.app.ui.screens.finance.WalletsScreen
import com.creditcardmanager.app.ui.screens.finance.FixedDepositsGovtSchemesScreen
import com.creditcardmanager.app.ui.screens.finance.InvestmentsGoldScreen
import com.creditcardmanager.app.ui.screens.finance.OtherAssetsLiabilitiesScreen
import com.creditcardmanager.app.ui.screens.finance.FinancialAccountDetectionScreen
import com.creditcardmanager.app.ui.screens.finance.PreviouslyRemovedFinancialScreen
import com.creditcardmanager.app.ui.screens.vault.FinancialVaultScreen
import com.creditcardmanager.app.ui.screens.vault.AddEditVaultDocumentScreen
import com.creditcardmanager.app.ui.screens.partner.PartnerRecoverySettingsScreen
import com.creditcardmanager.app.ui.screens.partner.PartnerRecoveryPreviewScreen
import com.creditcardmanager.app.ui.screens.categories.AddEditCategoryScreen
import com.creditcardmanager.app.ui.screens.categories.CategoriesScreen
import com.creditcardmanager.app.ui.screens.dashboard.DashboardScreen
import com.creditcardmanager.app.ui.screens.feewaiver.AnnualFeeWaiverScreen
import com.creditcardmanager.app.ui.screens.importexport.BackupScreen
import com.creditcardmanager.app.ui.screens.importexport.ExportDataScreen
import com.creditcardmanager.app.ui.screens.importexport.ImportDataScreen
import com.creditcardmanager.app.ui.screens.importexport.RestoreScreen
import com.creditcardmanager.app.ui.screens.payments.AddPaymentScreen
import com.creditcardmanager.app.ui.screens.payments.PaymentDetailsScreen
import com.creditcardmanager.app.ui.screens.payments.PaymentsScreen
import com.creditcardmanager.app.ui.screens.reconciliation.ReconciliationDetailsScreen
import com.creditcardmanager.app.ui.screens.reconciliation.ReconciliationListScreen
import com.creditcardmanager.app.ui.screens.reminders.ReminderSettingsScreen
import com.creditcardmanager.app.ui.screens.reminders.RemindersScreen
import com.creditcardmanager.app.ui.screens.reports.ReportsScreen
import com.creditcardmanager.app.ui.screens.settings.AboutScreen
import com.creditcardmanager.app.ui.screens.settings.AppearanceSettingsScreen
import com.creditcardmanager.app.ui.screens.settings.AutomationSettingsScreen
import com.creditcardmanager.app.ui.screens.settings.CategoriesRulesSettingsScreen
import com.creditcardmanager.app.ui.screens.settings.CreditCardSettingsScreen
import com.creditcardmanager.app.ui.screens.settings.CurrencySettingsScreen
import com.creditcardmanager.app.ui.screens.settings.DataManagementScreen
import com.creditcardmanager.app.ui.screens.settings.GeneralAppearanceSettingsScreen
import com.creditcardmanager.app.ui.screens.settings.HelpGuideScreen
import com.creditcardmanager.app.ui.screens.settings.MaintenanceReconciliationSettingsScreen
import com.creditcardmanager.app.ui.screens.settings.NativeAuthGateScreen
import com.creditcardmanager.app.ui.screens.settings.NotificationSettingsScreen
import com.creditcardmanager.app.ui.screens.settings.PrivacyDataManagementScreen
import com.creditcardmanager.app.ui.screens.settings.PrivacySecuritySettingsScreen
import com.creditcardmanager.app.ui.screens.settings.SecuritySettingsScreen
import com.creditcardmanager.app.ui.screens.settings.SettingsScreen
import com.creditcardmanager.app.ui.screens.settings.TrashScreen
import com.creditcardmanager.app.ui.screens.statements.StatementDetailsScreen
import com.creditcardmanager.app.ui.screens.statements.StatementListScreen
import com.creditcardmanager.app.ui.screens.statements.StatementSettlementScreen
import com.creditcardmanager.app.ui.screens.transactions.AddEditTransactionScreen
import com.creditcardmanager.app.ui.screens.transactions.ReceiptPhotoViewerScreen
import com.creditcardmanager.app.ui.screens.transactions.RecurringTransactionDetailsScreen
import com.creditcardmanager.app.ui.screens.transactions.RecurringTransactionsScreen
import com.creditcardmanager.app.ui.screens.transactions.SmsAssistedEntryScreen
import com.creditcardmanager.app.ui.screens.transactions.TransactionDetailsScreen
import com.creditcardmanager.app.ui.screens.transactions.TransactionHistoryScreen
import com.creditcardmanager.app.ui.screens.security.EnableDeviceProtectionScreen
import com.creditcardmanager.app.ui.screens.welcome.OnboardingScreen
import com.creditcardmanager.app.ui.screens.welcome.WelcomeScreen
import com.creditcardmanager.app.ui.viewmodel.AppViewModel

@Composable
fun AppNavigation(
    viewModel: AppViewModel,
    onLaunchGoogleSignIn: (includeGmail: Boolean) -> Unit = {},
    onTriggerBiometric: (onError: (String) -> Unit) -> Unit = {}
) {
    val navController = rememberNavController()
    val isAppInitializing by viewModel.isAppInitializing.collectAsState()
    val isAppUnlocked by viewModel.isAppUnlocked.collectAsState()
    val isFirstLaunch by viewModel.isFirstLaunch.collectAsState()

    if (isAppInitializing) {
        AppSplashScreen(viewModel = viewModel)
        return
    }

    if (!isAppUnlocked) {
        NativeAuthGateScreen(
            viewModel = viewModel,
            onTriggerBiometric = onTriggerBiometric
        )
        return
    }

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    androidx.compose.runtime.LaunchedEffect(isAppUnlocked) {
        if (isAppUnlocked) {
            viewModel.consumePendingNavigationRoute()?.let { route ->
                navController.navigate(route) {
                    launchSingleTop = true
                }
            }
        }
    }

    // Dedicated full-screen entry/editor destinations where the bottom bar is intentionally omitted
    val isFullScreenFlow = currentRoute in listOf(
        Screen.Welcome.route,
        Screen.Onboarding.route,
        Screen.EnableDeviceProtection.route,
        Screen.ReceiptViewer.route,
        Screen.AddCard.route,
        Screen.AddTransaction.route,
        Screen.AddPayment.route,
        Screen.AddEditCategory.route
    ) || (currentRoute?.startsWith("edit_card") == true)
      || (currentRoute?.startsWith("edit_transaction") == true)
      || (currentRoute?.startsWith("edit_payment") == true)
      || (currentRoute?.startsWith("add_edit_") == true)
      || (currentRoute?.startsWith("receipt_viewer") == true)

    // Bottom Navigation Bar remains consistently visible on all primary application screens and management sections
    val isTopLevelScreen = !isFullScreenFlow

    val startDestination = if (isFirstLaunch) Screen.Welcome.route else Screen.Dashboard.route

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            if (isTopLevelScreen) {
                AppBottomBar(
                    currentRoute = currentRoute,
                    onNavigate = { route ->
                        if (currentRoute == route) {
                            return@AppBottomBar
                        }

                        val startDestId = navController.graph.findStartDestination().id
                        if (route == Screen.Dashboard.route) {
                            // Tapping Home ALWAYS navigates directly to the Home Dashboard, popping all stacked screens
                            navController.navigate(Screen.Dashboard.route) {
                                popUpTo(startDestId) {
                                    inclusive = false
                                }
                                launchSingleTop = true
                            }
                        } else {
                            // Tapping primary navigation tabs (Transactions, Insights, Accounts, Settings)
                            navController.navigate(route) {
                                popUpTo(startDestId) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    }
                )
            }
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(padding)
        ) {
            NavHost(
                navController = navController,
                startDestination = startDestination,
                enterTransition = { EnterTransition.None },
                exitTransition = { ExitTransition.None },
                popEnterTransition = { EnterTransition.None },
                popExitTransition = { ExitTransition.None }
            ) {
                // 1. Welcome Screen
                composable(Screen.Welcome.route) {
                    WelcomeScreen(
                        viewModel = viewModel,
                        onGetStarted = {
                            navController.navigate(Screen.Onboarding.route)
                        },
                        onExploreDemo = {
                            viewModel.seedDemoData {
                                navController.navigate(Screen.Dashboard.route) {
                                    popUpTo(Screen.Welcome.route) { inclusive = true }
                                }
                            }
                        },
                        onSkipForNow = {
                            viewModel.completeOnboarding("")
                            navController.navigate(Screen.Dashboard.route) {
                                popUpTo(Screen.Welcome.route) { inclusive = true }
                            }
                        }
                    )
                }

                // 1b. Progressive Setup / Onboarding Flow
                composable(Screen.Onboarding.route) {
                    OnboardingScreen(
                        viewModel = viewModel,
                        onLaunchGoogleSignIn = {
                            onLaunchGoogleSignIn(false)
                        },
                        onFinishOnboarding = {
                            navController.navigate(Screen.Dashboard.route) {
                                popUpTo(Screen.Welcome.route) { inclusive = true }
                            }
                        }
                    )
                }

                // 1b. Device Protection Setup
                composable(Screen.EnableDeviceProtection.route) {
                    EnableDeviceProtectionScreen(
                        viewModel = viewModel,
                        onContinue = {
                            navController.navigate(Screen.Dashboard.route) {
                                popUpTo(Screen.Welcome.route) { inclusive = true }
                            }
                        }
                    )
                }

                // 2. Dashboard
                composable(Screen.Dashboard.route) {
                    DashboardScreen(
                        viewModel = viewModel,
                        onNavigate = { route -> navController.navigate(route) }
                    )
                }

                // 3. My Cards
                composable(Screen.MyCards.route) {
                    MyCardsScreen(
                        viewModel = viewModel,
                        onNavigate = { route -> navController.navigate(route) }
                    )
                }

                // 4. Add Card
                composable(Screen.AddCard.route) {
                    AddEditCardScreen(
                        cardId = null,
                        viewModel = viewModel,
                        onNavigateUp = { navController.navigateUp() }
                    )
                }

                // 5. Edit Card
                composable(
                    route = Screen.EditCard.route,
                    arguments = listOf(navArgument("cardId") { type = NavType.StringType })
                ) { backStackEntry ->
                    val cardId = backStackEntry.arguments?.getString("cardId")
                    AddEditCardScreen(
                        cardId = cardId,
                        viewModel = viewModel,
                        onNavigateUp = { navController.navigateUp() }
                    )
                }

                // 6. Card Details
                composable(
                    route = Screen.CardDetails.route,
                    arguments = listOf(navArgument("cardId") { type = NavType.StringType })
                ) { backStackEntry ->
                    val cardId = backStackEntry.arguments?.getString("cardId") ?: ""
                    CardDetailsScreen(
                        cardId = cardId,
                        viewModel = viewModel,
                        onNavigate = { route -> navController.navigate(route) },
                        onNavigateUp = { navController.navigateUp() }
                    )
                }

                // 7. Billing Cycle Details
                composable(
                    route = Screen.BillingCycleDetails.route,
                    arguments = listOf(navArgument("cardId") { type = NavType.StringType })
                ) { backStackEntry ->
                    val cardId = backStackEntry.arguments?.getString("cardId") ?: ""
                    BillingCycleDetailsScreen(
                        cardId = cardId,
                        viewModel = viewModel,
                        onNavigateUp = { navController.navigateUp() }
                    )
                }

                // 8. Statement List
                composable(
                    route = Screen.StatementList.route,
                    arguments = listOf(
                        navArgument("cardId") {
                            type = NavType.StringType
                            nullable = true
                            defaultValue = null
                        },
                        navArgument("filter") {
                            type = NavType.StringType
                            nullable = true
                            defaultValue = null
                        }
                    )
                ) { backStackEntry ->
                    val cardId = backStackEntry.arguments?.getString("cardId")
                    val filter = backStackEntry.arguments?.getString("filter")
                    StatementListScreen(
                        filterCardId = cardId,
                        initialFilter = filter,
                        viewModel = viewModel,
                        onNavigate = { route -> navController.navigate(route) },
                        onNavigateUp = { navController.navigateUp() }
                    )
                }

                // 9. Statement Details
                composable(
                    route = Screen.StatementDetails.route,
                    arguments = listOf(navArgument("statementId") { type = NavType.StringType })
                ) { backStackEntry ->
                    val statementId = backStackEntry.arguments?.getString("statementId") ?: ""
                    StatementDetailsScreen(
                        statementId = statementId,
                        viewModel = viewModel,
                        onNavigate = { route -> navController.navigate(route) },
                        onNavigateUp = { navController.navigateUp() }
                    )
                }

                // 10. Add Transaction
                composable(
                    route = Screen.AddTransaction.route,
                    arguments = listOf(navArgument("cardId") {
                        type = NavType.StringType
                        nullable = true
                        defaultValue = null
                    })
                ) { backStackEntry ->
                    val cardId = backStackEntry.arguments?.getString("cardId")
                    AddEditTransactionScreen(
                        transactionId = null,
                        preselectedCardId = cardId,
                        viewModel = viewModel,
                        onNavigateUp = { navController.navigateUp() },
                        onNavigateToPayment = { cId ->
                            navController.navigate(Screen.AddPayment.createRoute(cId)) {
                                popUpTo(Screen.AddTransaction.route) { inclusive = true }
                            }
                        }
                    )
                }

                // 11. Edit Transaction
                composable(
                    route = Screen.EditTransaction.route,
                    arguments = listOf(navArgument("transactionId") { type = NavType.StringType })
                ) { backStackEntry ->
                    val txId = backStackEntry.arguments?.getString("transactionId")
                    AddEditTransactionScreen(
                        transactionId = txId,
                        preselectedCardId = null,
                        viewModel = viewModel,
                        onNavigateUp = { navController.navigateUp() }
                    )
                }

                // 12. Transaction History
                composable(
                    route = Screen.TransactionHistory.route,
                    arguments = listOf(navArgument("cardId") {
                        type = NavType.StringType
                        nullable = true
                        defaultValue = null
                    })
                ) { backStackEntry ->
                    val cardId = backStackEntry.arguments?.getString("cardId")
                    TransactionHistoryScreen(
                        filterCardId = cardId,
                        viewModel = viewModel,
                        onNavigate = { route -> navController.navigate(route) },
                        onNavigateUp = if (cardId != null && navController.previousBackStackEntry != null) { { navController.navigateUp() } } else null
                    )
                }

                // 13. Transaction Details
                composable(
                    route = Screen.TransactionDetails.route,
                    arguments = listOf(navArgument("transactionId") { type = NavType.StringType })
                ) { backStackEntry ->
                    val txId = backStackEntry.arguments?.getString("transactionId") ?: ""
                    TransactionDetailsScreen(
                        transactionId = txId,
                        viewModel = viewModel,
                        onNavigate = { route -> navController.navigate(route) },
                        onNavigateUp = { navController.navigateUp() }
                    )
                }

                // 14. Receipt Viewer
                composable(
                    route = Screen.ReceiptViewer.route,
                    arguments = listOf(navArgument("imagePath") {
                        type = NavType.StringType
                        defaultValue = ""
                    })
                ) { backStackEntry ->
                    val path = backStackEntry.arguments?.getString("imagePath") ?: ""
                    ReceiptPhotoViewerScreen(
                        imagePath = path,
                        onNavigateUp = { navController.navigateUp() }
                    )
                }

                // 15. Payments
                composable(
                    route = Screen.Payments.route,
                    arguments = listOf(navArgument("cardId") {
                        type = NavType.StringType
                        nullable = true
                        defaultValue = null
                    })
                ) { backStackEntry ->
                    val cardId = backStackEntry.arguments?.getString("cardId")
                    PaymentsScreen(
                        filterCardId = cardId,
                        viewModel = viewModel,
                        onNavigate = { route -> navController.navigate(route) },
                        onNavigateUp = if (cardId != null && navController.previousBackStackEntry != null) { { navController.navigateUp() } } else null
                    )
                }

                // 16. Add Payment
                composable(
                    route = Screen.AddPayment.route,
                    arguments = listOf(
                        navArgument("cardId") {
                            type = NavType.StringType
                            nullable = true
                            defaultValue = null
                        },
                        navArgument("statementId") {
                            type = NavType.StringType
                            nullable = true
                            defaultValue = null
                        }
                    )
                ) { backStackEntry ->
                    val cardId = backStackEntry.arguments?.getString("cardId")
                    val stmtId = backStackEntry.arguments?.getString("statementId")
                    AddPaymentScreen(
                        preselectedCardId = cardId,
                        preselectedStatementId = stmtId,
                        viewModel = viewModel,
                        onNavigateUp = { navController.navigateUp() }
                    )
                }

                // 17. Payment Details
                composable(
                    route = Screen.PaymentDetails.route,
                    arguments = listOf(navArgument("paymentId") { type = NavType.StringType })
                ) { backStackEntry ->
                    val paymentId = backStackEntry.arguments?.getString("paymentId") ?: ""
                    PaymentDetailsScreen(
                        paymentId = paymentId,
                        viewModel = viewModel,
                        onNavigate = { route -> navController.navigate(route) },
                        onNavigateUp = { navController.navigateUp() }
                    )
                }

                // 17b. Edit Payment
                composable(
                    route = Screen.EditPayment.route,
                    arguments = listOf(navArgument("paymentId") { type = NavType.StringType })
                ) { backStackEntry ->
                    val paymentId = backStackEntry.arguments?.getString("paymentId")
                    AddPaymentScreen(
                        paymentId = paymentId,
                        preselectedCardId = null,
                        preselectedStatementId = null,
                        viewModel = viewModel,
                        onNavigateUp = { navController.navigateUp() }
                    )
                }

                // 18. Statement Settlement
                composable(
                    route = Screen.StatementSettlement.route,
                    arguments = listOf(navArgument("statementId") { type = NavType.StringType })
                ) { backStackEntry ->
                    val stmtId = backStackEntry.arguments?.getString("statementId") ?: ""
                    StatementSettlementScreen(
                        statementId = stmtId,
                        viewModel = viewModel,
                        onNavigateUp = { navController.navigateUp() }
                    )
                }

                // 19. Reminders & Centralized Notifications Center
                composable(Screen.NotificationsCenter.route) {
                    com.creditcardmanager.app.ui.screens.notifications.NotificationsCenterScreen(
                        viewModel = viewModel,
                        onNavigate = { route -> navController.navigate(route) },
                        onNavigateUp = { navController.navigateUp() }
                    )
                }

                composable(Screen.Reminders.route) {
                    RemindersScreen(
                        viewModel = viewModel,
                        onNavigate = { route -> navController.navigate(route) },
                        onNavigateUp = { navController.navigateUp() }
                    )
                }

                // 20. Reminder Settings
                composable(Screen.ReminderSettings.route) {
                    ReminderSettingsScreen(
                        viewModel = viewModel,
                        onNavigate = { route -> navController.navigate(route) },
                        onNavigateUp = { navController.navigateUp() }
                    )
                }

                // 21. Fee Waiver Tracker
                composable(
                    route = Screen.AnnualFeeWaiver.route,
                    arguments = listOf(navArgument("cardId") {
                        type = NavType.StringType
                        nullable = true
                        defaultValue = null
                    })
                ) { backStackEntry ->
                    val cardId = backStackEntry.arguments?.getString("cardId")
                    AnnualFeeWaiverScreen(
                        filterCardId = cardId,
                        viewModel = viewModel,
                        onNavigate = { route -> navController.navigate(route) },
                        onNavigateUp = { navController.navigateUp() }
                    )
                }

                // 22. Credit Limit Monitor
                composable(Screen.CreditLimitMonitor.route) {
                    CreditLimitMonitorScreen(
                        viewModel = viewModel,
                        onNavigate = { route -> navController.navigate(route) },
                        onNavigateUp = { navController.navigateUp() }
                    )
                }

                // 23. Interest Rate Comparison
                composable(Screen.InterestRateCompare.route) {
                    InterestRateCompareScreen(
                        viewModel = viewModel,
                        onNavigate = { route -> navController.navigate(route) },
                        onNavigateUp = { navController.navigateUp() }
                    )
                }

                // 24. Interest-Free Period Sorting
                composable(Screen.InterestFreeSort.route) {
                    InterestFreeSortScreen(
                        viewModel = viewModel,
                        onNavigate = { route -> navController.navigate(route) },
                        onNavigateUp = { navController.navigateUp() }
                    )
                }

                // 25. Reconciliation List
                composable(
                    route = Screen.ReconciliationList.route,
                    arguments = listOf(navArgument("cardId") {
                        type = NavType.StringType
                        nullable = true
                        defaultValue = null
                    })
                ) { backStackEntry ->
                    val cardId = backStackEntry.arguments?.getString("cardId")
                    ReconciliationListScreen(
                        filterCardId = cardId,
                        viewModel = viewModel,
                        onNavigate = { route -> navController.navigate(route) },
                        onNavigateUp = { navController.navigateUp() }
                    )
                }

                // 26. Reconciliation Details
                composable(
                    route = Screen.ReconciliationDetails.route,
                    arguments = listOf(navArgument("reconciliationId") { type = NavType.StringType })
                ) { backStackEntry ->
                    val recId = backStackEntry.arguments?.getString("reconciliationId") ?: ""
                    ReconciliationDetailsScreen(
                        reconciliationId = recId,
                        viewModel = viewModel,
                        onNavigateUp = { navController.navigateUp() }
                    )
                }

                // 27. Categories
                composable(Screen.Categories.route) {
                    CategoriesScreen(
                        viewModel = viewModel,
                        onNavigate = { route -> navController.navigate(route) },
                        onNavigateUp = { navController.navigateUp() }
                    )
                }

                // 28. Add/Edit Category
                composable(
                    route = Screen.AddEditCategory.route,
                    arguments = listOf(navArgument("categoryId") {
                        type = NavType.StringType
                        nullable = true
                        defaultValue = null
                    })
                ) { backStackEntry ->
                    val catId = backStackEntry.arguments?.getString("categoryId")
                    AddEditCategoryScreen(
                        categoryId = catId,
                        viewModel = viewModel,
                        onNavigateUp = { navController.navigateUp() }
                    )
                }

                // 29. Recurring Transactions
                composable(Screen.RecurringTransactions.route) {
                    RecurringTransactionsScreen(
                        viewModel = viewModel,
                        onNavigate = { route -> navController.navigate(route) },
                        onNavigateUp = { navController.navigateUp() }
                    )
                }

                // 30. Recurring Transaction Details
                composable(
                    route = Screen.RecurringTransactionDetails.route,
                    arguments = listOf(navArgument("recurringId") { type = NavType.StringType })
                ) { backStackEntry ->
                    val recId = backStackEntry.arguments?.getString("recurringId") ?: ""
                    RecurringTransactionDetailsScreen(
                        recurringId = recId,
                        viewModel = viewModel,
                        onNavigateUp = { navController.navigateUp() }
                    )
                }

                // 31. SMS-Assisted Entry
                composable(Screen.SmsAssistedEntry.route) {
                    SmsAssistedEntryScreen(
                        viewModel = viewModel,
                        onNavigateUp = { navController.navigateUp() }
                    )
                }

                // 32. Import Data
                composable(Screen.ImportData.route) {
                    ImportDataScreen(
                        viewModel = viewModel,
                        onNavigateUp = { navController.navigateUp() }
                    )
                }

                // 33. Export Data
                composable(Screen.ExportData.route) {
                    ExportDataScreen(
                        viewModel = viewModel,
                        onNavigateUp = { navController.navigateUp() }
                    )
                }

                // 34. Backup
                composable(Screen.Backup.route) {
                    BackupScreen(
                        viewModel = viewModel,
                        onNavigateUp = { navController.navigateUp() }
                    )
                }

                // 35. Restore
                composable(Screen.Restore.route) {
                    RestoreScreen(
                        viewModel = viewModel,
                        onNavigateUp = { navController.navigateUp() }
                    )
                }

                // 36. Reports
                composable(Screen.Reports.route) {
                    ReportsScreen(
                        viewModel = viewModel,
                        onNavigate = { route -> navController.navigate(route) },
                        onNavigateUp = null
                    )
                }

                // 37. Settings
                composable(Screen.Settings.route) {
                    SettingsScreen(
                        viewModel = viewModel,
                        onLaunchGoogleSignIn = onLaunchGoogleSignIn,
                        onNavigate = { route -> navController.navigate(route) }
                    )
                }

                // 38. Appearance Settings
                composable(Screen.AppearanceSettings.route) {
                    AppearanceSettingsScreen(
                        viewModel = viewModel,
                        onNavigateUp = { navController.navigateUp() }
                    )
                }

                // 39. Currency Settings
                composable(Screen.CurrencySettings.route) {
                    CurrencySettingsScreen(
                        viewModel = viewModel,
                        onNavigateUp = { navController.navigateUp() }
                    )
                }

                // 40. Security Settings
                composable(Screen.SecuritySettings.route) {
                    SecuritySettingsScreen(
                        viewModel = viewModel,
                        onNavigate = { route -> navController.navigate(route) },
                        onNavigateUp = { navController.navigateUp() }
                    )
                }


                // 42. Privacy & Data Reset
                composable(Screen.PrivacyDataManagement.route) {
                    PrivacyDataManagementScreen(
                        viewModel = viewModel,
                        onNavigateUp = { navController.navigateUp() },
                        onNavigateToTrash = { navController.navigate(Screen.Trash.route) },
                        onNavigateToBackup = { navController.navigate(Screen.Backup.route) },
                        onNavigateToRestore = { navController.navigate(Screen.Restore.route) },
                        onNavigateToImport = { navController.navigate(Screen.ImportData.route) },
                        onNavigateToStatements = { navController.navigate(Screen.StatementList.createRoute(null)) },
                        onNavigateToMaintenance = { navController.navigate(Screen.MaintenanceReconciliationSettings.route) }
                    )
                }

                // 43. Help Guide
                composable(Screen.HelpGuide.route) {
                    HelpGuideScreen(
                        onNavigateUp = { navController.navigateUp() }
                    )
                }

                // 44. About
                composable(Screen.About.route) {
                    AboutScreen(
                        onNavigateUp = { navController.navigateUp() }
                    )
                }

                // 44B. Profile Screen
                composable(Screen.Profile.route) {
                    com.creditcardmanager.app.ui.screens.account.ProfileScreen(
                        viewModel = viewModel,
                        onLaunchGoogleSignIn = { onLaunchGoogleSignIn(false) },
                        onNavigate = { route -> navController.navigate(route) },
                        onNavigateUp = { navController.navigateUp() }
                    )
                }

                // 45. Google Account & Cloud Sync (Consolidated into unified ProfileScreen)
                composable(Screen.GoogleAccount.route) {
                    com.creditcardmanager.app.ui.screens.account.ProfileScreen(
                        viewModel = viewModel,
                        onLaunchGoogleSignIn = { onLaunchGoogleSignIn(false) },
                        onNavigate = { route -> navController.navigate(route) },
                        onNavigateUp = { navController.navigateUp() }
                    )
                }

                // 45B. Gmail Connection & Sync for Automations
                composable(Screen.GmailSync.route) {
                    com.creditcardmanager.app.ui.screens.settings.GmailSyncScreen(
                        viewModel = viewModel,
                        onLaunchGoogleSignIn = { includeGmail -> onLaunchGoogleSignIn(includeGmail) },
                        onNavigate = { route -> navController.navigate(route) },
                        onNavigateUp = { navController.navigateUp() }
                    )
                }

                // 45C. Auto-track Transactions Dedicated Screen
                composable(Screen.AutoTrackTransactions.route) {
                    com.creditcardmanager.app.ui.screens.settings.AutoTrackTransactionsScreen(
                        viewModel = viewModel,
                        onNavigateUp = { navController.navigateUp() }
                    )
                }

                // 45D. Background Reliability Dedicated Screen
                composable(Screen.BackgroundReliability.route) {
                    com.creditcardmanager.app.ui.screens.settings.BackgroundReliabilityScreen(
                        viewModel = viewModel,
                        onNavigateUp = { navController.navigateUp() }
                    )
                }

                // 46. Unified Financial Inbox (Automated Detection, Review & Reconciliation Hub)
                composable(
                    route = Screen.UnifiedInbox.route,
                    arguments = listOf(
                        androidx.navigation.navArgument("category") {
                            type = androidx.navigation.NavType.StringType
                            nullable = true
                            defaultValue = null
                        },
                        androidx.navigation.navArgument("status") {
                            type = androidx.navigation.NavType.StringType
                            nullable = true
                            defaultValue = null
                        },
                        androidx.navigation.navArgument("recommendationId") {
                            type = androidx.navigation.NavType.StringType
                            nullable = true
                            defaultValue = null
                        }
                    )
                ) { backStackEntry ->
                    val cat = backStackEntry.arguments?.getString("category")
                    val status = backStackEntry.arguments?.getString("status")
                    val recId = backStackEntry.arguments?.getString("recommendationId")
                    com.creditcardmanager.app.ui.screens.inbox.UnifiedInboxScreen(
                        viewModel = viewModel,
                        initialCategory = cat,
                        initialStatus = status,
                        highlightRecommendationId = recId,
                        onNavigateToPermissions = { navController.navigate(Screen.AutoTrackTransactions.route) },
                        onNavigateToAddCard = { _, _ -> navController.navigate(Screen.AddCard.route) },
                        onNavigateUp = { navController.navigateUp() }
                    )
                }

                composable("inbox") {
                    com.creditcardmanager.app.ui.screens.inbox.UnifiedInboxScreen(
                        viewModel = viewModel,
                        onNavigateToPermissions = { navController.navigate(Screen.AutoTrackTransactions.route) },
                        onNavigateToAddCard = { _, _ -> navController.navigate(Screen.AddCard.route) },
                        onNavigateUp = { navController.navigateUp() }
                    )
                }

                // 46B. Consolidated Previous Detection Routes (Redirected to Unified Inbox)
                composable(
                    route = Screen.DetectedTransactionsReview.route,
                    arguments = listOf(
                        androidx.navigation.navArgument("recommendationId") {
                            type = androidx.navigation.NavType.StringType
                            nullable = true
                            defaultValue = null
                        }
                    )
                ) { backStackEntry ->
                    val recId = backStackEntry.arguments?.getString("recommendationId")
                    com.creditcardmanager.app.ui.screens.inbox.UnifiedInboxScreen(
                        viewModel = viewModel,
                        initialCategory = "TRANSACTIONS",
                        highlightRecommendationId = recId,
                        onNavigateToPermissions = { navController.navigate(Screen.AutoTrackTransactions.route) },
                        onNavigateToAddCard = { _, _ -> navController.navigate(Screen.AddCard.route) },
                        onNavigateUp = { navController.navigateUp() }
                    )
                }

                composable("detected_transactions_review") {
                    com.creditcardmanager.app.ui.screens.inbox.UnifiedInboxScreen(
                        viewModel = viewModel,
                        initialCategory = "TRANSACTIONS",
                        highlightRecommendationId = null,
                        onNavigateToPermissions = { navController.navigate(Screen.AutoTrackTransactions.route) },
                        onNavigateToAddCard = { _, _ -> navController.navigate(Screen.AddCard.route) },
                        onNavigateUp = { navController.navigateUp() }
                    )
                }

                composable(Screen.DetectedStatementsReview.route) {
                    com.creditcardmanager.app.ui.screens.inbox.UnifiedInboxScreen(
                        viewModel = viewModel,
                        initialCategory = "CREDIT_CARDS",
                        onNavigateToPermissions = { navController.navigate(Screen.AutoTrackTransactions.route) },
                        onNavigateToAddCard = { _, _ -> navController.navigate(Screen.AddCard.route) },
                        onNavigateUp = { navController.navigateUp() }
                    )
                }

                composable(Screen.DetectedAccountsReview.route) {
                    FinancialAccountDetectionScreen(
                        viewModel = viewModel,
                        onBack = { navController.navigateUp() }
                    )
                }

                // 48. EMI List
                composable(
                    route = Screen.EmiList.route,
                    arguments = listOf(
                        androidx.navigation.navArgument("cardId") {
                            type = androidx.navigation.NavType.StringType
                            nullable = true
                            defaultValue = null
                        }
                    )
                ) { backStackEntry ->
                    val cardId = backStackEntry.arguments?.getString("cardId")
                    com.creditcardmanager.app.ui.screens.emi.EmiListScreen(
                        viewModel = viewModel,
                        cardIdFilter = cardId,
                        onNavigate = { route -> navController.navigate(route) },
                        onNavigateUp = { navController.navigateUp() }
                    )
                }

                // 50. Add/Edit EMI
                composable(
                    route = Screen.AddEditEmi.route,
                    arguments = listOf(
                        androidx.navigation.navArgument("cardId") {
                            type = androidx.navigation.NavType.StringType
                            nullable = true
                            defaultValue = null
                        },
                        androidx.navigation.navArgument("transactionId") {
                            type = androidx.navigation.NavType.StringType
                            nullable = true
                            defaultValue = null
                        },
                        androidx.navigation.navArgument("emiId") {
                            type = androidx.navigation.NavType.StringType
                            nullable = true
                            defaultValue = null
                        }
                    )
                ) { backStackEntry ->
                    val cardId = backStackEntry.arguments?.getString("cardId")
                    val transactionId = backStackEntry.arguments?.getString("transactionId")
                    val emiId = backStackEntry.arguments?.getString("emiId")
                    com.creditcardmanager.app.ui.screens.emi.AddEditEmiScreen(
                        viewModel = viewModel,
                        cardId = cardId,
                        transactionId = transactionId,
                        emiId = emiId,
                        onNavigateUp = { navController.navigateUp() }
                    )
                }

                // 51. EMI Details
                composable(
                    route = Screen.EmiDetails.route,
                    arguments = listOf(
                        androidx.navigation.navArgument("emiId") {
                            type = androidx.navigation.NavType.StringType
                        }
                    )
                ) { backStackEntry ->
                    val emiId = backStackEntry.arguments?.getString("emiId") ?: ""
                    com.creditcardmanager.app.ui.screens.emi.EmiDetailsScreen(
                        viewModel = viewModel,
                        emiId = emiId,
                        onNavigate = { route -> navController.navigate(route) },
                        onNavigateUp = { navController.navigateUp() }
                    )
                }

                // 52. General & Appearance Settings
                composable(Screen.GeneralAppearanceSettings.route) {
                    GeneralAppearanceSettingsScreen(
                        viewModel = viewModel,
                        onNavigate = { route -> navController.navigate(route) },
                        onNavigateUp = { navController.navigateUp() }
                    )
                }

                // 53. Credit Cards & Billing Settings
                composable(Screen.CreditCardsBillingSettings.route) {
                    CreditCardSettingsScreen(
                        viewModel = viewModel,
                        onNavigate = { route -> navController.navigate(route) },
                        onNavigateUp = { navController.navigateUp() }
                    )
                }

                // 54. Automation & Integrations Settings
                composable(Screen.AutomationSettings.route) {
                    AutomationSettingsScreen(
                        viewModel = viewModel,
                        onNavigate = { route -> navController.navigate(route) },
                        onNavigateUp = { navController.navigateUp() }
                    )
                }

                // 55. Categories & Rules Settings
                composable(Screen.CategoriesRulesSettings.route) {
                    CategoriesRulesSettingsScreen(
                        viewModel = viewModel,
                        onNavigate = { route -> navController.navigate(route) },
                        onNavigateUp = { navController.navigateUp() }
                    )
                }

                // 56. Notification & Reminder Settings
                composable(Screen.NotificationSettings.route) {
                    NotificationSettingsScreen(
                        viewModel = viewModel,
                        onNavigate = { route -> navController.navigate(route) },
                        onNavigateUp = { navController.navigateUp() }
                    )
                }

                // 57. Privacy & Security Settings
                composable(Screen.PrivacySecuritySettings.route) {
                    PrivacySecuritySettingsScreen(
                        viewModel = viewModel,
                        onNavigate = { route -> navController.navigate(route) },
                        onNavigateUp = { navController.navigateUp() }
                    )
                }

                // 58. Data Management
                composable(Screen.DataManagement.route) {
                    DataManagementScreen(
                        viewModel = viewModel,
                        onNavigateBack = { navController.navigateUp() },
                        onNavigateToTrash = { navController.navigate(Screen.Trash.route) },
                        onNavigateToBackup = { navController.navigate(Screen.Backup.route) },
                        onNavigateToRestore = { navController.navigate(Screen.Restore.route) },
                        onNavigateToImport = { navController.navigate(Screen.ImportData.route) },
                        onNavigateToStatements = { navController.navigate(Screen.StatementList.createRoute(null)) },
                        onNavigateToMaintenance = { navController.navigate(Screen.MaintenanceReconciliationSettings.route) },
                        onNavigateToCloudSync = { navController.navigate(Screen.Profile.route) },
                        onResetComplete = {
                            navController.navigate(Screen.Welcome.route) {
                                popUpTo(0) { inclusive = true }
                            }
                        }
                    )
                }

                // 59. Maintenance & Reconciliation
                composable(Screen.MaintenanceReconciliationSettings.route) {
                    MaintenanceReconciliationSettingsScreen(
                        viewModel = viewModel,
                        onNavigateBack = { navController.navigateUp() }
                    )
                }

                // 60. Trash / Recycle Bin
                composable(Screen.Trash.route) {
                    TrashScreen(
                        viewModel = viewModel,
                        onNavigateBack = { navController.navigateUp() }
                    )
                }

                // 61. Personal Finance Hub
                composable(Screen.PersonalFinanceHub.route) {
                    PersonalFinanceHubScreen(
                        viewModel = viewModel,
                        onNavigate = { route -> navController.navigate(route) },
                        onBack = { navController.navigateUp() }
                    )
                }

                // 62. Add / Edit Financial Record
                composable(
                    route = Screen.AddEditFinancialRecord.route,
                    arguments = listOf(
                        navArgument("recordId") {
                            type = NavType.StringType
                            nullable = true
                            defaultValue = null
                        },
                        navArgument("initialCategory") {
                            type = NavType.StringType
                            nullable = true
                            defaultValue = null
                        }
                    )
                ) { backStackEntry ->
                    val recordId = backStackEntry.arguments?.getString("recordId")?.takeIf { it.isNotBlank() }
                    val initialCategory = backStackEntry.arguments?.getString("initialCategory")?.takeIf { it.isNotBlank() }
                    AddEditFinancialRecordScreen(
                        viewModel = viewModel,
                        recordId = recordId,
                        initialCategory = initialCategory,
                        onBack = { navController.navigateUp() }
                    )
                }

                // 63. Financial Details Landing Page
                composable(Screen.FinancialDetails.route) {
                    FinancialDetailsScreen(
                        viewModel = viewModel,
                        onNavigate = { route -> navController.navigate(route) },
                        onBack = { navController.navigateUp() }
                    )
                }

                // 64. Dedicated Category Modules
                composable(Screen.BankAccounts.route) {
                    BankAccountsScreen(
                        viewModel = viewModel,
                        onNavigate = { route -> navController.navigate(route) },
                        onBack = { navController.navigateUp() }
                    )
                }

                composable(
                    route = Screen.BankAccountDetails.route,
                    arguments = listOf(
                        navArgument("recordId") { type = NavType.StringType }
                    )
                ) { backStackEntry ->
                    val recordId = backStackEntry.arguments?.getString("recordId") ?: ""
                    BankAccountDetailsScreen(
                        recordId = recordId,
                        viewModel = viewModel,
                        onNavigate = { route -> navController.navigate(route) },
                        onBack = { navController.navigateUp() }
                    )
                }

                composable(Screen.WalletsModule.route) {
                    WalletsScreen(
                        viewModel = viewModel,
                        onNavigate = { route -> navController.navigate(route) },
                        onBack = { navController.navigateUp() }
                    )
                }

                composable(Screen.DepositsSchemesModule.route) {
                    FixedDepositsGovtSchemesScreen(
                        viewModel = viewModel,
                        onNavigate = { route -> navController.navigate(route) },
                        onBack = { navController.navigateUp() }
                    )
                }

                composable(Screen.InvestmentsGoldModule.route) {
                    InvestmentsGoldScreen(
                        viewModel = viewModel,
                        onNavigate = { route -> navController.navigate(route) },
                        onBack = { navController.navigateUp() }
                    )
                }

                composable(Screen.OtherAssetsLiabilitiesModule.route) {
                    OtherAssetsLiabilitiesScreen(
                        viewModel = viewModel,
                        onNavigate = { route -> navController.navigate(route) },
                        onBack = { navController.navigateUp() }
                    )
                }

                // 64b. Financial Accounts List (Backward compatible category routing to dedicated screens)
                composable(
                    route = Screen.FinancialAccounts.route,
                    arguments = listOf(
                        navArgument("category") {
                            type = NavType.StringType
                            nullable = true
                            defaultValue = "BANK_ACCOUNT"
                        }
                    )
                ) { backStackEntry ->
                    val category = backStackEntry.arguments?.getString("category") ?: "BANK_ACCOUNT"
                    when (category) {
                        "WALLET" -> WalletsScreen(
                            viewModel = viewModel,
                            onNavigate = { route -> navController.navigate(route) },
                            onBack = { navController.navigateUp() }
                        )
                        "FIXED_DEPOSIT", "RECURRING_DEPOSIT", "PPF", "EPF", "NPS", "GOVT_SCHEME" -> FixedDepositsGovtSchemesScreen(
                            viewModel = viewModel,
                            onNavigate = { route -> navController.navigate(route) },
                            onBack = { navController.navigateUp() }
                        )
                        "MUTUAL_FUND", "STOCK_ETF", "GOLD", "SILVER" -> InvestmentsGoldScreen(
                            viewModel = viewModel,
                            onNavigate = { route -> navController.navigate(route) },
                            onBack = { navController.navigateUp() }
                        )
                        "LOAN", "INSURANCE", "PROPERTY", "VEHICLE", "OTHER" -> OtherAssetsLiabilitiesScreen(
                            viewModel = viewModel,
                            onNavigate = { route -> navController.navigate(route) },
                            onBack = { navController.navigateUp() }
                        )
                        else -> BankAccountsScreen(
                            viewModel = viewModel,
                            onNavigate = { route -> navController.navigate(route) },
                            onBack = { navController.navigateUp() }
                        )
                    }
                }

                // 65. Dedicated Financial Account Detection Hub
                composable(Screen.FinancialAccountDetection.route) {
                    FinancialAccountDetectionScreen(
                        viewModel = viewModel,
                        onNavigate = { route -> navController.navigate(route) },
                        onBack = { navController.navigateUp() }
                    )
                }

                // 66. Previously Removed Financial Items
                composable(Screen.PreviouslyRemovedFinancial.route) {
                    com.creditcardmanager.app.ui.screens.settings.TrashScreen(
                        viewModel = viewModel,
                        onNavigateBack = { navController.navigateUp() }
                    )
                }

                // 67. Financial Vault (Encrypted Document Locker & Reminders)
                composable(Screen.FinancialVault.route) {
                    FinancialVaultScreen(
                        viewModel = viewModel,
                        onNavigate = { route -> navController.navigate(route) },
                        onNavigateUp = { navController.navigateUp() }
                    )
                }

                // 68. Add / Edit Vault Document
                composable(
                    route = Screen.AddEditVaultDocument.route,
                    arguments = listOf(
                        navArgument("documentId") {
                            type = NavType.StringType
                            nullable = true
                            defaultValue = null
                        },
                        navArgument("cardId") {
                            type = NavType.StringType
                            nullable = true
                            defaultValue = null
                        },
                        navArgument("recordId") {
                            type = NavType.StringType
                            nullable = true
                            defaultValue = null
                        }
                    )
                ) { backStackEntry ->
                    val documentId = backStackEntry.arguments?.getString("documentId")?.takeIf { it.isNotBlank() }
                    val cardId = backStackEntry.arguments?.getString("cardId")?.takeIf { it.isNotBlank() }
                    val recordId = backStackEntry.arguments?.getString("recordId")?.takeIf { it.isNotBlank() }
                    AddEditVaultDocumentScreen(
                        documentId = documentId,
                        initialCardId = cardId,
                        initialRecordId = recordId,
                        viewModel = viewModel,
                        onNavigateUp = { navController.navigateUp() }
                    )
                }

                // 69. Partner Mode — Financial Legacy Recovery Settings
                composable(Screen.PartnerRecoverySettings.route) {
                    PartnerRecoverySettingsScreen(
                        viewModel = viewModel,
                        onNavigate = { route -> navController.navigate(route) },
                        onNavigateUp = { navController.navigateUp() }
                    )
                }

                // 70. Partner Mode — Legacy Recovery Preview
                composable(Screen.PartnerRecoveryPreview.route) {
                    PartnerRecoveryPreviewScreen(
                        viewModel = viewModel,
                        onNavigateUp = { navController.navigateUp() }
                    )
                }
            }
        }
    }
}
