<div align="center">

<img src="app/src/main/res/drawable-nodpi/app_logo.png" alt="Kapture Logo" width="112" height="112" />

# Kapture

**Your Cards. Your Control.**  
*100% Offline • Privacy-First • Zero Advertisements • Modern Material 3 UI*

[![Latest Release](https://img.shields.io/github/v/release/OffensiveKrish/Kapture?style=for-the-badge&color=7938F5)](https://github.com/OffensiveKrish/Kapture/releases)
[![License: GPL v3](https://img.shields.io/badge/License-GPLv3-blue.svg?style=for-the-badge)](LICENSE)
[![Website](https://img.shields.io/badge/Website-Live-16B89A?style=for-the-badge)](https://offensivekrish.github.io/Kapture/)
[![Security Policy](https://img.shields.io/badge/Security-Policy-success?style=for-the-badge)](SECURITY.md)
[![Android 8.0+](https://img.shields.io/badge/Android-8.0%2B%20(API%2026)-green.svg?style=for-the-badge)](https://developer.android.com)

</div>

---

> [!NOTE]
> **Free & Open Source Software (FOSS)** — Kapture is 100% open-source software distributed under the **GNU General Public License v3.0 (GPLv3)**. Visit the official product website at **[offensivekrish.github.io/Kapture](https://offensivekrish.github.io/Kapture/)**.

A comprehensive, production-quality Android application built with **Kotlin**, **Jetpack Compose**, and **Room SQLite**. It empowers users to manage multiple credit cards, bank accounts, digital wallets, deposits, and investments in one unified offline ledger, track billing cycles and cutoffs, estimate outstanding balances using exact minor currency math, detect transactions on-device via SMS parsing, audit statements through reconciliation mode, and create encrypted AES-256-GCM local backups.

---

## 📥 Download

Get the official, cryptographically signed Android build directly from our GitHub Releases:

| Package | Download Link | Description |
| :--- | :--- | :--- |
| **Production APK** | [**Download Kapture APK (v2.1.2)**](https://github.com/OffensiveKrish/Kapture/releases/latest/download/Kapture-v2.1.2-release.apk) | Signed release APK for Android 8.0+ (Recommended) |
| **Android App Bundle** | [**Download Kapture AAB (v2.1.2)**](https://github.com/OffensiveKrish/Kapture/releases/latest/download/app-release.aab) | Modular release App Bundle |
| **SHA-256 Checksums** | [**View Release Checksums**](https://github.com/OffensiveKrish/Kapture/releases/latest/download/SHA256SUMS.txt) | Cryptographic file integrity hashes |

All releases and version history can be found on the [GitHub Releases Page](https://github.com/OffensiveKrish/Kapture/releases).

---

## Key Principles

- **100% Offline Operation:** No online servers, external accounts, or cloud logins required.
- **Privacy First:** Zero bank credentials, CVVs, PINs, or OTPs requested or stored.
- **Zero Advertisements:** No ad banners, interstitials, trackers, or telemetry SDKs.
- **Deterministic Financial Ledger:** All calculations use integer minor units (paise/cents) to prevent floating-point rounding errors.
- **Local Due Date Reminders:** Scheduled on-device via Android `AlarmManager` and `NotificationManager` with lockscreen balance masking.
- **Data Portability:** Full encrypted AES-256 backups and bidirectional CSV import/export via the Android Storage Access Framework (SAF).

---

## Architecture & Technology Stack

The application is structured following Clean Architecture and MVVM principles:

- **Presentation Layer:** Jetpack Compose, Material 3, Navigation Compose, Custom Canvas components (interactive 3x3 pattern lock, ISO 7810 ID-1 credit card visualizer, utilization gauges).
- **Domain Layer:** Pure Kotlin models, deterministic calculation engines (`FinancialCalculationEngine`, `BillingCycleEngine`, `InterestFreeEngine`, `FeeWaiverEngine`, `ReconciliationEngine`, `CurrencyFormatter`).
- **Data Layer:** Room Database backed by SQLite, TypeConverters, relational DAOs, DataStore Preferences for settings, and Android Keystore cryptographic engines.
- **Security & Portability:** AES-256-GCM encryption with PBKDF2 key derivation for backups; salted SHA-256 pattern verification.

---

## Implemented Screens (Complete Inventory of 43 Screens)

1. **Welcome & Privacy Intro** (`welcome`): Explains core offline and privacy guarantees.
2. **Dashboard** (`dashboard`): Summary metrics, utilization gauge, active cards carousel, quick actions, overdue alerts, recent transactions.
3. **My Cards** (`my_cards`): Portfolio list with active/archived tabs and multi-criterion sorting.
4. **Add Credit Card** (`add_card`): Configures bank, nickname, network, limit, statement day, due date rule, APR, annual fee, waiver target.
5. **Edit Credit Card** (`edit_card/{cardId}`): Modifies existing card parameters.
6. **Credit Card Details** (`card_details/{cardId}`): Balance breakdown, available credit, billing highlights, waiver progress, and action hubs.
7. **Billing Cycle Details** (`billing_cycle/{cardId}`): Full date breakdown (closing, cutoff, due, next dates) and grace period formulas.
8. **Statement List** (`statement_list`): History of billed statements with settlement badges.
9. **Statement Details** (`statement_details/{statementId}`): Closing balance, min due, applied payments, remaining payable, and settlement triggers.
10. **Add Transaction** (`add_transaction`): Amount, merchant, card, category, transaction type, waiver exclusion flag.
11. **Edit Transaction** (`edit_transaction/{transactionId}`): Updates ledger entry details.
12. **Transaction History** (`transactions`): Searchable and filterable history by card, type, and merchant.
13. **Transaction Details** (`transaction_details/{transactionId}`): Comprehensive information and receipt preview links.
14. **Receipt Photo Viewer** (`receipt_viewer`): Displays receipt images from private app storage.
15. **Payments** (`payments`): History of bill payments with status filters (Completed, Pending, Failed).
16. **Add Payment** (`add_payment`): Records payments via UPI, Net Banking, Debit Card, or Cash.
17. **Payment Details** (`payment_details/{paymentId}`): Displays payment method, reference UTR, and status.
18. **Statement Settlement** (`settlement/{statementId}`): Verifies payment amounts, displays discrepancies, and marks cycles settled.
19. **Reminders** (`reminders`): Upcoming due date alerts and local notification dispatcher test button.
20. **Reminder Settings** (`reminder_settings`): Notification timing intervals and lockscreen balance privacy masking toggle.
21. **Annual Fee Waiver Tracker** (`fee_waiver`): Eligible spending progress, remaining targets, and countdown deadlines.
22. **Credit Limit Monitor** (`credit_limit_monitor`): Combined and per-card credit utilization progress bars with risk thresholds.
23. **Interest Rate Comparison** (`interest_rate_compare`): Compares cards by APR and monthly carrying cost on balances.
24. **Interest-Free Period Sorting** (`interest_free_sort`): Smart purchase advisor ranking cards by longest remaining grace period.
25. **Reconciliation Mode** (`reconciliation`): Audit sessions comparing physical bank statements against app transactions.
26. **Reconciliation Details** (`reconciliation_details/{reconciliationId}`): Interactive checklist to verify entries and calculate differences.
27. **Categories** (`categories`): Predefined and custom expense categories with custom colors.
28. **Add/Edit Category** (`add_edit_category`): Custom category creator with color palette.
29. **Recurring Transactions** (`recurring_transactions`): Manages planned subscription charges (Netflix, Prime, Gym).
30. **Recurring Details** (`recurring_details/{recurringId}`): Frequency, next scheduled charge, and pause/resume switches.
31. **SMS-Assisted Entry** (`sms_entry`): Offline parser for Indian bank alerts (HDFC, SBI, ICICI, Axis) with auto card suffix matching and duplicate detection.
32. **Import Data** (`import_data`): Storage Access Framework CSV file loader with preview table and offline ingestion.
33. **Export Data** (`export_data`): Exports transactions, cards, payments, and statements to CSV.
34. **Backup** (`backup`): Full database JSON backup with optional AES-256-GCM passphrase encryption.
35. **Restore** (`restore`): Recovers database from backup files with schema verification and merge/overwrite options.
36. **Reports & Insights** (`reports`): Net expenditure breakdown, spending by category, and largest transactions.
37. **Currency Settings** (`currency_settings`): Default INR (₹), international currencies, and custom symbol override.
38. **Appearance Settings** (`appearance_settings`): Dark Mode, Light Mode, and System Default theme options.
39. **Security Settings** (`security_settings`): Pattern lock configuration, biometric toggle, and security architecture summary.
40. **Pattern Lock Setup** (`pattern_setup`): 2-step setup with interactive 3x3 touch canvas and salted SHA-256 hashing.
41. **Privacy & Data Reset** (`privacy_data_management`): Security documentation and nuclear application data erase.
42. **Financial Calculation Guide** (`help_guide`): Mathematical formulas for balance, utilization, grace period, and waivers.
43. **About Application** (`about`): Dynamic version & build badge, live GitHub release update checker, zero-tracker guarantee, and GNU GPLv3 license links.

---

## Building and Running

### Prerequisites
- JDK 17 (Microsoft OpenJDK 17 included in `.tools/jdk-17`)
- Android SDK 34 (included in `.tools/android-sdk`)

### Commands
- Run automated unit tests:
  ```bash
  .\gradlew.bat testDebugUnitTest
  ```
- Build production release APK:
  ```bash
  .\gradlew.bat assembleRelease
  ```
- Build debug APK:
  ```bash
  .\gradlew.bat assembleDebug
  ```
- The generated production artifacts are located at:
  ```
  app/build/outputs/apk/release/Kapture-v2.1.2-release.apk
  app/build/outputs/bundle/release/app-release.aab
  ```

---

## 📜 Open Source License & Governance

- **License:** Distributed under the **GNU General Public License v3.0 (GPLv3)**. See [LICENSE](LICENSE) for full terms.
- **Security Policy:** See [SECURITY.md](SECURITY.md) for responsible disclosure and cryptographic guarantees.
- **Contributing:** Contributions are welcome! See [CONTRIBUTING.md](CONTRIBUTING.md) before opening a Pull Request.
- **Changelog:** Full version history in [CHANGELOG.md](CHANGELOG.md).
- **Author & Maintainer:** Krishnendu Samanta ([@OffensiveKrish](https://github.com/OffensiveKrish))
