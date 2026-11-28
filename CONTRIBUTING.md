# Contributing to Kapture

Thank you for considering contributing to **Kapture**! Kapture is Free and Open Source Software (FOSS) licensed under the **GNU General Public License v3.0 (GPLv3)**.

## Principles & Code Standards

1. **Privacy-First & 100% Offline:** Never introduce telemetry, third-party analytics, tracking SDKs, or ad networks.
2. **Deterministic Integer Ledger Math:** All financial calculations must operate on 64-bit integer minor units (`Long` paise/cents) — never use `Double` or `Float` for ledger amounts or balance math.
3. **Strict Account Isolation:** Never merge bank account debits/UPI transfers into credit card balances, and preserve distinct transaction IDs during deduplication.
4. **Database Safety:** Any Room database entity change must include an explicit non-destructive `Migration` preserving existing user records.
5. **No Sensitive Data in Repository:** Never commit keystores (`.jks`), credentials, personal database dumps, or raw personal SMS logs.

## Development Environment

- **JDK:** JDK 17
- **Android SDK:** Compile/Target SDK 34+, Minimum SDK 26 (Android 8.0)
- **Gradle:** `./gradlew` / `.\gradlew.bat`

## Submitting Changes

1. Fork the repository and create a feature branch from `main`.
2. Implement your changes following existing MVVM & Jetpack Compose Material 3 conventions.
3. Add or update unit tests under `app/src/test/java/com/creditcardmanager/app/`.
4. Verify all unit tests pass locally:
   ```bash
   ./gradlew testDebugUnitTest
   ```
5. Open a Pull Request describing the problem solved, UI/architecture changes, and test verification results.

## License Notice

By contributing to Kapture, you agree that your contributions will be licensed under the **GNU General Public License v3.0 (GPLv3)** as found in the [LICENSE](LICENSE) file.
