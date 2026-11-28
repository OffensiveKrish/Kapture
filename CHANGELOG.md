# Changelog

All notable changes to the Kapture Android application will be documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.0.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

---

## [2.1.2] - 2026-11-28

### Added
- **Official GNU GPLv3 Open-Source Licensing & Governance**:
  - Added official `LICENSE` (GNU General Public License v3.0 / GPLv3), `SECURITY.md`, and `CONTRIBUTING.md`.
  - Updated `AboutScreen` inside the app with verified developer identity (`Krishnendu Samanta`), official GitHub repository link, live website URL (`https://offensivekrish.github.io/Kapture/`), and GPLv3 license disclosure card.
- **Official Product Website (GitHub Pages)**:
  - Published responsive 6-page fintech website in `/docs` live at [https://offensivekrish.github.io/Kapture/](https://offensivekrish.github.io/Kapture/) featuring interactive offline ledger math simulator, real device screenshots, permissions audit, and direct signed downloads.
- **Release Verification Assets**:
  - Added standardized `SHA256SUMS.txt` and per-release checksum files for every public APK and AAB artifact.

### Changed
- Replaced placeholder developer repository and support links in `AboutScreen.kt` with official repository (`OffensiveKrish/Kapture`) and maintainer support contact.
- Standardized repository README badges and open-source download links across documentation and website.

---

## [2.1.1] - 2026-11-24

### Added
- **In-App Automatic Update Notifications & GitHub Release Checker**:
  - Direct integration with GitHub Releases API (`repos/OffensiveKrish/Kapture/releases/latest`) ensuring users are automatically notified when newer versions are published.
  - Background `AppUpdateCheckWorker` leveraging Android WorkManager for periodic 24-hour network-constrained checks with zero battery drain.
  - Interactive "Software Updates" dashboard in the `AboutScreen` enabling manual checks, release notes preview, and direct APK download links.
  - Dedicated Android system notification channel (`channel_app_updates`) delivering status bar alerts and in-app Notification Center integration.
  - `AppUpdateManagerTest` unit test suite verifying semantic version comparison across release formats.

### Changed
- Configured GitHub repository About metadata: description and 10 official repository topics for project discoverability.

---

## [2.1.0] - 2026-11-24

### Added
- **Full Offline Ledger & Complete Automation Suite**:
  - Bank Accounts, Credit Cards, Wallets, Fixed Deposits, Investments, Assets & Liabilities tracking.
  - Multi-source transaction detection (SMS, notifications, statement auto-detection).
  - Financial Vault and Trusted Legacy Recovery engine with encrypted exports.
  - Interactive bottom sheets with fluid drag handles and full Android Material 3 theming.
  - Continuous balance recalculation and deduplication preservation audit engine.
- **Production Artifact Generation**:
  - Signed Production APK (`Kapture-v2.1.0-release.apk`) with v1, v2, and v3 signature schemes.
  - Production Android App Bundle (`app-release.aab`) for Google Play distribution.
- **Automated Verification**:
  - 673 automated unit tests executing across financial calculation, EMI amortization, statement reconciliation, account detection, and security modules with 100% pass rate.

### Fixed
- **Wall-Clock Overdue Calculation in EMI Test Harness**:
  - Resolved dynamic wall-clock date drift in `EmiAndPaymentIntegrityTest` where test statement generated for historical cycles transitioned to overdue status without fixed reference time.
- **Dynamic Version Reporting**:
  - Synchronized `SettingsScreen` and `AboutScreen` version displays to dynamically read `BuildConfig.VERSION_NAME` rather than hardcoded constants.
- **Local Environment Configuration**:
  - Configured `local.properties` and Gradle scripts (`setup-tools.ps1`, `install-sdk-and-gradle.ps1`) to use dynamic `$PSScriptRoot` references rather than machine-specific absolute paths.
- **Gradle Wrapper Distribution**:
  - Updated `gradle-wrapper.properties` to official HTTPS distribution source (`services.gradle.org`).

### Security
- Reinforced `.gitignore` to prevent committing keystores, credentials, local Android SDK tools, scratch dumps, and sensitive financial logs.
- Hardened AES-256-GCM encryption with PBKDF2 key derivation for financial backup archives.

---

## [2.0.0] - 2026-10-27

### Added
- Initial 2.0.0 release of Kapture Android featuring:
  - 43 dedicated screens covering portfolio management, billing cycles, reconciliation, and reports.
  - 100% offline privacy-first architecture with Room SQLite.
  - Integer minor currency calculations eliminating floating-point errors.
  - Salted SHA-256 pattern lock and biometric authentication.
