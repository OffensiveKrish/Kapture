# Security Policy

## Overview

**Kapture** is engineered with a zero-trust, privacy-first, 100% offline architecture. Financial records, card metadata, transaction histories, and documents stay strictly on your device inside Android's sandboxed storage (`context.filesDir`).

## Supported Versions

Only the latest production release receives active security fixes and updates:

| Version | Supported |
| :--- | :---: |
| **v2.1.x** (Latest) | ✅ |
| `< v2.1.0` | ❌ |

## Security Guarantees

- **100% Offline Ledger:** Zero remote cloud databases, zero third-party telemetry, and zero ad networks.
- **No Sensitive Credential Storage:** Never collects or stores internet banking passwords, UPI PINs, OTPs, or 3-digit CVV codes.
- **Cryptographic Backups:** Local and optional drive backups are encrypted via `AES/GCM/NoPadding` (256-bit key, 16-byte random salt, 12-byte IV, 128-bit GCM authentication tag) with `PBKDF2WithHmacSHA256` (65,536 iterations).
- **Hardware Authentication:** Native `BiometricPrompt` integration plus salted SHA-256 3x3 pattern lock.
- **Manifest Hardening:** `allowBackup="false"`, `fullBackupContent="false"`, and `usesCleartextTraffic="false"`.

## Reporting a Vulnerability

If you discover a security vulnerability in Kapture, please **do not** disclose it in a public GitHub issue before it has been reviewed and patched.

Report security findings privately to the maintainer:
- **Maintainer:** Krishnendu Samanta (`@OffensiveKrish`)
- **Email:** [krishsamanta1997@gmail.com](mailto:krishsamanta1997@gmail.com)

Please include:
1. A clear description of the issue and affected component or file.
2. Steps to reproduce or proof-of-concept details.
3. Kapture app version and Android OS version.

We aim to acknowledge all responsible security disclosures within 48 hours.
