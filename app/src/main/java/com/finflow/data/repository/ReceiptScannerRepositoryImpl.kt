package com.finflow.data.repository

import android.graphics.BitmapFactory
import com.finflow.data.local.AiEngineMode
import com.finflow.data.local.AiSettingsStore
import com.finflow.data.local.OnDeviceReceiptScanner
import com.finflow.data.model.ReceiptExtractionResult
import com.finflow.data.remote.GeminiReceiptScanner
import com.finflow.domain.repository.ReceiptScannerRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.time.LocalDate

class ReceiptScannerRepositoryImpl(
    private val geminiReceiptScanner: GeminiReceiptScanner,
    private val aiSettingsStore: AiSettingsStore? = null,
    private val onDeviceReceiptScanner: OnDeviceReceiptScanner? = null
) : ReceiptScannerRepository {

    override suspend fun scanReceiptBytes(jpegBytes: ByteArray): Result<ReceiptExtractionResult> =
        withContext(Dispatchers.IO) {
            val bitmap = BitmapFactory.decodeByteArray(jpegBytes, 0, jpegBytes.size)
                ?: return@withContext Result.failure(IllegalArgumentException("Gagal membaca gambar struk"))
            try {
                val useOffline = aiSettingsStore?.currentMode?.value == AiEngineMode.ON_DEVICE_OFFLINE &&
                    onDeviceReceiptScanner != null
                if (useOffline) {
                    onDeviceReceiptScanner!!.scanReceipt(bitmap)
                } else {
                    geminiReceiptScanner.scanReceipt(bitmap)
                }
            } finally {
                bitmap.recycle()
            }
        }

    override suspend fun parseVoiceCommandSmart(transcript: String): ReceiptExtractionResult {
        val useOffline = aiSettingsStore?.currentMode?.value == AiEngineMode.ON_DEVICE_OFFLINE &&
            aiSettingsStore.isModelReady() &&
            onDeviceReceiptScanner != null
        if (useOffline) {
            onDeviceReceiptScanner!!.parseVoiceTranscript(transcript).getOrNull()?.let { return it }
        }
        return parseVoiceCommand(transcript)
    }

    override fun parseVoiceCommand(transcript: String): ReceiptExtractionResult {
        val clean = transcript.trim()
        val lower = clean.lowercase()

        val amountRegex = Regex("""(\d{1,3}(?:[.,]\d{3})+|\d+)\s*(rb|ribu|k|jt|juta)?""")
        val match = amountRegex.find(lower)
        val parsedAmount = if (match != null) {
            val digits = match.groupValues[1].replace(".", "").replace(",", "").toDoubleOrNull() ?: 0.0
            val suffix = match.groupValues[2]
            when (suffix) {
                "rb", "ribu", "k" -> digits * 1_000.0
                "jt", "juta" -> digits * 1_000_000.0
                else -> digits
            }
        } else {
            when {
                lower.contains("seratus ribu") -> 100000.0
                lower.contains("lima puluh ribu") -> 50000.0
                lower.contains("dua puluh lima ribu") -> 25000.0
                lower.contains("dua puluh ribu") -> 20000.0
                lower.contains("sepuluh ribu") -> 10000.0
                lower.contains("lima ribu") -> 5000.0
                else -> 10000.0
            }
        }

        val hasSelfAsDebtor = Regex("""\b(aku|saya|gue|gw)\b""").containsMatchIn(lower)
        val hasHutangWord = Regex("""\b(h?utang|pinjam|ngutang)\b""").containsMatchIn(lower)
        val hasBonWord = Regex("""\bbon\b""").containsMatchIn(lower)
        val isSelfPaymentAction = Regex("""\b(bayar|lunas|lunasi|cicil)\b""").containsMatchIn(lower)
        val isOtherRepayAction = Regex("""\b(kembalikan|balikin|balikan)\b""").containsMatchIn(lower)

        // Bon = hutangku kepada orang/toko; Hutang = hutang orang kepadaku
        val isBon = hasBonWord || (hasSelfAsDebtor && hasHutangWord)
        val isBayarBon = isBon && isSelfPaymentAction
        val isInitialBon = isBon && !isBayarBon
        val isHutang = hasHutangWord && !isBon
        val isBayarHutang = isHutang && (isSelfPaymentAction || isOtherRepayAction)
        val isExplicitExpense = listOf("pengeluaran", "beli", "bayar", "belanja", "expense").any { lower.contains(it) }
        val isIncome = !isHutang && !isBon && !isExplicitExpense && listOf(
            "pemasukan", "income", "gaji", "salary", "bonus", "terima", "dapat",
            "masuk", "tambahkan", "tambah", "isi saldo", "top up", "topup",
            "setor", "refund", "cashback", "pendapatan", "dividen"
        ).any { lower.contains(it) }

        val isHistoricalDebtCue = Regex("""\b(lama|dulu|tempo|kemarin|belum tercatat)\b""").containsMatchIn(lower)
        val hasExplicitWalletKeyword = listOf(
            "gopay", "dana", "bca", "mandiri", "bri", "bni", "shopeepay", "ovo", "cash", "tunai"
        ).any { lower.contains(it) }

        val detectedWallet = when {
            isInitialBon -> null
            isHutang && !isBayarHutang && isHistoricalDebtCue && !hasExplicitWalletKeyword -> null
            lower.contains("gopay") -> "GoPay"
            lower.contains("dana") -> "DANA"
            lower.contains("bca") -> "Bank BCA"
            lower.contains("mandiri") -> "Bank Mandiri"
            lower.contains("bri") -> "Bank BRI"
            lower.contains("bni") -> "Bank BNI"
            lower.contains("shopeepay") -> "ShopeePay"
            lower.contains("ovo") -> "OVO"
            lower.contains("cash") || lower.contains("tunai") -> "Cash"
            else -> "Cash"
        }

        val category = when {
            isHutang -> "Hutang"
            isBon -> "Bon"
            isIncome && (lower.contains("invest") || lower.contains("dividen") || lower.contains("saham")) -> "Investment Return"
            isIncome -> "Salary & Payroll"
            lower.contains("bensin") || lower.contains("ojek") || lower.contains("parkir") -> "Transport"
            lower.contains("sabun") || lower.contains("baju") || lower.contains("belanja") -> "Shopping"
            lower.contains("listrik") || lower.contains("wifi") || lower.contains("pulsa") -> "Bills"
            else -> "Food"
        }

        val stopWords = setOf(
            "bayar", "beli", "cash", "tunai", "dana", "gopay", "bca", "bri", "bni", "mandiri",
            "shopeepay", "ovo", "rp", "ke", "di", "dari", "pakai", "dengan", "sebesar",
            "walet", "wallet", "hutang", "utang", "pinjam", "ngutang", "bon", "lunas", "lunasi",
            "cicil", "kembalikan", "balikin", "balikan", "aku", "saya", "gue", "gw", "sama", "nya",
            "lama", "dulu", "tempo", "kemarin"
        )
        val cleanSubject = clean.split(" ")
            .filterNot { it.lowercase() in stopWords }
            .filter { it.any { ch -> ch.isLetter() } && !amountRegex.matches(it.lowercase()) }
            .take(2)
            .joinToString(" ") { it.replaceFirstChar { ch -> ch.uppercase() } }

        val merchant = when {
            isBayarHutang -> if (cleanSubject.isNotBlank()) "$cleanSubject Bayar Hutang" else "Bayar Hutang"
            isHutang -> if (cleanSubject.isNotBlank()) "$cleanSubject Hutang" else "Hutang"
            isBayarBon -> if (cleanSubject.isNotBlank()) "$cleanSubject Bayar Bon" else "Bayar Bon"
            isBon -> if (cleanSubject.isNotBlank()) "$cleanSubject Bon" else "Bon"
            isIncome && (lower.contains("gaji") || lower.contains("salary")) -> "Gaji"
            isIncome && lower.contains("bonus") -> "Bonus"
            isIncome && (lower.contains("walet") || lower.contains("wallet") || lower.contains("saldo") ||
                lower.contains("top up") || lower.contains("topup") || lower.contains("tambahkan") || lower.contains("tambah")) ->
                "Top Up ${detectedWallet ?: "Wallet"}"
            isIncome -> "Pemasukan ${detectedWallet ?: ""}".trim()
            lower.contains("kopi") -> "Kopi"
            lower.contains("crispy") -> "Crispy Chicken"
            lower.contains("pawoon") -> "Pawoon Resto"
            cleanSubject.isNotBlank() -> cleanSubject
            else -> "Transaksi"
        }

        val dateIso = LocalDate.now().toString()

        return ReceiptExtractionResult(
            is_receipt = true,
            is_income = isIncome || isBayarHutang,
            merchant = merchant,
            total_amount = if (parsedAmount > 0.0) parsedAmount else 10000.0,
            date = dateIso,
            category = category,
            suggested_custom_category = null,
            suggested_wallet = detectedWallet,
            items = emptyList(),
            raw_note = clean
        )
    }
}
