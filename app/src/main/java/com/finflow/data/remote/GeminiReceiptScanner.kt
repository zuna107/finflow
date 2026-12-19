package com.finflow.data.remote

import android.graphics.Bitmap
import com.finflow.BuildConfig
import com.finflow.data.model.ReceiptExtractionResult
import com.finflow.utils.BitmapUtils
import com.google.ai.client.generativeai.GenerativeModel
import com.google.ai.client.generativeai.type.Schema
import com.google.ai.client.generativeai.type.content
import com.google.ai.client.generativeai.type.generationConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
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

                scaledBitmap = BitmapUtils.downscaleBitmap(sourceBitmap)
                compressedBitmap = BitmapUtils.compressToJpegBitmap(scaledBitmap)

                val todayIso = LocalDate.now().toString()
                val response = generativeModel.generateContent(
                    content {
                        image(compressedBitmap)
                        text("Tanggal hari ini adalah $todayIso. Ekstrak data transaksi dari struk ini.")
                    }
                )

                val rawText = response.text
                    ?: throw IllegalStateException("Respons kosong dari model AI Vision")
                val jsonString = rawText
                    .removePrefix("```json")
                    .removePrefix("```")
                    .removeSuffix("```")
                    .trim()
                val parsedResult = json.decodeFromString<ReceiptExtractionResult>(jsonString)

                Result.success(parsedResult)
            } catch (e: Exception) {
                android.util.Log.e("GeminiReceiptScanner", "Gagal scan struk", e)
                Result.failure(e)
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
            2. merchant: Ambil nama toko, restoran, platform, atau penerima/tujuan transfer (contoh: "Pawoon Resto", "Indomaret", "Kopi Kenangan", atau nama penerima transfer). Jika tidak tercantum, isi dengan "Transaksi Umum".
            3. total_amount: Ambil nilai Grand Total akhir yang benar-benar dibayarkan. Hiraukan subtotal jika ada pajak (PB1/PPN), biaya layanan (service charge), atau potongan diskon. Nilai harus berupa angka murni (Double) tanpa format titik atau lambang mata uang (contoh teks struk "Rp 84.700" diubah menjadi 84700.0).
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
            7. suggested_wallet: Deteksi bank atau dompet PENGIRIM / SUMBER DANA yang memotong saldo (contoh: "Bank BRI", "Bank BCA", "Bank Mandiri", "Bank BNI", "GoPay", "DANA", "ShopeePay", "Cash"). Bedakan sumber dana pengirim dari tujuan transfer (misal transfer dari BRImo ke DANA/VA maka suggested_wallet adalah "Bank BRI", bukan "DANA"). Kata "Sumber Dana" pada m-banking bukan nama e-wallet. Khusus pencatatan awal "Bon", isi null. Jika tidak ada informasi eksplisit, isi null.
            8. items: Daftar rincian barang yang dibeli (nama barang, kuantitas, harga satuan jika ada).
            9. raw_note: Ringkasan singkat item untuk catatan transaksi (contoh: "Beli martabak manis dan telur").
        """.trimIndent()
    }
}

