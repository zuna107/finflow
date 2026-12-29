package com.finflow.data.remote

import android.graphics.Bitmap
import android.os.SystemClock
import android.util.Log
import com.finflow.BuildConfig
import com.finflow.data.model.ReceiptExtractionResult
import com.finflow.utils.BitmapUtils
import com.google.ai.client.generativeai.GenerativeModel
import com.google.ai.client.generativeai.type.Schema
import com.google.ai.client.generativeai.type.content
import com.google.ai.client.generativeai.type.generationConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import kotlinx.serialization.json.Json
import java.time.LocalDate

class GeminiReceiptScanner {

    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
        coerceInputValues = true
    }

    private val generativeModel by lazy {
        GenerativeModel(
            modelName = MODEL_NAME,
            apiKey = BuildConfig.GEMINI_API_KEY,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = RECEIPT_RESPONSE_SCHEMA
                temperature = 0.1f
            },
            systemInstruction = content {
                text(SYSTEM_INSTRUCTION)
            }
        )
    }

    suspend fun scanReceipt(sourceBitmap: Bitmap): Result<ReceiptExtractionResult> =
        withContext(Dispatchers.IO) {
            var scaledBitmap: Bitmap? = null
            var compressedBitmap: Bitmap? = null
            try {
                check(BuildConfig.GEMINI_API_KEY.isNotBlank()) {
                    "GEMINI_API_KEY belum diatur pada local.properties"
                }

                scaledBitmap = BitmapUtils.downscaleBitmap(sourceBitmap, maxDimension = CLOUD_MAX_DIMENSION_PX)
                compressedBitmap = BitmapUtils.compressToJpegBitmap(scaledBitmap, quality = CLOUD_JPEG_QUALITY)

                val t0 = SystemClock.elapsedRealtime()
                val todayIso = LocalDate.now().toString()
                val response = withTimeoutOrNull(REQUEST_TIMEOUT_MS) {
                    generativeModel.generateContent(
                        content {
                            image(compressedBitmap)
                            text("Tanggal hari ini adalah $todayIso. Ekstrak data transaksi dari struk ini.")
                        }
                    )
                } ?: throw IllegalStateException("Waktu tunggu AI habis (${REQUEST_TIMEOUT_MS / 1000} detik). Periksa koneksi internet.")

                val rawText = response.text
                    ?: throw IllegalStateException("Respons kosong dari model AI Vision")
                val jsonString = rawText
                    .removePrefix("```json")
                    .removePrefix("```")
                    .removeSuffix("```")
                    .trim()
                val parsedResult = json.decodeFromString<ReceiptExtractionResult>(jsonString)
                val sanitized = parsedResult.copy(
                    merchant = parsedResult.merchant.trim().ifBlank { "Transaksi Umum" },
                    total_amount = parsedResult.total_amount.coerceAtLeast(0.0),
                    suggested_wallet = parsedResult.suggested_wallet
                        ?.trim()
                        ?.takeIf { it.isNotBlank() && !it.equals("null", true) && !it.equals("sumber dana", true) }
                )
                Log.d(TAG, "Gemini scan took ${SystemClock.elapsedRealtime() - t0}ms, is_receipt=${sanitized.is_receipt}, amount=${sanitized.total_amount}")

                Result.success(sanitized)
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Timeout scan struk Gemini", e)
                Result.failure(IllegalStateException("Waktu tunggu AI habis (${REQUEST_TIMEOUT_MS / 1000} detik). Periksa koneksi internet."))
            } catch (e: Exception) {
                val isTimeout = e.cause is CancellationException ||
                    e.message?.contains("Timed out", ignoreCase = true) == true
                val mapped = if (isTimeout) {
                    IllegalStateException("Waktu tunggu AI habis (${REQUEST_TIMEOUT_MS / 1000} detik). Periksa koneksi internet.")
                } else {
                    e
                }
                Log.e(TAG, "Gagal scan struk", e)
                Result.failure(mapped)
            } finally {
                if (compressedBitmap != null && compressedBitmap !== sourceBitmap && compressedBitmap !== scaledBitmap) {
                    compressedBitmap.recycle()
                }
                if (scaledBitmap != null && scaledBitmap !== sourceBitmap) {
                    scaledBitmap.recycle()
                }
            }
        }

    companion object {
        private const val TAG = "GeminiReceiptScanner"
        private const val REQUEST_TIMEOUT_MS = 45_000L
        private const val CLOUD_MAX_DIMENSION_PX = 1024
        private const val CLOUD_JPEG_QUALITY = 75
        const val MODEL_NAME = "gemini-3.5-flash"

        val PRESET_CATEGORIES = listOf(
            "Food",
            "Transport",
            "Shopping",
            "Entertainment",
            "Health",
            "Education",
            "Bills",
            "Investment",
            "Hutang",
            "Bon",
            "Others"
        )

        val RECEIPT_RESPONSE_SCHEMA: Schema<*> = Schema.obj(
            name = "receipt_extraction",
            description = "Hasil ekstraksi terstruktur dari bukti transaksi atau struk belanja",
            Schema.bool(
                name = "is_receipt",
                description = "True jika gambar merupakan bukti bayar yang valid dan terbaca"
            ),
            Schema.str(
                name = "merchant",
                description = "Nama tempat atau merchant"
            ),
            Schema.double(
                name = "total_amount",
                description = "Grand total akhir dalam Rupiah"
            ),
            Schema.str(
                name = "date",
                description = "Tanggal transaksi format YYYY-MM-DD"
            ),
            Schema.enum(
                name = "category",
                description = "Kategori transaksi utama",
                values = PRESET_CATEGORIES
            ),
            Schema.str(
                name = "suggested_custom_category",
                description = "Rekomendasi nama kategori kustom jika category bernilai Others"
            ),
            Schema.str(
                name = "suggested_wallet",
                description = "Metode pembayaran atau dompet yang tertera pada struk"
            ),
            Schema.arr(
                name = "items",
                description = "Daftar rincian item belanjaan",
                items = Schema.obj(
                    name = "receipt_item",
                    description = "Rincian satu barang pada struk",
                    Schema.str(name = "name", description = "Nama item"),
                    Schema.int(name = "quantity", description = "Kuantitas item"),
                    Schema.double(name = "price", description = "Harga item dalam Rupiah")
                )
            ),
            Schema.str(
                name = "raw_note",
                description = "Ringkasan item untuk catatan singkat (contoh: 'Beli martabak manis dan telur')"
            )
        )

        val SYSTEM_INSTRUCTION = """
            Kamu adalah mesin OCR dan asisten ekstraksi data keuangan untuk aplikasi FinFlow.
            Tugasmu adalah menganalisis gambar bukti pembayaran/struk belanja (termasuk struk kasir, invoice digital, screenshot transfer, atau QRIS) dan mengekstrak informasinya menjadi format JSON yang presisi.

            ATURAN EKSTRAKSI:
            1. is_receipt: Bernilai true jika gambar berisi bukti transaksi, struk belanja, invoice, karcis pembayaran, atau bukti transfer. Bernilai false jika gambar berupa pemandangan, wajah, dokumen non-keuangan, atau foto buram yang sama sekali tidak terbaca.
            2. merchant: Ambil nama toko, restoran, platform, atau penerima/tujuan transfer dari label "Pembayaran ke", "Dibayar ke", "Tujuan", atau "Penerima" (contoh: "OEMAH LAUNDRY KALIBEBER", "UNITED MART", "Pawoon Resto", "Indomaret", "Kopi Kenangan"). Jangan ambil "Lokasi Merchant", kota/kode pos, "Pengakuisisi", nomor referensi, atau kode kasir. Jika tidak tercantum, isi dengan "Transaksi Umum".
            3. total_amount: Ambil nilai Grand Total akhir yang benar-benar dibayarkan (cek label Total/Total Bayar/Grand Total/Bruto). Hiraukan subtotal, pajak (PB1/PPN), biaya layanan, diskon, uang tunai/dibayar, uang kembali/change, serta angka referensi (Ref, RRN, Merchant PAN, Customer PAN, Order ID, No. VA, kode hex). Ubah format titik maupun koma ribuan ("Rp15.000,00" -> 15000.0, "Rp. 19,100" -> 19100.0).
            4. date: Ambil tanggal transaksi dalam format ISO-8601 "YYYY-MM-DD" (contoh: "2026-03-15"). Jika tahun tidak tercantum, asumsikan tahun berjalan sesuai tanggal hari ini pada prompt. Jika tanggal tidak terbaca, gunakan tanggal hari ini.
            5. category: Tentukan salah satu kategori baku yang paling sesuai dari daftar berikut:
               - "Food" (Makanan, minuman, resto, kafe, jajan)
               - "Transport" (Bensin, ojek online, parkir, tol, tiket kendaraan)
               - "Shopping" (Pakaian, barang elektronik, kebutuhan harian minimarket)
               - "Entertainment" (Bioskop, game, rekreasi, langganan streaming)
               - "Health" (Apotek, obat, klinik, dokter, vitamin)
               - "Education" (Buku, kursus, SPP, alat tulis)
               - "Bills" (Listrik PLN, air PDAM, internet wifi, pulsa telepon)
               - "Investment" (Reksadana, saham, emas, kripto)
               - "Hutang" (Pencatatan piutang/pemberian pinjaman atau pelunasan hutang dari pihak lain)
               - "Bon" (Pencatatan bon ke toko/warung tanpa potong wallet awal, atau pembayaran bon dari wallet tertentu)
               - "Others" (Pengeluaran lain di luar kategori di atas)
            6. suggested_custom_category: Jika category bernilai "Others", berikan saran nama kategori baru yang singkat (1-2 kata, contoh: "Pet Care", "Laundry", "Charity"). Jika category bukan "Others", isi null.
            7. suggested_wallet: Deteksi bank atau dompet PENGIRIM / SUMBER DANA yang memotong saldo (contoh: "Bank BRI", "Bank BCA", "Bank Mandiri", "Bank BNI", "Bank BSI", "Bank Jago", "CIMB Niaga", "SeaBank", "LinkAja", "GoPay", "DANA", "OVO", "ShopeePay", "Cash"). Bedakan sumber dana pengirim dari tujuan transfer maupun bank pengakuisisi QRIS (misal transfer BRImo ke DANA -> "Bank BRI"; QRIS myBCA dengan Pengakuisisi BTN -> "Bank BCA"). Kata "Sumber Dana" pada m-banking bukan nama e-wallet. Untuk struk fisik dengan "Tunai"/"Cash", isi "Cash". Khusus pencatatan awal "Bon", isi null. Jika tidak ada informasi eksplisit, isi null.
            8. items: Daftar rincian barang yang dibeli (nama barang, kuantitas, harga satuan jika ada).
            9. raw_note: Ringkasan singkat item untuk catatan transaksi (contoh: "Beli martabak manis dan telur").
        """.trimIndent()
    }
}

