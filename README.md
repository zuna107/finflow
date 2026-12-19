# FinFlow - Smart Personal Finance & AI Receipt Tracker

FinFlow adalah aplikasi manajemen keuangan personal berbasis **Android Native (Kotlin & Jetpack Compose Material 3)** yang dirancang untuk mahasiswa dan generasi muda. Aplikasi ini menggabungkan pencatatan multi-dompet (*Cash*, *E-Wallet*, *Bank*) secara real-time di **Google Cloud Firestore** dengan fitur pemindaian struk belanja otomatis menggunakan **Gemini 2.5 Flash Vision API**.

![FinFlow UI Canvas System](docs/ui_renders/finflow_full_canvas_system.png)

---

## Fitur Utama

1. **Magic Receipt Scanning (Gemini 2.5 Flash Vision):**
   * Ekstraksi otomatis nama merchant, nominal Grand Total, tanggal transaksi, kategori, saran metode pembayaran, dan catatan item dari foto struk kasir, invoice digital, maupun bukti transfer QRIS.
   * **In-Memory Ephemeral Pipeline:** Gambar struk diturunkan resolusinya ($\le 1280\text{px}$) dan dikompresi ke JPEG 80% di dalam RAM (`BitmapUtils`), lalu langsung dihapus dari memori (`.recycle()`) tanpa pernah disimpan ke penyimpanan lokal maupun cloud.
2. **Manajemen Multi-Wallet & Transfer Internal Atomik:**
   * Pantau saldo gabungan (*Current Balance*) dengan dukungan indikator defisit/saldo negatif serta rincian aset per dompet (`Bank BCA`, `GoPay`, `DANA`, `Cash`).
   * Tambah dompet kustom berdasarkan klasifikasi (`E-Wallet`, `Bank`, `Cash`) dan pindahkan dana antar dompet secara instan (*Zero-Fee Internal Transfer*) melalui operasi **Firestore Batched Write**.
3. **Sistem Kategori Dinamis:**
   * Dilengkapi 9 kategori pengeluaran bawaan dan 3 kategori pemasukan bawaan, ditambah pencarian instan serta pembuatan kategori kustom baru (`+ Category Baru`) langsung dari layar peninjauan transaksi.
4. **Analitik & Laporan Bulanan Interaktif:**
   * Grafik perbandingan 12 bulan (*Monthly Comparison*), pemilih bulan & tahun (`Select Month`), filter *Expenses* vs *Income*, rincian persentase per kategori (*Category Breakdown*), dan fitur ekspor laporan.
5. **Voice Command AI & Laporan Hutang/Bon (`Debt Report`):**
   * Input transaksi cepat melalui perintah suara (*"Bayar kopi 10.000 cash"*, *"A hutang 100.000 cash"*, *"Aku bon ke Toko C 10.000"*) yang otomatis mengisi form peninjauan transaksi.
   * Pelaporan terpadu kategori **`Hutang`** (memotong/menambah wallet saat pinjam/lunas) dan **`Bon`** (mencatat kewajiban `+Rp` tanpa mutasi wallet saat bon, serta memotong wallet `-Rp` saat bayar bon).

---

## Indeks Dokumentasi Perancangan (`docs/`)

Seluruh spesifikasi teknis proyek didokumentasikan secara modular pada direktori [`docs/`](docs/):

| Dokumen | Deskripsi |
| :--- | :--- |
| **[docs/PRD.md](docs/PRD.md)** | *Product Requirement Document* (spesifikasi fitur, alur pengguna, dan kebutuhan non-fungsional). |
| **[docs/DESIGN.md](docs/DESIGN.md)** | *UI & Design System Specification* (token warna, tipografi `Plus Jakarta Sans`, dan spesifikasi 16 layar kanvas FigCraft `390x844 dp`). |
| **[docs/SCHEMA.md](docs/SCHEMA.md)** | *Database Schema Specification* (struktur dokumen Cloud Firestore, rumus mutasi saldo atomik, indeks komposit, dan `firestore.rules`). |
| **[docs/AI-VISION-SPEC.md](docs/AI-VISION-SPEC.md)** | *AI Vision Specification* (konfigurasi model `gemini-2.5-flash`, `responseSchema` JSON terstruktur, prompt ekstraksi, dan penanganan *fallback*). |
| **[docs/system-architecture.md](docs/system-architecture.md)** | *System Architecture Specification* (Clean Architecture + MVVM/UDF, struktur paket `com.finflow`, matriks navigasi, dan standar pengodean). |

---

## Tech Stack

* **Bahasa & Platform:** Kotlin `2.2.10` | Min SDK `28` | Target & Compile SDK `37`
* **Build System:** Android Gradle Plugin (AGP) `9.4.1` dengan Gradle Version Catalog ([`gradle/libs.versions.toml`](gradle/libs.versions.toml))
* **UI Framework:** Jetpack Compose BOM `2026.02.01` & Material 3 (`shadcn UI` Light Aesthetic)
* **AI Vision SDK:** Google AI Client SDK (`com.google.ai.client.generativeai:generativeai:0.9.0`) - Model `gemini-2.5-flash`
* **Serialization:** Kotlinx Serialization JSON (`1.8.0`)
* **Cloud Backend:** Google Cloud Firestore & Firebase Authentication + AndroidX Credential Manager

---

## Konfigurasi & Cara Menjalankan Proyek

### 1. Konfigurasi `local.properties`
Tambahkan kunci API Google AI Studio (`GEMINI_API_KEY`) pada berkas [`local.properties`](local.properties) di root proyek (berkas ini sudah dikecualikan di [`.gitignore`](.gitignore)):

```properties
sdk.dir=E\:\\Dev\\Android\\SDK
GEMINI_API_KEY=AIzaSyYourActualApiKeyHere
```

Gradle akan secara otomatis menyematkan nilai tersebut ke dalam `com.finflow.BuildConfig.GEMINI_API_KEY` saat proses kompilasi.

### 2. Konfigurasi Firebase (Untuk Modul Auth & Firestore)
Unduh berkas `google-services.json` dari konsol Firebase proyek Anda dan tempatkan pada direktori `app/google-services.json`.

### 3. Kompilasi & Verifikasi Build
Jalankan perintah berikut melalui terminal pada root proyek:

```powershell
.\gradlew.bat :app:compileDebugKotlin
```

Untuk merakit APK Debug lengkap:

```powershell
.\gradlew.bat :app:assembleDebug
```

