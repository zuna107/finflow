package com.finflow.data.local

import com.finflow.data.model.ReceiptExtractionResult
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import kotlin.math.abs

data class OcrLineBox(
    val text: String,
    val left: Int,
    val top: Int,
    val bottom: Int
)

object ReceiptTextHeuristics {

    private val dateLineRegex = Regex(""".*\b(\d{1,2}\s+[a-z]{3,9}\s+20\d{2}|\d{1,2}[/-]\d{1,2}[/-]20\d{2}|20\d{2}-\d{2}-\d{2})\b.*""", RegexOption.IGNORE_CASE)
    private val timePrefixRegex = Regex("""^\d{1,2}[:.]\d{2}.*""")
    private val phoneRegex = Regex("""(?:\+62|08)\d[\d\s-]{6,}""")
    private val receiptCodeRegex = Regex("""^[A-Z0-9]{4,}[-/][A-Z0-9]{5,}.*""", RegexOption.IGNORE_CASE)
    private val hexTokenRegex = Regex("""^(?=.*\d)(?=.*[A-F])[A-F0-9]{8,}$|^\d{8,}$""", RegexOption.IGNORE_CASE)

    private val noiseHeaderLines = listOf(
        "PEMBAYARAN BERHASIL", "TRANSAKSI BERHASIL", "DETAIL TRANSAKSI", "BUKTI PEMBAYARAN",
        "PEMBAYARAN QRIS BERHASIL", "RECEIPT", "INVOICE", "BERHASIL", "SUKSES", "RINCIAN",
        "METODE PEMBAYARAN", "QRIS", "KLIK TOMBOL", "LANJUTKAN", "IKLAN OLEH",
        "BUTUH BANTUAN", "TAMBAHKAN", "ID DANA", "NO. REF"
    )

    private val nonMerchantLabelPrefixes = listOf(
        "sumber dana", "rekening sumber", "dari rekening", "jenis transaksi",
        "nomor referensi", "no. referensi", "no referensi", "nomor ref", "no. ref",
        "no ref", "kode ref", "ref", "rrn", "status", "waktu transaksi",
        "tanggal transaksi", "date", "catatan", "biaya admin", "bank rakyat indonesia",
        "brimo", "lokasi merchant", "merchant pan", "customer pan", "pengakuisisi",
        "acquirer", "terminal id", "nmid", "dari", "tunai", "kembali", "bruto", "diskon",
        "id pelanggan", "no. meter", "no. va", "virtual account", "order id",
        "no. order", "no. pesanan", "no. struk", "no. bon", "kasir", "cashier",
        "trace", "batch", "appr", "mid", "tid", "npwp", "selamat datang", "terima kasih", "thank you"
    )

    private val recipientPrefixes = listOf(
        "pembayaran ke", "dibayar ke", "bayar kepada", "bayar ke", "transfer ke",
        "dikirim ke", "nama merchant", "merchant name", "penerima", "kepada",
        "tujuan", "nama toko", "outlet", "merchant", "nama", "produk"
    )
    private val sendToRegex = Regex("""\bkirim\s+uang\s+(?:rp\.?\s*[\d.,]+\s+)?ke\s+([A-Za-z][A-Za-z0-9 .]{1,32})""", RegexOption.IGNORE_CASE)
    private val keyboardNoiseWords = setOf("enter", "shift", "ctrl", "alt", "tab", "esc", "caps", "capslock", "backspace", "space")
    private val watermarkDanaRegex = Regex("""^[\s,|.]*(?:o?dana[\s,|.]*)+da?n?a?[\s,|.]*$""", RegexOption.IGNORE_CASE)

    fun reconstructSpatialLines(lines: List<OcrLineBox>): String {
        if (lines.isEmpty()) return ""
        val sorted = lines.filter { it.text.isNotBlank() }.sortedBy { (it.top + it.bottom) / 2 }
        val rows = mutableListOf<MutableList<OcrLineBox>>()
        for (line in sorted) {
            val centerY = (line.top + line.bottom) / 2.0
            val height = (line.bottom - line.top).coerceAtLeast(16)
            val targetRow = rows.lastOrNull()?.takeIf { row ->
                val refCenter = row.map { (it.top + it.bottom) / 2.0 }.average()
                abs(centerY - refCenter) <= height * 0.58
            }
            if (targetRow != null) targetRow.add(line) else rows.add(mutableListOf(line))
        }
        return rows.joinToString("\n") { row ->
            row.sortedBy { it.left }.joinToString(" | ") { it.text.trim() }
        }
    }

    fun compactOcrForLlm(ocrText: String, maxChars: Int = 780): String {
        val lines = ocrText.lines().map { it.trim() }.filter { it.isNotEmpty() }
            .filterNot { isNoiseUiOrAdLine(it) }
        if (lines.joinToString("\n").length <= maxChars) return lines.joinToString("\n")
        val head = lines.take(4)
        val tail = lines.takeLast(4)
        val priorityLines = lines.filter { line ->
            val u = line.uppercase()
            ReceiptAmountParser.priorityTotalKeywords.any { u.contains(it) } ||
                u.contains("PEMBAYARAN KE") || u.contains("PENERIMA") || u.contains("TUJUAN") ||
                u.contains("KEPADA") || u.contains("SUMBER") || u.contains("METODE") ||
                u.contains("NOMINAL") || u.contains("BRUTO") || u.contains("TUNAI") ||
                u.contains("GOPAY") || u.contains("DANA") || u.contains("OVO") ||
                u.contains("SHOPEEPAY") || u.contains("SEABANK") || u.contains("BCA") ||
                u.contains("BRI") || u.contains("MANDIRI") || u.contains("LIVIN") ||
                u.contains("BNI") || dateLineRegex.matches(line)
        }
        val ordered = (head + priorityLines + tail).distinct()
        val sb = StringBuilder()
        for (line in ordered) {
            if (sb.length + line.length + 1 > maxChars) break
            if (sb.isNotEmpty()) sb.append('\n')
            sb.append(line)
        }
        return sb.toString()
    }

    fun extractGrandTotal(ocrText: String): Double? = ReceiptAmountParser.extractGrandTotal(ocrText)

    fun detectWallet(ocrText: String): String? = ReceiptWalletMatcher.detectWallet(ocrText)

    fun detectDate(ocrText: String, fallback: LocalDate = LocalDate.now()): LocalDate {
        Regex("""\b(\d{4})-(\d{2})-(\d{2})\b""").find(ocrText)?.let { m ->
            runCatching { return LocalDate.parse(m.value) }
        }
        Regex("""\b(\d{1,2})[/-](\d{1,2})[/-](20\d{2})\b""").find(ocrText)?.let { m ->
            val day = m.groupValues[1].toIntOrNull() ?: 1
            val month = m.groupValues[2].toIntOrNull() ?: 1
            val year = m.groupValues[3].toIntOrNull() ?: fallback.year
            runCatching { return LocalDate.of(year, month, day) }
        }
        val monthMap = mapOf(
            "jan" to 1, "januari" to 1, "feb" to 2, "februari" to 2, "mar" to 3, "maret" to 3,
            "apr" to 4, "april" to 4, "mei" to 5, "may" to 5, "jun" to 6, "juni" to 6,
            "jul" to 7, "juli" to 7, "agu" to 8, "agustus" to 8, "aug" to 8,
            "sep" to 9, "september" to 9, "okt" to 10, "oktober" to 10, "oct" to 10,
            "nov" to 11, "november" to 11, "des" to 12, "desember" to 12, "dec" to 12
        )
        Regex("""\b(\d{1,2})\s+([A-Za-z]+)\s+(20\d{2})\b""").find(ocrText)?.let { m ->
            val day = m.groupValues[1].toIntOrNull() ?: return@let
            val mon = monthMap[m.groupValues[2].lowercase()] ?: return@let
            val yr = m.groupValues[3].toIntOrNull() ?: return@let
            runCatching { return LocalDate.of(yr, mon, day) }
        }
        return fallback
    }

    fun detectMerchant(ocrText: String): String {
        val knownBrands = listOf(
            "by.U", "Telkomsel", "Indosat", "XL Axiata", "Smartfren", "PLN", "PDAM", "BPJS",
            "Indomaret", "Alfamart", "Alfamidi", "Shopee", "Tokopedia", "Lazada", "Grab",
            "Gojek", "Kopi Kenangan", "Fore Coffee", "Starbucks", "Mixue", "McDonald",
            "KFC", "HokBen", "Pertamina", "Shell", "Kimia Farma", "Apotek K-24", "Netflix", "Spotify"
        )
        knownBrands.firstOrNull { brand -> ocrText.contains(brand, ignoreCase = true) }?.let { return it }

        val lines = ocrText.lines().map { it.trim() }.filter { it.isNotEmpty() }
        sendToRegex.find(ocrText)?.groupValues?.getOrNull(1)?.trim()?.trimEnd('-', ' ')?.takeIf {
            isValidMerchantCandidate(it)
        }?.let { return it }

        for (prefix in recipientPrefixes) {
            for (i in lines.indices) {
                val line = lines[i]
                val lower = line.lowercase()
                if (isIgnoredMerchantLabel(lower)) continue
                val matchesPrefix = if (prefix == "nama") {
                    val label = lower.substringBefore("|").substringBefore(":").trim()
                    label == "nama"
                } else {
                    lower.contains(prefix)
                }
                if (!matchesPrefix) continue
                val inlineVal = when {
                    line.contains("|") -> line.substringAfter("|").trim()
                    line.contains(":") -> line.substringAfter(":").trim()
                    else -> ""
                }
                var candidate = cleanMerchantSegment(inlineVal.ifBlank { lines.getOrNull(i + 1)?.trim().orEmpty() })
                if (isValidMerchantCandidate(candidate)) {
                    val nextLine = lines.getOrNull(i + 1)?.trim().orEmpty()
                    if (inlineVal.isNotBlank() && isMerchantContinuationLine(nextLine)) {
                        candidate = "$candidate $nextLine".take(40)
                    }
                    return candidate
                }
            }
        }
        val firstMeaningful = lines.firstOrNull { line ->
            val lower = line.lowercase()
            !isNoiseUiOrAdLine(line) &&
                !isIgnoredMerchantLabel(lower) &&
                !isKeyboardOrWatermarkNoise(line) &&
                !dateLineRegex.matches(line) &&
                !timePrefixRegex.matches(line) &&
                !phoneRegex.containsMatchIn(line) &&
                !receiptCodeRegex.matches(line.substringBefore("|").trim()) &&
                !hexTokenRegex.matches(line.replace(" ", "")) &&
                !line.uppercase().startsWith("TOTAL") &&
                !line.uppercase().startsWith("METODE") &&
                line.count { it.isLetter() } >= 3
        }
        return firstMeaningful?.substringBefore("|")?.trim()?.take(36) ?: "Transaksi Digital"
    }

    private fun isIgnoredMerchantLabel(lowerLine: String): Boolean {
        val label = lowerLine.substringBefore("|").substringBefore(":").trim()
        return nonMerchantLabelPrefixes.any { prefix ->
            label == prefix || label.startsWith("$prefix ") || label.startsWith("$prefix.")
        }
    }

    private fun isValidMerchantCandidate(candidate: String): Boolean =
        candidate.length in 2..40 &&
            candidate.any { it.isLetter() } &&
            !dateLineRegex.matches(candidate) &&
            !isNoiseUiOrAdLine(candidate) &&
            !hexTokenRegex.matches(candidate.replace(" ", "")) &&
            recipientPrefixes.none { candidate.equals(it, ignoreCase = true) }

    private fun isMerchantContinuationLine(nextLine: String): Boolean {
        if (nextLine.isBlank() || nextLine.contains("|") || nextLine.contains(":")) return false
        if (nextLine.length !in 2..20) return false
        val lower = nextLine.lowercase()
        if (isIgnoredMerchantLabel(lower) || isNoiseUiOrAdLine(nextLine) || dateLineRegex.matches(nextLine)) return false
        if (nextLine.any { it.isDigit() } || nextLine.startsWith("Rp", ignoreCase = true)) return false
        return nextLine.all { it.isLetter() || it.isWhitespace() || it == '.' || it == '-' }
    }

    private fun cleanMerchantSegment(raw: String): String {
        val parts = raw.split("|").map { it.trim() }.filter { it.isNotBlank() }
        if (parts.size <= 1) return raw.trim()
        return parts.filter { it.length >= 3 }.maxByOrNull { it.length } ?: parts.first()
    }

    fun inferCategory(ocrText: String, merchant: String): String =
        ReceiptCategoryInferrer.infer(ocrText, merchant)

    fun buildCleanNote(merchant: String, wallet: String?): String =
        if (!wallet.isNullOrBlank()) "Pembayaran $merchant via $wallet" else "Transaksi $merchant"

    private fun isKeyboardOrWatermarkNoise(line: String): Boolean {
        val lower = line.trim().lowercase()
        if (lower in keyboardNoiseWords) return true
        return watermarkDanaRegex.matches(line)
    }

    private fun isNoiseUiOrAdLine(line: String): Boolean {
        val upper = line.uppercase()
        if (timePrefixRegex.matches(line) && line.length <= 14) return true
        return noiseHeaderLines.any { upper.contains(it) }
    }

    fun isLikelyReceiptText(ocrText: String): Boolean {
        val lower = ocrText.lowercase()
        if (extractGrandTotal(ocrText) != null || ReceiptAmountParser.hasCurrencyAmount(ocrText)) return true
        val financialKeywords = listOf(
            "rp", "idr", "total", "bruto", "diskon", "kembali", "bayar", "pembayaran",
            "transfer", "berhasil", "qris", "nominal", "struk", "invoice", "harga",
            "qty", "pcs", "bks", "btl", "subtotal", "tunai", "cash", "kasir", "date"
        )
        return financialKeywords.count { lower.contains(it) } >= 2
    }

    fun reconcileLlmResult(
        llmResult: ReceiptExtractionResult?,
        ocrText: String,
        today: LocalDate = LocalDate.now()
    ): ReceiptExtractionResult {
        val ocrTotal = extractGrandTotal(ocrText) ?: 0.0
        val ocrMerchant = detectMerchant(ocrText)
        val ocrWallet = detectWallet(ocrText)
        val ocrDate = detectDate(ocrText, today)
        val cleanNote = buildCleanNote(ocrMerchant, ocrWallet)
        val isLikelyReceipt = isLikelyReceiptText(ocrText)

        if (llmResult == null) {
            return ReceiptExtractionResult(
                is_receipt = isLikelyReceipt,
                is_income = ocrText.contains("uang masuk", ignoreCase = true) || ocrText.contains("terima dana", ignoreCase = true),
                merchant = ocrMerchant,
                total_amount = ocrTotal,
                date = ocrDate.format(DateTimeFormatter.ISO_LOCAL_DATE),
                category = inferCategory(ocrText, ocrMerchant),
                suggested_wallet = ocrWallet,
                raw_note = cleanNote
            )
        }
        val finalAmount = when {
            llmResult.total_amount < 100.0 -> ocrTotal
            ocrTotal >= 100.0 && !ReceiptAmountParser.isAmountGroundedInOcr(llmResult.total_amount, ocrText) -> ocrTotal
            else -> llmResult.total_amount
        }
        val llmMerchantInvalid = llmResult.merchant.isBlank() ||
            llmResult.merchant.equals("Nama Toko", true) ||
            llmResult.merchant.equals("Transaksi Umum", true) ||
            llmResult.merchant.equals("Tujuan", true) ||
            llmResult.merchant.equals("Penerima", true) ||
            isIgnoredMerchantLabel(llmResult.merchant.lowercase()) ||
            dateLineRegex.matches(llmResult.merchant)
        val finalMerchant = cleanMerchantSegment(if (llmMerchantInvalid) ocrMerchant else llmResult.merchant)
        val rawLlmWallet = llmResult.suggested_wallet
            ?.trim()
            ?.takeIf { it.isNotBlank() && !it.equals("null", true) }
        val finalWallet = when {
            ocrWallet != null -> ocrWallet
            rawLlmWallet != null && ReceiptWalletMatcher.isWalletGroundedInOcr(rawLlmWallet, ocrText) -> rawLlmWallet
            else -> null
        }
        val heuristicCategory = inferCategory(ocrText, finalMerchant)
        val finalCategory = when {
            heuristicCategory != "Others" -> heuristicCategory
            llmResult.category.isNotBlank() -> llmResult.category
            else -> "Others"
        }
        val finalDate = runCatching { LocalDate.parse(llmResult.date).toString() }.getOrElse {
            ocrDate.format(DateTimeFormatter.ISO_LOCAL_DATE)
        }
        val finalNote = llmResult.raw_note?.takeIf {
            it.isNotBlank() && !isNoiseUiOrAdLine(it) && !timePrefixRegex.matches(it)
        } ?: buildCleanNote(finalMerchant, finalWallet)

        return llmResult.copy(
            is_receipt = llmResult.is_receipt || isLikelyReceipt,
            merchant = finalMerchant,
            total_amount = finalAmount,
            date = finalDate,
            category = finalCategory,
            suggested_wallet = finalWallet,
            raw_note = finalNote
        )
    }
}
