package com.finflow.data.local

import kotlin.math.abs

internal object ReceiptAmountParser {

    // Matches explicit currency-prefixed amounts: "Rp15.000,00", "Rp. 19,100", "Rp 15,000.00", "IDR 50000".
    val currencyAmountRegex = Regex(
        """(?:rp\.?|idr)\s*(\d{1,3}(?:[.,]\d{3})+|\d{3,9})(?:[.,]\d{2}(?!\d))?(?![A-Za-z0-9])""",
        RegexOption.IGNORE_CASE
    )

    // Matches standalone formatted/bare amounts while rejecting alphanumeric tokens (hex refs, codes, phones).
    private val bareAmountRegex = Regex(
        """(?<![A-Za-z0-9.,/-])(\d{1,3}(?:[.,]\d{3})+|\d{4,7})(?:[.,]00(?!\d))?(?![A-Za-z0-9/-])"""
    )

    private val refDigitsRegex = Regex("""(?<!\d)\d{8,}(?!\d)|(?i)\bID\s*(?:ID)?\d+\b""")
    private val hexRefLineRegex = Regex("""^(?=.*\d)(?=.*[A-F])[A-F0-9]{8,}$|^\d{8,}$""", RegexOption.IGNORE_CASE)
    private val refLabelRegex = Regex(
        """\b(no\.?\s*ref|nomor\s+ref|kode\s+ref|ref|rrn|merchant\s+pan|customer\s+pan|terminal\s+id|nmid|order\s+id|no\.?\s*order|no\.?\s*pesanan|no\.?\s*va|virtual\s+account|id\s+pelanggan|no\.?\s*meter|kode\s+bayar|invoice\s+no|no\.?\s*struk|no\.?\s*bon|trace\s+no|appr\s+code)\b""",
        RegexOption.IGNORE_CASE
    )
    private val nonMoneyTotalRegex = Regex("""\b(total\s+(?:item|qty|pcs|barang|unit|produk)|jumlah\s+(?:item|qty|pcs|barang))\b""", RegexOption.IGNORE_CASE)

    val priorityTotalKeywords = listOf(
        "GRAND TOTAL", "TOTAL BAYAR", "TOTAL PEMBAYARAN", "TOTAL DIBAYAR",
        "JUMLAH DIBAYAR", "TOTAL TAGIHAN", "TOTAL BELANJA", "TOTAL TRANSAKSI",
        "TOTAL AKHIR", "NOMINAL TRANSFER", "JUMLAH TRANSFER", "JUMLAH BAYAR",
        "TOTAL HARGA", "AMOUNT PAID", "NETTO", "TOTAL"
    )

    private val ignoredAmountKeywords = listOf(
        "KEMBALI", "CHANGE", "TUNAI", "SALDO", "SUBTOTAL", "SUB TOTAL",
        "PPN", "PB1", "PAJAK", "TAX", "SERVICE", "DISKON", "DISCOUNT", "HEMAT", "POTONGAN",
        "BIAYA ADMIN", "ADMIN FEE", "NO. REF", "NO REF", "NOMOR REF", "KODE REF", "REF", "RRN",
        "ID TRANSAKSI", "ID DANA", "ID PELANGGAN", "NO. METER", "NO. VA", "VIRTUAL ACCOUNT",
        "ORDER ID", "NO. ORDER", "NO. PESANAN", "KODE BAYAR", "INVOICE NO", "NO. STRUK",
        "NO. BON", "NO. KARTU", "TRACE NO", "APPR CODE", "BATCH", "MID", "TID", "NPWP",
        "QRIS ID", "NMID", "MERCHANT PAN", "CUSTOMER PAN", "TERMINAL ID",
        "LOKASI MERCHANT", "PENGAKUISISI", "TELP", "PHONE", "****"
    )

    fun extractGrandTotal(ocrText: String): Double? {
        val rawLines = ocrText.lines().map { it.trim() }.filter { it.isNotEmpty() }
        val lines = dropReferenceContinuationLines(rawLines)

        // 1. Check explicit total keywords per "|"-separated cell so merged thermal lines still work.
        for (keyword in priorityTotalKeywords) {
            for (lineIdx in lines.indices.reversed()) {
                val cells = lines[lineIdx].split("|").map { it.trim() }.filter { it.isNotEmpty() }
                val cellIdx = cells.indexOfLast { cell ->
                    val cu = cell.uppercase()
                    cu.contains(keyword) &&
                        !nonMoneyTotalRegex.containsMatchIn(cell) &&
                        !isIgnoredForTotal(cu, keyword)
                }
                if (cellIdx >= 0) {
                    extractBestAmountFromLine(cells[cellIdx])?.let { return it }
                    cells.getOrNull(cellIdx + 1)
                        ?.takeIf { next -> !isRefOrIgnoredLine(next) }
                        ?.let { next -> extractBestAmountFromLine(next)?.let { return it } }
                    lines.getOrNull(lineIdx + 1)
                        ?.takeIf { next -> !isRefOrIgnoredLine(next) }
                        ?.let { next -> extractBestAmountFromLine(next)?.let { return it } }
                }
            }
        }

        // 2. Check Nominal / Harga / Bruto / Tagihan lines (skipping admin fee).
        for (lineIdx in lines.indices) {
            val cells = lines[lineIdx].split("|").map { it.trim() }.filter { it.isNotEmpty() }
            val cellIdx = cells.indexOfFirst { cell ->
                val cu = cell.uppercase()
                (cu.contains("NOMINAL") || cu.contains("HARGA") || cu.contains("BRUTO") || cu.contains("TAGIHAN")) &&
                    !cu.contains("ADMIN")
            }
            if (cellIdx >= 0) {
                extractBestAmountFromLine(cells[cellIdx])?.let { return it }
                cells.getOrNull(cellIdx + 1)
                    ?.takeIf { next -> !isRefOrIgnoredLine(next) }
                    ?.let { next -> extractBestAmountFromLine(next)?.let { return it } }
                lines.getOrNull(lineIdx + 1)
                    ?.takeIf { next -> !isRefOrIgnoredLine(next) }
                    ?.let { next -> extractBestAmountFromLine(next)?.let { return it } }
            }
        }

        val validCells = collectValidCells(lines)

        // 3. Strongly prefer currency-prefixed values ("Rp15.000,00") over bare integers.
        validCells
            .flatMap { extractCurrencyAmounts(it) }
            .filter { it in 500.0..500_000_000.0 }
            .maxOrNull()?.let { return it }

        // 4. Prefer thousands-formatted bare amounts ("19,100" / "15.000") over unformatted digit strings.
        val bareMatches = validCells
            .flatMap { extractBareAmountMatches(it) }
            .filter { it.value in 500.0..500_000_000.0 }
        bareMatches.filter { it.hasSeparator }.maxOfOrNull { it.value }?.let { return it }

        // 5. Last resort: bare integer amount.
        return bareMatches.maxOfOrNull { it.value }
    }

    /**
     * Returns true if [amount] matches a genuine non-reference, non-ignored monetary value in [ocrText].
     * Prevents hallucinated LLM amounts from Ref/RRN/PAN/Tunai/Kembali from overriding a valid OCR total.
     */
    fun isAmountGroundedInOcr(amount: Double, ocrText: String): Boolean {
        if (amount < 100.0) return false
        val rawLines = ocrText.lines().map { it.trim() }.filter { it.isNotEmpty() }
        val lines = dropReferenceContinuationLines(rawLines)
        val validCells = collectValidCells(lines)
        val candidates = validCells.flatMap { cell ->
            extractCurrencyAmounts(cell) + extractBareAmountMatches(cell).map { it.value }
        }
        return candidates.any { abs(it - amount) < 0.5 }
    }

    fun hasCurrencyAmount(ocrText: String): Boolean = currencyAmountRegex.containsMatchIn(ocrText)

    private fun collectValidCells(lines: List<String>): List<String> =
        lines.flatMap { line ->
            line.split("|").map { it.trim() }.filter { it.isNotEmpty() }
        }.filterNot { isRefOrIgnoredLine(it) }

    private fun dropReferenceContinuationLines(lines: List<String>): List<String> {
        val out = mutableListOf<String>()
        var skipNextIfHex = false
        for (line in lines) {
            val compact = line.replace(" ", "")
            if (skipNextIfHex && hexRefLineRegex.matches(compact)) {
                skipNextIfHex = false
                continue
            }
            skipNextIfHex = refLabelRegex.containsMatchIn(line)
            out.add(line)
        }
        return out
    }

    private fun isIgnoredForTotal(upperCell: String, matchedKeyword: String): Boolean =
        ignoredAmountKeywords.any { bad ->
            bad != matchedKeyword &&
                hasKeyword(upperCell, bad) &&
                !upperCell.contains("TOTAL BAYAR") &&
                !upperCell.contains("GRAND TOTAL")
        }

    private fun isRefOrIgnoredLine(line: String): Boolean {
        val upper = line.uppercase()
        if (hexRefLineRegex.matches(line.replace(" ", ""))) return true
        return ignoredAmountKeywords.any { hasKeyword(upper, it) }
    }

    private fun hasKeyword(upper: String, keyword: String): Boolean =
        if (keyword.all { it.isLetterOrDigit() } && keyword.length <= 4) {
            Regex("""\b${Regex.escape(keyword)}\b""").containsMatchIn(upper)
        } else {
            upper.contains(keyword)
        }

    private data class AmountToken(val value: Double, val hasSeparator: Boolean)

    private fun extractBestAmountFromLine(line: String): Double? {
        extractCurrencyAmounts(line).maxOrNull()?.let { return it }
        val bare = extractBareAmountMatches(line)
        return bare.filter { it.hasSeparator }.maxOfOrNull { it.value } ?: bare.maxOfOrNull { it.value }
    }

    private fun extractCurrencyAmounts(line: String): List<Double> {
        val sanitized = refDigitsRegex.replace(line, " ")
        return currencyAmountRegex.findAll(sanitized).mapNotNull { m ->
            parseAmountDigits(m.groupValues[1])
        }.filter { it >= 100.0 }.toList()
    }

    private fun extractBareAmountMatches(line: String): List<AmountToken> {
        val sanitized = refDigitsRegex.replace(line, " ")
        return bareAmountRegex.findAll(sanitized).mapNotNull { m ->
            val raw = m.groupValues[1]
            val value = parseAmountDigits(raw) ?: return@mapNotNull null
            if (value < 100.0) return@mapNotNull null
            AmountToken(value, raw.contains('.') || raw.contains(','))
        }.toList()
    }

    private fun parseAmountDigits(raw: String): Double? =
        raw.replace(".", "").replace(",", "").toDoubleOrNull()
}
