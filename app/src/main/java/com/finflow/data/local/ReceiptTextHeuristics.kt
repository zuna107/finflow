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

    private val numberRegex = Regex("""(?:rp|idr)?\s*(\d{1,3}(?:[.,]\d{3})+|\d{4,7})(?:[.,]00\b)?""", RegexOption.IGNORE_CASE)
    private val refDigitsRegex = Regex("""(?<!\d)\d{8,}(?!\d)|(?i)\bID\s*(?:ID)?\d+\b""")
    private val dateLineRegex = Regex(""".*\b(\d{1,2}\s+[a-z]{3,9}\s+20\d{2}|\d{1,2}[/-]\d{1,2}[/-]20\d{2}|20\d{2}-\d{2}-\d{2})\b.*""", RegexOption.IGNORE_CASE)
    private val timePrefixRegex = Regex("""^\d{1,2}[:.]\d{2}.*""")

    private val priorityTotalKeywords = listOf(
        "GRAND TOTAL", "TOTAL BAYAR", "TOTAL PEMBAYARAN", "TOTAL TAGIHAN",
        "TOTAL BELANJA", "TOTAL TRANSAKSI", "NOMINAL TRANSFER", "JUMLAH TRANSFER",
        "JUMLAH BAYAR", "TOTAL HARGA", "AMOUNT PAID", "TOTAL"
    )
    private val ignoredAmountKeywords = listOf(
        "KEMBALI", "CHANGE", "TUNAI", "SALDO", "SUBTOTAL", "SUB TOTAL",
        "PPN", "PAJAK", "DISKON", "HEMAT", "BIAYA ADMIN", "ADMIN FEE",
        "NO. REF", "NO REF", "ID TRANSAKSI", "ID DANA", "QRIS ID", "NMID", "****"
    )
    private val noiseHeaderLines = listOf(
        "PEMBAYARAN BERHASIL", "TRANSAKSI BERHASIL", "DETAIL TRANSAKSI", "BUKTI PEMBAYARAN",
        "RECEIPT", "INVOICE", "BERHASIL", "SUKSES", "RINCIAN", "METODE PEMBAYARAN",
        "QRIS", "KLIK TOMBOL", "LANJUTKAN", "IKLAN OLEH", "BUTUH BANTUAN", "TAMBAHKAN", "ID DANA", "NO. REF"
    )
    private val nonMerchantLabelPrefixes = listOf(
        "sumber dana", "rekening sumber", "dari rekening", "jenis transaksi",
        "nomor referensi", "no. referensi", "no referensi", "status", "waktu transaksi",
        "tanggal transaksi", "catatan", "biaya admin", "bank rakyat indonesia", "brimo"
    )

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
            priorityTotalKeywords.any { u.contains(it) } ||
                u.contains("PENERIMA") || u.contains("TUJUAN") || u.contains("KEPADA") ||
                u.contains("SUMBER") || u.contains("METODE") || u.contains("NOMINAL") ||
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

    fun extractGrandTotal(ocrText: String): Double? {
        val lines = ocrText.lines().map { it.trim() }.filter { it.isNotEmpty() }
        for (keyword in priorityTotalKeywords) {
            val matchedIdx = lines.indexOfLast { line ->
                val upper = line.uppercase()
                upper.contains(keyword) && !ignoredAmountKeywords.any { bad ->
                    bad != keyword && upper.contains(bad) && !upper.contains("TOTAL BAYAR") && !upper.contains("GRAND TOTAL")
                }
            }
            if (matchedIdx >= 0) {
                extractNumbersFromLine(lines[matchedIdx]).maxOrNull()?.let { return it }
                lines.getOrNull(matchedIdx + 1)?.takeIf { next ->
                    val nu = next.uppercase()
                    ignoredAmountKeywords.none { nu.contains(it) }
                }?.let { next ->
                    extractNumbersFromLine(next).maxOrNull()?.let { return it }
                }
            }
        }
        val nominalIdx = lines.indexOfFirst { line ->
            val u = line.uppercase()
            (u.contains("NOMINAL") || u.contains("HARGA")) && !u.contains("ADMIN")
        }
        if (nominalIdx >= 0) {
            extractNumbersFromLine(lines[nominalIdx]).maxOrNull()?.let { return it }
            lines.getOrNull(nominalIdx + 1)?.let { next ->
                extractNumbersFromLine(next).maxOrNull()?.let { return it }
            }
        }
        return lines
            .filterNot { line -> ignoredAmountKeywords.any { line.uppercase().contains(it) } }
            .flatMap { extractNumbersFromLine(it) }
            .filter { it in 500.0..500_000_000.0 }
            .maxOrNull()
    }

    private fun extractNumbersFromLine(line: String): List<Double> {
        val sanitized = refDigitsRegex.replace(line, " ")
        return numberRegex.findAll(sanitized).mapNotNull { match ->
            match.groupValues[1].replace(".", "").replace(",", "").toDoubleOrNull()
        }.filter { it >= 100.0 }.toList()
    }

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
        val recipientPrefixes = listOf("penerima", "kepada", "tujuan", "merchant", "nama toko", "outlet", "produk")
        for (i in lines.indices) {
            val line = lines[i]
            val lower = line.lowercase()
            if (recipientPrefixes.any { lower.contains(it) }) {
                val inlineVal = when {
                    line.contains("|") -> line.substringAfter("|").trim()
                    line.contains(":") -> line.substringAfter(":").trim()
                    else -> ""
                }
                val candidate = cleanMerchantSegment(inlineVal.ifBlank { lines.getOrNull(i + 1)?.trim().orEmpty() })
                if (candidate.length in 2..36 &&
                    candidate.any { it.isLetter() } &&
                    !dateLineRegex.matches(candidate) &&
                    !isNoiseUiOrAdLine(candidate) &&
                    recipientPrefixes.none { candidate.equals(it, ignoreCase = true) }
                ) {
                    return candidate
                }
            }
        }
        val firstMeaningful = lines.firstOrNull { line ->
            val lower = line.lowercase()
            !isNoiseUiOrAdLine(line) &&
                !dateLineRegex.matches(line) &&
                !timePrefixRegex.matches(line) &&
                !line.uppercase().startsWith("TOTAL") &&
                !line.uppercase().startsWith("METODE") &&
                nonMerchantLabelPrefixes.none { lower.startsWith(it) } &&
                line.count { it.isLetter() } >= 3
        }
        return firstMeaningful?.substringBefore("|")?.trim()?.take(36) ?: "Transaksi Digital"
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

    private fun isNoiseUiOrAdLine(line: String): Boolean {
        val upper = line.uppercase()
        if (timePrefixRegex.matches(line) && line.length <= 14) return true
        return noiseHeaderLines.any { upper.contains(it) }
    }

    fun isLikelyReceiptText(ocrText: String): Boolean {
        val lower = ocrText.lowercase()
        val hasDigits = extractGrandTotal(ocrText) != null
        val financialKeywords = listOf(
            "rp", "idr", "total", "bayar", "pembayaran", "transfer", "berhasil",
            "qris", "nominal", "struk", "invoice", "harga", "qty", "subtotal", "tunai", "kasir"
        )
        return hasDigits || financialKeywords.count { lower.contains(it) } >= 2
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
        val finalAmount = if (llmResult.total_amount >= 100.0) llmResult.total_amount else ocrTotal
        val llmMerchantInvalid = llmResult.merchant.isBlank() ||
            llmResult.merchant.equals("Nama Toko", true) ||
            llmResult.merchant.equals("Transaksi Umum", true) ||
            llmResult.merchant.equals("Tujuan", true) ||
            llmResult.merchant.equals("Penerima", true) ||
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
