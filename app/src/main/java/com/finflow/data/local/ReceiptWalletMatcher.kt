package com.finflow.data.local

internal object ReceiptWalletMatcher {

    private val genericDanaPhraseRegex = Regex(
        """\b(sumber\s+dana|rekening\s+sumber\s+dana|transfer\s+dana|dana\s+keluar|dana\s+masuk|terima\s+dana|kirim\s+dana|dana\s+tersedia|dana\s+ditahan)\b""",
        RegexOption.IGNORE_CASE
    )

    private val sourceWalletLinePrefixes = listOf(
        "sumber dana", "rekening sumber", "dari rekening", "metode pembayaran",
        "metode", "dibayar dengan", "bayar pakai", "payment method"
    )

    private val destinationLinePrefixes = listOf(
        "penerima", "kepada", "tujuan", "kirim ke", "transfer ke", "pembayaran ke",
        "dibayar ke", "bayar ke", "pengakuisisi", "acquirer", "produk", "top up", "topup"
    )

    private data class WalletPattern(val walletName: String, val regex: Regex)

    // Strong bank/e-wallet app identifiers checked before bare tokens so "BRImo -> DANA" stays Bank BRI.
    private val strongWalletPatterns = listOf(
        WalletPattern("Bank BRI", Regex("""\b(brimo|briva|bank\s+rakyat\s+indonesia|bri\s+mobile)\b""", RegexOption.IGNORE_CASE)),
        WalletPattern("Bank BCA", Regex("""\b(m-?bca|mybca|klikbca|bank\s+bca)\b""", RegexOption.IGNORE_CASE)),
        WalletPattern("Bank Mandiri", Regex("""\b(livin'?|bank\s+mandiri)\b""", RegexOption.IGNORE_CASE)),
        WalletPattern("Bank BNI", Regex("""\b(bni\s+mobile|wondr|bank\s+bni)\b""", RegexOption.IGNORE_CASE)),
        WalletPattern("DANA", Regex("""\b(id\s+dana|saldo\s+dana|dana\s+kaget|dana\s+protection)\b""", RegexOption.IGNORE_CASE)),
        WalletPattern("GoPay", Regex("""\b(gopay|go-pay)\b""", RegexOption.IGNORE_CASE)),
        WalletPattern("ShopeePay", Regex("""\b(shopeepay|spay)\b""", RegexOption.IGNORE_CASE)),
        WalletPattern("OVO", Regex("""\bovo\b""", RegexOption.IGNORE_CASE)),
        WalletPattern("SeaBank", Regex("""\bseabank\b""", RegexOption.IGNORE_CASE)),
        WalletPattern("LinkAja", Regex("""\blinkaja\b""", RegexOption.IGNORE_CASE)),
        WalletPattern("Bank Jago", Regex("""\b(bank\s+jago|jago)\b""", RegexOption.IGNORE_CASE)),
        WalletPattern("Bank BSI", Regex("""\b(bank\s+syariah\s+indonesia|bank\s+bsi|bsi\s+mobile)\b""", RegexOption.IGNORE_CASE)),
        WalletPattern("CIMB Niaga", Regex("""\b(cimb\s+niaga|octo\s+mobile)\b""", RegexOption.IGNORE_CASE))
    )

    private val generalWalletPatterns = listOf(
        WalletPattern("Bank BRI", Regex("""\bbri\b""", RegexOption.IGNORE_CASE)),
        WalletPattern("Bank BCA", Regex("""\bbca\b""", RegexOption.IGNORE_CASE)),
        WalletPattern("Bank Mandiri", Regex("""\bmandiri\b""", RegexOption.IGNORE_CASE)),
        WalletPattern("Bank BNI", Regex("""\bbni\b""", RegexOption.IGNORE_CASE)),
        WalletPattern("Bank BSI", Regex("""\bbsi\b""", RegexOption.IGNORE_CASE)),
        WalletPattern("DANA", Regex("""\bdana\b""", RegexOption.IGNORE_CASE)),
        WalletPattern("Cash", Regex("""\b(tunai|cash)\b""", RegexOption.IGNORE_CASE))
    )

    fun detectWallet(ocrText: String): String? {
        val lines = ocrText.lines().map { it.trim() }.filter { it.isNotEmpty() }

        // 1. Prioritize explicit payment source / method lines.
        for (line in lines) {
            val lower = line.lowercase()
            if (sourceWalletLinePrefixes.any { lower.contains(it) }) {
                matchInCleanedText(stripGenericDana(line))?.let { return it }
            }
        }

        // 2. Scan non-destination lines so recipient bank/e-wallet doesn't override source app.
        val sourceLinesText = lines
            .filterNot { line ->
                val lower = line.lowercase()
                destinationLinePrefixes.any { lower.startsWith(it) || lower.contains("$it |") || lower.contains("$it :") }
            }
            .joinToString("\n")
        return matchInCleanedText(stripGenericDana(sourceLinesText))
    }

    fun isWalletGroundedInOcr(wallet: String, ocrText: String): Boolean {
        val cleaned = stripGenericDana(ocrText)
        val tokens = when (wallet.lowercase()) {
            "bank bri", "bri" -> listOf("bri", "brimo", "briva", "bank rakyat indonesia")
            "bank bca", "bca" -> listOf("bca", "m-bca", "mybca", "klikbca")
            "bank mandiri", "mandiri" -> listOf("mandiri", "livin")
            "bank bni", "bni" -> listOf("bni", "wondr")
            "dana" -> listOf("dana")
            "gopay" -> listOf("gopay", "go-pay")
            "shopeepay" -> listOf("shopeepay", "spay")
            "ovo" -> listOf("ovo")
            "seabank" -> listOf("seabank")
            "linkaja" -> listOf("linkaja")
            "bank jago", "jago" -> listOf("jago", "bank jago")
            "bank bsi", "bsi" -> listOf("bsi", "bank syariah indonesia")
            "cimb niaga", "cimb" -> listOf("cimb", "octo mobile")
            "cash", "tunai" -> listOf("cash", "tunai")
            else -> listOf(wallet.lowercase())
        }
        return tokens.any { token ->
            Regex("""\b${Regex.escape(token)}\b""", RegexOption.IGNORE_CASE).containsMatchIn(cleaned)
        }
    }

    private fun stripGenericDana(text: String): String =
        genericDanaPhraseRegex.replace(text, " ")

    private fun matchInCleanedText(cleanedText: String): String? {
        if (cleanedText.isBlank()) return null
        strongWalletPatterns.firstOrNull { it.regex.containsMatchIn(cleanedText) }?.let { return it.walletName }
        generalWalletPatterns.firstOrNull { it.regex.containsMatchIn(cleanedText) }?.let { return it.walletName }
        return null
    }
}
