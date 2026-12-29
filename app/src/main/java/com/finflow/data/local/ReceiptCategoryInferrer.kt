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
            Regex("""\b(by\.u|telkomsel|indosat|xl|axis|smartfren|kuota|paket\s+data|pln|token|listrik|pdam|pulsa|indihome|biznet|myrepublic|firstmedia|wifi|tagihan|bpjs|asuransi|cicilan|angsuran|pajak|samsat|pbb|iuran)\b""")
        ),
        CategoryRule(
            "Education",
            Regex("""\b(spp|ukt|kursus|gramedia|sekolah|kuliah|kampus|tuition|seminar|les|buku)\b""")
        ),
        CategoryRule(
            "Shopping",
            Regex("""\b(indomaret|alfamart|alfamidi|superindo|hypermart|transmart|lottemart|familymart|lawson|shopee|tokopedia|lazada|blibli|uniqlo|mr\s*diy|sociolla|mart|belanja|store|swalayan|supermarket|minimarket|toko|retail|outlet|pos)\b""")
        ),
        CategoryRule(
            "Transport",
            Regex("""\b(pertamina|spbu|shell|bensin|bbm|pertamax|pertalite|solar|gojek|grab|maxim|indrive|bluebird|goride|gocar|parkir|tol|e-?toll|flazz|brizzi|tapcash|tiket|kereta|kai|whoosh|transjakarta|mrt|lrt|bandara)\b""")
        ),
        CategoryRule(
            "Health",
            Regex("""\b(apotek|kimia\s+farma|k-?24|klinik|rumah\s+sakit|dokter|obat|halodoc|vitamin)\b""")
        ),
        CategoryRule(
            "Food",
            Regex("""\b(kopi|coffee|kafe|cafe|resto|restoran|warung|warteg|kantin|padang|makan|nasi|soto|sate|ayam|geprek|bakso|bakmi|mie|seblak|somay|martabak|roti|bakery|sushi|ramen|pizza|burger|mixue|chatime|janji\s+jiwa|kfc|hokben|mcdonald|starbucks|goreng|minuman|boba|matcha)\b""")
        ),
        CategoryRule(
            "Entertainment",
            Regex("""\b(bioskop|xxi|cgv|netflix|spotify|steam|game|playstation|youtube\s+premium)\b""")
        )
    )

    fun infer(ocrText: String, merchant: String): String {
        val text = "$ocrText $merchant".replace('_', ' ').lowercase()
        return categoryRules.firstOrNull { it.pattern.containsMatchIn(text) }?.category ?: "Others"
    }
}
