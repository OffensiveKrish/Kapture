package com.creditcardmanager.app.ui.screens.finance

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import com.creditcardmanager.app.domain.model.FinancialCategory
import com.creditcardmanager.app.ui.viewmodel.AppViewModel

/**
 * Dedicated category router for Financial Accounts Add/Edit.
 * Replaces generic forms completely by routing directly to the category-specific
 * dedicated screen:
 *  - Bank Accounts -> AddEditBankAccountScreen
 *  - Digital Wallets -> AddEditWalletScreen
 *  - Fixed Deposits & Govt Schemes -> AddEditDepositSchemeScreen
 *  - Investments & Gold -> AddEditInvestmentGoldScreen
 *  - Other Assets & Liabilities (Loans, Insurance, Property, Vehicles) -> AddEditOtherAssetLiabilityScreen
 */
@Composable
fun AddEditFinancialRecordScreen(
    viewModel: AppViewModel,
    recordId: String?,
    initialCategory: String?,
    onBack: () -> Unit
) {
    val records by viewModel.financialRecords.collectAsState()

    val existingRecord = remember(recordId, records) {
        records.firstOrNull { it.id == recordId }
    }

    val resolvedCategory = remember(initialCategory, existingRecord) {
        existingRecord?.category
            ?: initialCategory?.let { runCatching { FinancialCategory.valueOf(it) }.getOrNull() }
            ?: FinancialCategory.BANK_ACCOUNT
    }

    when (resolvedCategory) {
        FinancialCategory.BANK_ACCOUNT -> {
            AddEditBankAccountScreen(
                viewModel = viewModel,
                recordId = recordId,
                onBack = onBack
            )
        }
        FinancialCategory.WALLET -> {
            AddEditWalletScreen(
                viewModel = viewModel,
                recordId = recordId,
                onBack = onBack
            )
        }
        FinancialCategory.FIXED_DEPOSIT,
        FinancialCategory.RECURRING_DEPOSIT,
        FinancialCategory.PPF,
        FinancialCategory.EPF,
        FinancialCategory.NPS,
        FinancialCategory.GOVT_SCHEME -> {
            AddEditDepositSchemeScreen(
                viewModel = viewModel,
                recordId = recordId,
                initialCategory = resolvedCategory,
                onBack = onBack
            )
        }
        FinancialCategory.MUTUAL_FUND,
        FinancialCategory.STOCK_ETF,
        FinancialCategory.GOLD,
        FinancialCategory.SILVER -> {
            AddEditInvestmentGoldScreen(
                viewModel = viewModel,
                recordId = recordId,
                initialCategory = resolvedCategory,
                onBack = onBack
            )
        }
        FinancialCategory.LOAN,
        FinancialCategory.INSURANCE,
        FinancialCategory.PROPERTY,
        FinancialCategory.VEHICLE,
        FinancialCategory.OTHER -> {
            AddEditOtherAssetLiabilityScreen(
                viewModel = viewModel,
                recordId = recordId,
                initialCategory = resolvedCategory,
                onBack = onBack
            )
        }
        FinancialCategory.CREDIT_CARD -> {
            AddEditBankAccountScreen(
                viewModel = viewModel,
                recordId = recordId,
                onBack = onBack
            )
        }
    }
}
