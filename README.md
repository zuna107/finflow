# FinFlow

AI-powered personal finance and receipt tracker for Android, built with **Kotlin**, **Jetpack Compose (Material 3)**, **Firebase**, and dual-mode AI (cloud **Gemini** or fully on-device **Gemma 3 1B** via LiteRT-LM).

**Website & APK Download:** [https://finflow.enka.web.id](https://finflow.enka.web.id)  
**Latest Release:** [GitHub Releases](https://github.com/zuna107/finflow/releases/latest)

---

## Key Features

- **Receipt & Digital Proof Scanning:** Extracts merchant, grand total, date, category, suggested wallet, and notes from physical receipts, m-banking transfers (BRImo, m-BCA, Livin' by Mandiri, BNI Mobile), e-wallets (DANA, GoPay, OVO, ShopeePay), and QRIS receipts.
- **Dual AI Modes (Online & Offline):**
  - **Online (Default):** Cloud extraction using **Gemini** via an in-memory pipeline (downscaled & compressed in RAM, never saved to disk or cloud storage).
  - **Offline:** On-device **ML Kit OCR** + fine-tuned **Gemma 3 1B** (`.litertlm`, ~504 MB) powered by **LiteRT-LM**, with automatic device compatibility checks (RAM >= 4 GB, free storage, ARM64).
- **Voice Command Entry:** Speak transactions naturally in Indonesian (e.g., *"Bayar kopi 10 ribu cash"*) to auto-fill review details or save directly.
- **Multi-Wallet & Atomic Transfers:** Track combined balances across `Bank`, `E-Wallet`, and `Cash` wallets with zero-fee internal transfers backed by Firestore batched writes.
- **Debt & Credit Tracking (`Hutang` & `Bon`):** Manage receivables and payables separately with optional wallet deduction and repayment tracking.
- **Monthly Analytics & Reports:** 12-month comparison chart, month picker, Income vs Expenses breakdown, category percentages, and report export.
- **Home Screen Widgets:** Quick-action `4x2` widget and summary `4x4` widget with balance and recent transactions.

---

## Tech Stack

- **Platform:** Android (`minSdk 28`, `targetSdk 37`, `compileSdk 37`, `arm64-v8a`)
- **Language & Build:** Kotlin `2.2.10`, Android Gradle Plugin `9.4.1`, Gradle Version Catalog ([`gradle/libs.versions.toml`](gradle/libs.versions.toml))
- **UI:** Jetpack Compose BOM `2026.02.01`, Material 3, Coil `2.7.0`
- **AI & OCR:**
  - Google AI Client SDK (`generativeai:0.9.0`)
  - LiteRT-LM Android (`litertlm-android:0.16.1`)
  - ML Kit Text Recognition (`text-recognition:16.0.1`)
- **Backend & Auth:** Firebase BOM `33.10.0` (Auth, Cloud Firestore, Analytics, Crashlytics) & Play Services Auth `21.3.0`
- **Serialization:** `kotlinx-serialization-json:1.8.0`

---

## Local Setup & Build

### 1. Add `GEMINI_API_KEY`
Add your Google AI Studio API key to `local.properties` at the repository root (ignored by Git):

```properties
sdk.dir=/path/to/Android/Sdk
GEMINI_API_KEY=your_gemini_api_key_here
```

Gradle injects this value into `com.finflow.BuildConfig.GEMINI_API_KEY` at compile time.

### 2. Configure Firebase
Download `google-services.json` from your Firebase project console and place it at:

```text
app/google-services.json
```

### 3. Build & Test

Run unit tests:

```bash
./gradlew testDebugUnitTest
```

Build a debug APK:

```bash
./gradlew :app:assembleDebug
```

Build a release APK (shrinking & minification enabled):

```bash
./gradlew :app:assembleRelease
```

---

## Download & Installation

1. Visit **[finflow.enka.web.id](https://finflow.enka.web.id)** or grab the latest `app-release.apk` from **[GitHub Releases](https://github.com/zuna107/finflow/releases/latest)**.
2. Allow **"Install unknown apps"** for your browser when prompted.
3. Install the APK. If Google Play Protect shows an unverified developer warning, tap **More details -> Install anyway**.

### Requirements
- Android **9.0+** (API 28)
- **ARM64** (`arm64-v8a`) device
- **Offline AI (optional):** Minimum **4 GB RAM** and **1 GB free storage**
