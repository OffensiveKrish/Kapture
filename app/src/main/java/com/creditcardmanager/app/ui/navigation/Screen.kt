package com.creditcardmanager.app.ui.navigation

sealed class Screen(val route: String) {
    // 1. Welcome & Onboarding
    data object Welcome : Screen("welcome")
    data object Onboarding : Screen("onboarding")

    // 2. Dashboard
    data object Dashboard : Screen("dashboard")

    // 3-7. Credit Card Management
    data object MyCards : Screen("my_cards")
    data object AddCard : Screen("add_card")
    data object EditCard : Screen("edit_card/{cardId}") {
        fun createRoute(cardId: String) = "edit_card/$cardId"
    }
    data object CardDetails : Screen("card_details/{cardId}") {
        fun createRoute(cardId: String) = "card_details/$cardId"
    }
    data object BillingCycleDetails : Screen("billing_cycle/{cardId}") {
        fun createRoute(cardId: String) = "billing_cycle/$cardId"
    }

    // 8-9 & 18. Statements
    data object StatementList : Screen("statement_list?cardId={cardId}&filter={filter}") {
        fun createRoute(cardId: String? = null, filter: String? = null) = buildString {
            append("statement_list")
            val params = mutableListOf<String>()
            if (cardId != null) params.add("cardId=$cardId")
            if (filter != null) params.add("filter=$filter")
            if (params.isNotEmpty()) {
                append("?")
                append(params.joinToString("&"))
            }
        }
    }
    data object StatementDetails : Screen("statement_details/{statementId}") {
        fun createRoute(statementId: String) = "statement_details/$statementId"
    }
    data object StatementSettlement : Screen("settlement/{statementId}") {
        fun createRoute(statementId: String) = "settlement/$statementId"
    }

    // 10-14. Transactions & Receipt
    data object AddTransaction : Screen("add_transaction?cardId={cardId}") {
        fun createRoute(cardId: String? = null) = if (cardId != null) "add_transaction?cardId=$cardId" else "add_transaction"
    }
    data object EditTransaction : Screen("edit_transaction/{transactionId}") {
        fun createRoute(transactionId: String) = "edit_transaction/$transactionId"
    }
    data object TransactionHistory : Screen("transactions?cardId={cardId}") {
        fun createRoute(cardId: String? = null) = if (cardId != null) "transactions?cardId=$cardId" else "transactions"
    }
    data object TransactionDetails : Screen("transaction_details/{transactionId}") {
        fun createRoute(transactionId: String) = "transaction_details/$transactionId"
    }
    data object ReceiptViewer : Screen("receipt_viewer?imagePath={imagePath}") {
        fun createRoute(imagePath: String) = "receipt_viewer?imagePath=$imagePath"
    }

    // 15-17. Payments
    data object Payments : Screen("payments?cardId={cardId}") {
        fun createRoute(cardId: String? = null) = if (cardId != null) "payments?cardId=$cardId" else "payments"
    }
    data object AddPayment : Screen("add_payment?cardId={cardId}&statementId={statementId}") {
        fun createRoute(cardId: String? = null, statementId: String? = null) = buildString {
            append("add_payment?")
            if (cardId != null) append("cardId=$cardId&")
            if (statementId != null) append("statementId=$statementId")
        }
    }
    data object PaymentDetails : Screen("payment_details/{paymentId}") {
        fun createRoute(paymentId: String) = "payment_details/$paymentId"
    }
    data object EditPayment : Screen("edit_payment/{paymentId}") {
        fun createRoute(paymentId: String) = "edit_payment/$paymentId"
    }

    // 19-20. Reminders & Notifications Center
    data object NotificationsCenter : Screen("notifications_center")
    data object Reminders : Screen("reminders")
    data object ReminderSettings : Screen("reminder_settings")

    // 21-24. Intelligence
    data object AnnualFeeWaiver : Screen("fee_waiver?cardId={cardId}") {
        fun createRoute(cardId: String? = null) = if (cardId != null) "fee_waiver?cardId=$cardId" else "fee_waiver"
    }
    data object CreditLimitMonitor : Screen("credit_limit_monitor")
    data object InterestRateCompare : Screen("interest_rate_compare")
    data object InterestFreeSort : Screen("interest_free_sort")

    // 25-26. Reconciliation
    data object ReconciliationList : Screen("reconciliation?cardId={cardId}") {
        fun createRoute(cardId: String? = null) = if (cardId != null) "reconciliation?cardId=$cardId" else "reconciliation"
    }
    data object ReconciliationDetails : Screen("reconciliation_details/{reconciliationId}") {
        fun createRoute(reconciliationId: String) = "reconciliation_details/$reconciliationId"
    }

    // 27-28. Categories
    data object Categories : Screen("categories")
    data object AddEditCategory : Screen("add_edit_category?categoryId={categoryId}") {
        fun createRoute(categoryId: String? = null) = if (categoryId != null) "add_edit_category?categoryId=$categoryId" else "add_edit_category"
    }

    // 29-30. Recurring Transactions
    data object RecurringTransactions : Screen("recurring_transactions")
    data object RecurringTransactionDetails : Screen("recurring_details/{recurringId}") {
        fun createRoute(recurringId: String) = "recurring_details/$recurringId"
    }

    // 31. SMS Entry
    data object SmsAssistedEntry : Screen("sms_entry")

    // 32-35. Import / Export / Backup / Restore
    data object ImportData : Screen("import_data")
    data object ExportData : Screen("export_data")
    data object Backup : Screen("backup")
    data object Restore : Screen("restore")

    // 36. Reports
    data object Reports : Screen("reports")

    // 37-43. Settings & Guides
    data object Settings : Screen("settings")
    data object CurrencySettings : Screen("currency_settings")
    data object AppearanceSettings : Screen("appearance_settings")
    data object SecuritySettings : Screen("security_settings")
    data object PrivacyDataManagement : Screen("privacy_data_management")
    data object HelpGuide : Screen("help_guide")
    data object About : Screen("about")

    // Upgrade Screens: Google Account, Cloud Sync & Intelligent Detection
    data object Profile : Screen("profile")
    data object GoogleAccount : Screen("google_account")
    data object GmailSync : Screen("gmail_sync")
    data object AutoTrackTransactions : Screen("auto_track_transactions")
    data object BackgroundReliability : Screen("background_reliability")
    data object SyncStatus : Screen("sync_status")
    // Unified Financial Inbox (Automated Detection, Review & Reconciliation)
    data object UnifiedInbox : Screen("unified_inbox?category={category}&status={status}&recommendationId={recommendationId}") {
        fun createRoute(category: String? = null, status: String? = null, recommendationId: String? = null): String = buildString {
            append("unified_inbox")
            val params = mutableListOf<String>()
            if (!category.isNullOrBlank()) params.add("category=$category")
            if (!status.isNullOrBlank()) params.add("status=$status")
            if (!recommendationId.isNullOrBlank()) params.add("recommendationId=$recommendationId")
            if (params.isNotEmpty()) {
                append("?")
                append(params.joinToString("&"))
            }
        }
    }

    data object DetectedTransactionsReview : Screen("detected_transactions_review?recommendationId={recommendationId}") {
        fun createRoute(recommendationId: String? = null): String =
            if (!recommendationId.isNullOrBlank()) "detected_transactions_review?recommendationId=$recommendationId" else "detected_transactions_review"
    }
    data object DetectedStatementsReview : Screen("detected_statements_review")
    data object DetectedAccountsReview : Screen("detected_accounts_review")

    // EMI Tracking
    data object EmiList : Screen("emi_list?cardId={cardId}") {
        fun createRoute(cardId: String? = null) = if (cardId != null) "emi_list?cardId=$cardId" else "emi_list"
    }
    data object AddEditEmi : Screen("add_edit_emi?cardId={cardId}&transactionId={transactionId}&emiId={emiId}") {
        fun createRoute(cardId: String? = null, transactionId: String? = null, emiId: String? = null) = buildString {
            append("add_edit_emi?")
            if (cardId != null) append("cardId=$cardId&")
            if (transactionId != null) append("transactionId=$transactionId&")
            if (emiId != null) append("emiId=$emiId")
        }
    }
    data object EmiDetails : Screen("emi_details/{emiId}") {
        fun createRoute(emiId: String) = "emi_details/$emiId"
    }

    // Dedicated Settings & Hubs (SpendByMe-Inspired Architecture)
    data object GeneralAppearanceSettings : Screen("general_appearance_settings")
    data object CreditCardsBillingSettings : Screen("credit_card_settings")
    data object AutomationSettings : Screen("automation_settings")
    data object CategoriesRulesSettings : Screen("categories_rules_settings")
    data object NotificationSettings : Screen("notification_settings")
    data object PrivacySecuritySettings : Screen("privacy_security_settings")
    data object DataManagement : Screen("data_management")
    data object MaintenanceReconciliationSettings : Screen("maintenance_reconciliation_settings")
    data object Trash : Screen("trash")

    // Personal Finance Hub
    data object PersonalFinanceHub : Screen("personal_finance_hub")
    data object AddEditFinancialRecord : Screen("add_edit_financial_record?recordId={recordId}&initialCategory={initialCategory}") {
        fun createRoute(recordId: String? = null, initialCategory: String? = null): String {
            val rId = recordId ?: ""
            val cat = initialCategory ?: ""
            return "add_edit_financial_record?recordId=$rId&initialCategory=$cat"
        }
    }

    // Financial Details Dashboard & Management
    data object FinancialDetails : Screen("financial_details")
    data object FinancialAccounts : Screen("financial_accounts?category={category}") {
        fun createRoute(category: String? = null) = if (category != null) "financial_accounts?category=$category" else "financial_accounts"
    }
    data object BankAccounts : Screen("bank_accounts")
    data object BankAccountDetails : Screen("bank_account_details/{recordId}") {
        fun createRoute(recordId: String) = "bank_account_details/$recordId"
    }
    data object WalletsModule : Screen("wallets_module")
    data object DepositsSchemesModule : Screen("deposits_schemes_module")
    data object InvestmentsGoldModule : Screen("investments_gold_module")
    data object OtherAssetsLiabilitiesModule : Screen("other_assets_liabilities_module")
    data object FinancialAccountDetection : Screen("financial_account_detection")
    data object PreviouslyRemovedFinancial : Screen("previously_removed_financial")

    // Device Protection & App Lock
    data object EnableDeviceProtection : Screen("enable_device_protection")

    // Financial Vault & Legacy Recovery (Additional Features)
    data object FinancialVault : Screen("financial_vault")
    data object AddEditVaultDocument : Screen("add_edit_vault_document?documentId={documentId}&cardId={cardId}&recordId={recordId}") {
        fun createRoute(documentId: String? = null, cardId: String? = null, recordId: String? = null): String {
            val params = mutableListOf<String>()
            if (!documentId.isNullOrBlank()) params.add("documentId=$documentId")
            if (!cardId.isNullOrBlank()) params.add("cardId=$cardId")
            if (!recordId.isNullOrBlank()) params.add("recordId=$recordId")
            return if (params.isNotEmpty()) "add_edit_vault_document?${params.joinToString("&")}" else "add_edit_vault_document"
        }
    }
    data object PartnerRecoverySettings : Screen("partner_recovery_settings")
    data object PartnerRecoveryPreview : Screen("partner_recovery_preview")
}
