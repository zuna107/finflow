package com.finflow.data.local

internal object ReceiptCategoryInferrer {

    private data class CategoryRule(val category: String, val pattern: Regex)

    // Word-boundary matching prevents false positives like "nasi" inside "internasional".
    private val categoryRules: List<CategoryRule> = listOf(
        CategoryRule(
            "Hutang",
            Regex("""\b(hutang|piutang|pinjam|ngutang)\b""")
        ),
        CategoryRule(
            "Bills",
            Regex("""\b(by\.u|telkomsel|indosat|xl|axis|smartfren|kuota|paket\s+data|pln|token|listrik|pdam|pulsa|indihome|wifi|tagihan|bpjs)\b""")
        ),
        CategoryRule(
            "Shopping",
            Regex("""\b(indomaret|alfamart|alfamidi|shopee|tokopedia|lazada|mart|belanja|store|swalayan|supermarket|minimarket|toko|retail|outlet|pos)\b""")
        ),
        CategoryRule(
            "Transport",
            Regex("""\b(pertamina|shell|bensin|bbm|gojek|grab|goride|gocar|parkir|tol|tiket|kereta)\b""")
        ),
        CategoryRule(
            "Health",
            Regex("""\b(apotek|kimia\s+farma|klinik|rumah\s+sakit|dokter|obat|halodoc)\b""")
        ),
        CategoryRule(
            "Food",
            Regex("""\b(kopi|coffee|resto|restoran|warung|makan|nasi|soto|sate|ayam|bakso|mie|somay|martabak|roti|cafe|mixue|kfc|hokben|mcdonald|goreng|minuman)\b""")
        ),
        CategoryRule(
            "Entertainment",
            Regex("""\b(bioskop|xxi|cgv|netflix|spotify|steam|game)\b""")
        )
    )

    fun infer(ocrText: String, merchant: String): String {
        val text = "$ocrText $merchant".replace('_', ' ').lowercase()
        return categoryRules.firstOrNull { it.pattern.containsMatchIn(text) }?.category ?: "Others"
    }
}
